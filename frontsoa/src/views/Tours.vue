<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import L from 'leaflet'
import 'leaflet/dist/leaflet.css'
import { getAuthHeader } from '../utils/auth'

// ── Icons ──────────────────────────────────────────────────────────────────
const keypointIcon = L.divIcon({ className: 'keypoint-marker', html: '<span></span>', iconSize: [18,18], iconAnchor: [9,9] })
const pickIcon     = L.divIcon({ className: 'pick-marker',     html: '<span></span>', iconSize: [16,16], iconAnchor: [8,8] })

const baseUrl      = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8078'
const defaultCenter = [44.8, 20.46]
const defaultZoom   = 6
const focusZoom     = 12

// ── Map refs ───────────────────────────────────────────────────────────────
const mapRef    = ref(null)
let mapInstance = null
let markersLayer = null
let routeLine    = null
let pickMarker   = null

// ── Active tab: 'draft' | 'published' ─────────────────────────────────────
const activeTab = ref('draft')

// ── Draft tours ────────────────────────────────────────────────────────────
const tours          = ref([])
const toursLoading   = ref(false)
const toursError     = ref('')
const selectedTour   = ref(null)

// ── Published tours ────────────────────────────────────────────────────────
const publishedTours        = ref([])
const archivedTours         = ref([])
const publishedLoading      = ref(false)
const publishedError        = ref('')
const archivingId           = ref(null)
const reactivatingId        = ref(null)

// ── Keypoints ──────────────────────────────────────────────────────────────
const keypoints        = ref([])
const keypointsLoading = ref(false)
const keypointsError   = ref('')
const selectedKeypoint = ref(null)

// ── Drawers ────────────────────────────────────────────────────────────────
const isCreateOpen     = ref(false)
const isEditOpen       = ref(false)
const isCreateTourOpen = ref(false)

// ── Create-tour form ───────────────────────────────────────────────────────
const tagInput        = ref('')
const createTourForm  = ref({ title: '', description: '', difficulty: 'EASY', tags: [], price: '' })
const createTourError = ref('')
const createTourSaving = ref(false)
const difficulties    = ['EASY', 'MEDIUM', 'HARD']

// ── Publish / durations ────────────────────────────────────────────────────
const publishingId        = ref(null)
const isDurationOpen      = ref(false)
const durationsForTour    = ref([])
const durationsLoading    = ref(false)
const newDuration         = ref({ transportType: 'WALKING', durationMinutes: '' })
const durationSaving      = ref(false)
const durationError       = ref('')

const TRANSPORT_TYPES = [
  { value: 'WALKING', label: '🚶 Peške' },
  { value: 'BICYCLE', label: '🚲 Bicikl' },
  { value: 'CAR',     label: '🚗 Auto' },
]

const transportLabel = (v) => TRANSPORT_TYPES.find(t => t.value === v)?.label ?? v

// ── Keypoint form ──────────────────────────────────────────────────────────
const mode             = ref('create')
const isPickingLocation = ref(false)
const hasPickedLocation = ref(false)
const formError         = ref('')
const saving            = ref(false)
const deleting          = ref(false)

const form = ref({ name: '', description: '', imageUrl: '', latitude: null, longitude: null })

// ── Helpers ────────────────────────────────────────────────────────────────
const locationLabel = computed(() => {
  if (form.value.latitude == null) return 'Nije izabrano'
  return `${form.value.latitude.toFixed(5)}, ${form.value.longitude.toFixed(5)}`
})

const getTourId = (tour) => tour?.id ?? tour?.Id

const isSelectedTour = (tour) =>
  selectedTour.value && getTourId(selectedTour.value) === getTourId(tour)

const getTourTags = (tour) => {
  const raw = tour?.tags ?? []
  // tags can be: Set<Tag> objects {id, tagName}, plain strings, or {name} objects
  return [...raw].map(tag => {
    if (typeof tag === 'string') return tag
    return tag?.tagName ?? tag?.name ?? String(tag ?? '')
  }).filter(t => t && t.trim())
}

const formatDifficulty = (v) => ({ EASY: 'Lako', MEDIUM: 'Srednje', HARD: 'Teško' }[v] ?? (v || '—'))

// ── Map ────────────────────────────────────────────────────────────────────
const initMap = () => {
  if (!mapRef.value) return
  mapInstance = L.map(mapRef.value, { zoomControl: true })
  L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', { attribution: '&copy; OpenStreetMap contributors' }).addTo(mapInstance)
  markersLayer = L.layerGroup().addTo(mapInstance)
  mapInstance.setView(defaultCenter, defaultZoom)
  mapInstance.on('click', handleMapClick)
}

const setPickMarker = (latlng) => {
  if (!mapInstance) return
  if (!latlng) { if (pickMarker) { pickMarker.remove(); pickMarker = null }; return }
  if (!pickMarker) pickMarker = L.marker(latlng, { icon: pickIcon, opacity: 0.95, interactive: false }).addTo(mapInstance)
  else pickMarker.setLatLng(latlng)
}

const buildTooltipContent = (point) => {
  const c = document.createElement('div'); c.className = 'keypoint-tooltip'
  if (point.imageUrl) {
    const img = document.createElement('img'); img.src = point.imageUrl; img.alt = point.name || ''; c.appendChild(img)
  } else {
    const ph = document.createElement('div'); ph.className = 'keypoint-placeholder'; ph.textContent = 'Nema slike'; c.appendChild(ph)
  }
  const t = document.createElement('div'); t.className = 'keypoint-title'; t.textContent = point.name || ''; c.appendChild(t)
  return c
}

const beginPickLocation = () => {
  if (!selectedTour.value) { formError.value = 'Izaberi turu pre selekcije lokacije.'; return }
  formError.value = ''
  isPickingLocation.value = true
}

const handleMapClick = (event) => {
  if (!isPickingLocation.value) return
  const { lat, lng } = event.latlng
  form.value.latitude  = Number(lat.toFixed(6))
  form.value.longitude = Number(lng.toFixed(6))
  hasPickedLocation.value = true
  isPickingLocation.value = false
  setPickMarker([lat, lng])
}

const renderKeypoints = () => {
  if (!mapInstance || !markersLayer) return
  markersLayer.clearLayers()
  if (routeLine) { routeLine.remove(); routeLine = null }
  const points = []
  keypoints.value.forEach((point) => {
    if (point.latitude == null) return
    const coords = [point.latitude, point.longitude]
    points.push(coords)
    const marker = L.marker(coords, { icon: keypointIcon }).addTo(markersLayer)
    marker.bindTooltip(buildTooltipContent(point), { direction: 'top', className: 'keypoint-tooltip-wrapper', offset: [0,-12], opacity: 1, sticky: true })
    marker.on('click', () => openEditDrawer(point))
  })
  if (points.length > 1) routeLine = L.polyline(points, { color: '#ff5a1e', weight: 4, opacity: 0.9 }).addTo(mapInstance)
  if (points.length === 1) mapInstance.setView(points[0], focusZoom)
  else if (points.length > 1) mapInstance.fitBounds(points, { padding: [40,40], maxZoom: focusZoom })
  else mapInstance.setView(defaultCenter, defaultZoom)
}

// ── Fetch tours ────────────────────────────────────────────────────────────
const normalizeStatus = (t) => {
  const raw = t.status ?? t.Status ?? null
  if (!raw) return 'DRAFT'
  if (typeof raw === 'string') return raw.toUpperCase()
  if (typeof raw === 'object' && raw.name) return String(raw.name).toUpperCase()
  return String(raw).toUpperCase()
}

const fetchTours = async () => {
  toursLoading.value = true; toursError.value = ''
  try {
    const res = await fetch(`${baseUrl}/tour-service/api/tours/getMyTours`, { headers: getAuthHeader() })
    if (!res.ok) { const d = await res.json().catch(()=>({})); toursError.value = d.message || `Greška (${res.status})`; tours.value = []; return }
    const all = await res.json()
    tours.value          = all.filter(t => normalizeStatus(t) === 'DRAFT')
    publishedTours.value = all.filter(t => normalizeStatus(t) === 'PUBLISHED')
    archivedTours.value  = all.filter(t => normalizeStatus(t) === 'ARCHIVED')
  } catch { toursError.value = 'Mrežna greška.' } finally { toursLoading.value = false }
}

const fetchKeypoints = async () => {
  if (!selectedTour.value) return
  keypointsLoading.value = true; keypointsError.value = ''
  try {
    const id = getTourId(selectedTour.value)
    const res = await fetch(`${baseUrl}/tour-service/api/keypoints/all/${id}`, { headers: getAuthHeader() })
    if (!res.ok) { const d = await res.json().catch(()=>({})); keypointsError.value = d.message || `Greška (${res.status})`; keypoints.value = []; return }
    keypoints.value = await res.json()
  } catch { keypointsError.value = 'Mrežna greška.' } finally { keypointsLoading.value = false }
}

// ── Durations ──────────────────────────────────────────────────────────────
const fetchDurations = async (tourId) => {
  durationsLoading.value = true; durationError.value = ''
  try {
    const res = await fetch(`${baseUrl}/tour-service/api/tour-durations/${tourId}`, { headers: getAuthHeader() })
    if (!res.ok) { durationsForTour.value = []; return }
    durationsForTour.value = await res.json()
  } catch { durationsForTour.value = [] } finally { durationsLoading.value = false }
}

const openDurationPanel = async () => {
  if (!selectedTour.value) return
  isDurationOpen.value = true
  newDuration.value = { transportType: 'WALKING', durationMinutes: '' }
  durationError.value = ''
  await fetchDurations(getTourId(selectedTour.value))
}

const saveDuration = async () => {
  durationError.value = ''
  const mins = parseInt(newDuration.value.durationMinutes)
  if (!mins || mins <= 0) { durationError.value = 'Unesite pozitivno vreme u minutima.'; return }

  const existingTransport = durationsForTour.value.find(d => d.transportType === newDuration.value.transportType)
  if (existingTransport) { durationError.value = `Vreme za "${transportLabel(newDuration.value.transportType)}" već postoji.`; return }

  durationSaving.value = true
  try {
    const res = await fetch(`${baseUrl}/tour-service/api/tour-durations`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', ...getAuthHeader() },
      body: JSON.stringify({ tourId: getTourId(selectedTour.value), transportType: newDuration.value.transportType, durationMinutes: mins }),
    })
    if (!res.ok) { const d = await res.json().catch(()=>({})); durationError.value = d.message || `Greška (${res.status})`; return }
    await fetchDurations(getTourId(selectedTour.value))
    newDuration.value.durationMinutes = ''
  } catch { durationError.value = 'Mrežna greška.' } finally { durationSaving.value = false }
}

// ── Publish ────────────────────────────────────────────────────────────────
const publishTour = async (tour) => {
  const id = getTourId(tour)
  publishingId.value = id
  try {
    const res = await fetch(`${baseUrl}/tour-service/api/tours/${id}/publish`, {
      method: 'PUT',
      headers: getAuthHeader(),
    })
    if (!res.ok) {
      const d = await res.json().catch(()=>({}))
      alert(d.message || `Greška pri objavljivanju (${res.status})`)
      return
    }
    await fetchTours()
    if (selectedTour.value && getTourId(selectedTour.value) === id) {
      selectedTour.value = null; keypoints.value = []; isDurationOpen.value = false
    }
    // Auto-switch to published tab so user can see the result
    activeTab.value = 'published'
  } catch { alert('Mrežna greška pri objavljivanju.') } finally { publishingId.value = null }
}

// ── Archive ────────────────────────────────────────────────────────────────
const archiveTour = async (tour) => {
  if (!confirm(`Arhivirati turu "${tour.title}"?`)) return
  const id = getTourId(tour)
  archivingId.value = id
  try {
    const res = await fetch(`${baseUrl}/tour-service/api/tours/${id}/archive`, {
      method: 'PUT',
      headers: getAuthHeader(),
    })
    if (!res.ok) { const d = await res.json().catch(()=>({})); alert(d.message || `Greška (${res.status})`); return }
    await fetchTours()
    activeTab.value = 'archived'
  } catch { alert('Mrežna greška pri arhiviranju.') } finally { archivingId.value = null }
}

// ── Reactivate ────────────────────────────────────────────────────────────
const reactivateTour = async (tour) => {
  const id = getTourId(tour)
  reactivatingId.value = id
  try {
    const res = await fetch(`${baseUrl}/tour-service/api/tours/${id}/reactivate`, {
      method: 'PUT',
      headers: getAuthHeader(),
    })
    if (!res.ok) { const d = await res.json().catch(()=>({})); alert(d.message || `Greška (${res.status})`); return }
    await fetchTours()
    activeTab.value = 'published'
  } catch { alert('Mrežna greška pri reaktiviranju.') } finally { reactivatingId.value = null }
}

// ── Tour selection ─────────────────────────────────────────────────────────
const clearTourSelection = () => {
  selectedTour.value = null; keypoints.value = []; selectedKeypoint.value = null
  isCreateOpen.value = false; isEditOpen.value = false; isDurationOpen.value = false
  startCreate(); formError.value = ''
}

const toggleTour = async (tour) => {
  if (selectedTour.value && getTourId(selectedTour.value) === getTourId(tour)) { clearTourSelection(); return }
  selectedTour.value = tour
  selectedKeypoint.value = null; keypoints.value = []
  isCreateOpen.value = false; isEditOpen.value = false; isDurationOpen.value = false
  startCreate()
  await fetchKeypoints()
}

// ── Keypoint drawers ───────────────────────────────────────────────────────
const openCreateDrawer = () => {
  if (!selectedTour.value) { formError.value = 'Izaberi turu pre dodavanja ključne tačke.'; return }
  startCreate(); isCreateOpen.value = true; isEditOpen.value = false
}

const toggleCreateDrawer = () => {
  if (isCreateOpen.value) { isCreateOpen.value = false; formError.value = ''; return }
  openCreateDrawer()
}

const startCreate = () => {
  mode.value = 'create'; selectedKeypoint.value = null
  form.value = { name: '', description: '', imageUrl: '', latitude: null, longitude: null }
  formError.value = ''; isPickingLocation.value = false; hasPickedLocation.value = false
  setPickMarker(null)
}

const startEdit = (kp) => {
  mode.value = 'edit'; selectedKeypoint.value = kp
  form.value = { name: kp.name||'', description: kp.description||'', imageUrl: kp.imageUrl||'', latitude: kp.latitude, longitude: kp.longitude }
  formError.value = ''; isPickingLocation.value = false
  hasPickedLocation.value = kp.latitude != null
  setPickMarker([kp.latitude, kp.longitude])
  if (mapInstance) mapInstance.panTo([kp.latitude, kp.longitude])
}

const openEditDrawer = (kp) => { startEdit(kp); isEditOpen.value = true; isCreateOpen.value = false }
const closeEditDrawer = () => {
  isEditOpen.value = false; selectedKeypoint.value = null; formError.value = ''
  isPickingLocation.value = false; hasPickedLocation.value = false; setPickMarker(null)
}

const toggleKeypoint = (kp) => {
  if (selectedKeypoint.value?.id === kp.id) { closeEditDrawer(); return }
  openEditDrawer(kp)
}

const toggleEditDrawer = () => {
  if (!selectedKeypoint.value) return
  if (isEditOpen.value) { closeEditDrawer(); return }
  openEditDrawer(selectedKeypoint.value)
}

// ── Keypoint CRUD ──────────────────────────────────────────────────────────
const validateForm = () => {
  if (!selectedTour.value) { formError.value = 'Izaberi turu.'; return false }
  if (!form.value.name.trim()) { formError.value = 'Naziv je obavezan.'; return false }
  if (!form.value.description.trim()) { formError.value = 'Opis je obavezan.'; return false }
  if (mode.value === 'create' && !hasPickedLocation.value) { formError.value = 'Izaberi lokaciju na mapi.'; return false }
  if (mode.value === 'edit' && form.value.latitude == null) { formError.value = 'Lokacija je obavezna.'; return false }
  formError.value = ''; return true
}

const saveKeypoint = async () => {
  if (!validateForm()) return
  saving.value = true
  try {
    const payload = { tourId: getTourId(selectedTour.value), name: form.value.name.trim(), description: form.value.description.trim(), imageUrl: form.value.imageUrl.trim(), latitude: form.value.latitude, longitude: form.value.longitude }
    const endpoint = mode.value === 'create' ? `${baseUrl}/tour-service/api/keypoints/create` : `${baseUrl}/tour-service/api/keypoints/${selectedKeypoint.value.id}`
    const res = await fetch(endpoint, { method: mode.value === 'create' ? 'POST' : 'PUT', headers: { 'Content-Type': 'application/json', ...getAuthHeader() }, body: JSON.stringify(payload) })
    if (!res.ok) { const d = await res.json().catch(()=>({})); formError.value = d.message || `Greška (${res.status})`; return }
    await fetchKeypoints()
    if (mode.value === 'create') startCreate()
    else { const r = keypoints.value.find(p => p.id === selectedKeypoint.value.id); if (r) startEdit(r) }
  } catch { formError.value = 'Mrežna greška.' } finally { saving.value = false }
}

const deleteKeypoint = async () => {
  if (!selectedKeypoint.value) return
  if (!confirm('Obrisati ključnu tačku?')) return
  deleting.value = true
  try {
    const res = await fetch(`${baseUrl}/tour-service/api/keypoints/${selectedKeypoint.value.id}`, { method: 'DELETE', headers: getAuthHeader() })
    if (!res.ok) { const d = await res.json().catch(()=>({})); formError.value = d.message || `Greška (${res.status})`; return }
    await fetchKeypoints(); closeEditDrawer()
  } catch { formError.value = 'Mrežna greška.' } finally { deleting.value = false }
}

// ── Create tour dialog ─────────────────────────────────────────────────────
const addTag = () => {
  const tag = tagInput.value.trim()
  if (tag && !createTourForm.value.tags.includes(tag)) { createTourForm.value.tags.push(tag); tagInput.value = '' }
}
const removeTag = (i) => createTourForm.value.tags.splice(i, 1)
const handleTagInputKeydown = (e) => { if (e.key === 'Enter') { e.preventDefault(); addTag() } }

const openCreateTourDialog = () => {
  isCreateTourOpen.value = true
  createTourForm.value = { title: '', description: '', difficulty: 'EASY', tags: [], price: '' }
  createTourError.value = ''; tagInput.value = ''
}
const closeCreateTourDialog = () => { isCreateTourOpen.value = false; createTourError.value = '' }

const submitCreateTour = async () => {
  createTourError.value = ''
  if (!createTourForm.value.title.trim()) { createTourError.value = 'Naslov je obavezan.'; return }
  if (!createTourForm.value.description.trim()) { createTourError.value = 'Opis je obavezan.'; return }
  if (!createTourForm.value.tags.length) { createTourError.value = 'Dodaj bar jedan tag.'; return }

  createTourSaving.value = true
  try {
    const payload = { ...createTourForm.value }
    if (payload.price === '' || payload.price == null) delete payload.price
    else payload.price = Number(payload.price)

    const res = await fetch(`${baseUrl}/tour-service/api/tours/create`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', ...getAuthHeader() },
      body: JSON.stringify(payload),
    })
    if (!res.ok) { const d = await res.json().catch(()=>({})); createTourError.value = d.message || `Greška (${res.status})`; return }
    await fetchTours(); closeCreateTourDialog()
  } catch { createTourError.value = 'Mrežna greška.' } finally { createTourSaving.value = false }
}

// ── Lifecycle ──────────────────────────────────────────────────────────────
onMounted(async () => { await nextTick(); initMap(); await fetchTours() })
watch(keypoints, async () => { await nextTick(); renderKeypoints() })
onBeforeUnmount(() => { if (mapInstance) { mapInstance.off('click', handleMapClick); mapInstance.remove() } })
</script>

<template>
  <div class="tours-page">
    <!-- ── Header ── -->
    <header class="page-header">
      <div>
        <h1>Upravljanje turama</h1>
        <p>Kreiraj ture, dodaj ključne tačke i objavljuj ih.</p>
      </div>
      <button class="btn solid" @click="openCreateTourDialog">+ Kreiraj novu turu</button>
    </header>

    <!-- ── Tab switcher ── -->
    <div class="tabs">
      <button class="tab" :class="{ active: activeTab === 'draft' }" @click="activeTab = 'draft'">
        Draftovi <span class="tab-badge">{{ tours.length }}</span>
      </button>
      <button class="tab" :class="{ active: activeTab === 'published' }" @click="activeTab = 'published'">
        Objavljene ture <span class="tab-badge">{{ publishedTours.length }}</span>
      </button>
      <button class="tab" :class="{ active: activeTab === 'archived' }" @click="activeTab = 'archived'">
        Arhivirane <span class="tab-badge">{{ archivedTours.length }}</span>
      </button>
    </div>

    <!-- ══════════════ DRAFT TAB ══════════════ -->
    <div v-if="activeTab === 'draft'" class="layout">
      <!-- Left panel: draft tours + keypoints -->
      <aside class="panel">
        <div class="section">
          <div class="panel-title">Draftovi</div>
          <div v-if="toursLoading" class="state">Učitavanje...</div>
          <div v-else-if="toursError" class="state error">{{ toursError }}</div>
          <div v-else class="list">
            <button
              v-for="tour in tours"
              :key="getTourId(tour)"
              class="item"
              :class="{ active: isSelectedTour(tour) }"
              type="button"
              @click="toggleTour(tour)"
            >
              <div class="item-title">{{ tour.title }}</div>
              <div v-if="isSelectedTour(tour)" class="tour-details">
                <div class="item-meta">{{ tour.description || '—' }}</div>
                <div class="item-meta">Težina: {{ formatDifficulty(tour.difficulty) }}</div>
                <div v-if="getTourTags(tour).length" class="tag-row">
                  <span v-for="tag in getTourTags(tour)" :key="tag" class="tag-pill">{{ tag }}</span>
                </div>
                <!-- Publish button -->
                <button
                  class="btn solid small publish-btn"
                  type="button"
                  :disabled="publishingId === getTourId(tour)"
                  @click.stop="publishTour(tour)"
                >
                  {{ publishingId === getTourId(tour) ? 'Objavljivanje...' : '▶ Objavi turu' }}
                </button>
              </div>
            </button>
            <div v-if="tours.length === 0" class="state">Nema draftova. Kreiraj prvu turu!</div>
          </div>
        </div>

        <div class="section">
          <div class="panel-title">Ključne tačke</div>
          <div v-if="!selectedTour" class="state">Izaberi turu.</div>
          <div v-else-if="keypointsLoading" class="state">Učitavanje tačaka...</div>
          <div v-else-if="keypointsError" class="state error">{{ keypointsError }}</div>
          <div v-else class="list">
            <button
              v-for="point in keypoints"
              :key="point.id"
              class="item"
              :class="{ active: selectedKeypoint?.id === point.id }"
              type="button"
              @click="toggleKeypoint(point)"
            >
              <div class="item-title">{{ point.name }}</div>
              <div class="item-meta">{{ point.description }}</div>
            </button>
            <div v-if="keypoints.length === 0" class="state">Nema ključnih tačaka.</div>
          </div>
        </div>
      </aside>

      <!-- Map -->
      <section class="map-panel">
        <div ref="mapRef" class="map"></div>
        <div v-if="isPickingLocation" class="map-hint">Klikni na mapu da izabereš lokaciju.</div>
      </section>

      <!-- Right drawers column -->
      <div class="drawer-column">
        <!-- Add keypoint -->
        <div class="drawer">
          <button class="drawer-tab" type="button" :disabled="!selectedTour" @click="toggleCreateDrawer">
            <span>Dodaj ključnu tačku</span>
            <span class="drawer-icon">{{ isCreateOpen ? '×' : '+' }}</span>
          </button>
          <div v-if="isCreateOpen" class="drawer-body">
            <div class="drawer-title">Nova ključna tačka</div>
            <div class="form">
              <div class="field"><label>Naziv</label><input v-model="form.name" type="text" placeholder="Naziv tačke" /></div>
              <div class="field"><label>Opis</label><textarea v-model="form.description" rows="3" placeholder="Opis tačke"></textarea></div>
              <div class="field"><label>Slika (URL)</label><input v-model="form.imageUrl" type="text" placeholder="https://..." /></div>
              <div class="coords">
                <div>Koordinate: <strong>{{ locationLabel }}</strong></div>
                <button class="btn ghost small" type="button" @click="beginPickLocation">Izaberi na mapi</button>
              </div>
              <p v-if="formError" class="state error">{{ formError }}</p>
              <div class="actions">
                <button class="btn solid" type="button" :disabled="saving || !selectedTour" @click="saveKeypoint">
                  <span v-if="!saving">Sačuvaj tačku</span><span v-else class="spinner"></span>
                </button>
              </div>
            </div>
          </div>
        </div>

        <!-- Edit keypoint -->
        <div class="drawer">
          <button class="drawer-tab" type="button" :disabled="!selectedKeypoint" @click="toggleEditDrawer">
            <span>Izmena ključne tačke</span>
            <span class="drawer-icon">{{ isEditOpen ? '×' : '✎' }}</span>
          </button>
          <div v-if="isEditOpen" class="drawer-body">
            <div class="drawer-title">Izmena ključne tačke</div>
            <div class="form">
              <div class="field"><label>Naziv</label><input v-model="form.name" type="text" placeholder="Naziv tačke" /></div>
              <div class="field"><label>Opis</label><textarea v-model="form.description" rows="3" placeholder="Opis tačke"></textarea></div>
              <div class="field"><label>Slika (URL)</label><input v-model="form.imageUrl" type="text" placeholder="https://..." /></div>
              <div class="coords">
                <div>Koordinate: <strong>{{ locationLabel }}</strong></div>
                <button class="btn ghost small" type="button" @click="beginPickLocation">Izmeni na mapi</button>
              </div>
              <p v-if="formError" class="state error">{{ formError }}</p>
              <div class="actions">
                <button class="btn solid" type="button" :disabled="saving" @click="saveKeypoint">
                  <span v-if="!saving">Sačuvaj izmene</span><span v-else class="spinner"></span>
                </button>
                <button class="btn danger" type="button" :disabled="deleting" @click="deleteKeypoint">Obriši</button>
              </div>
            </div>
          </div>
        </div>

        <!-- Tour durations -->
        <div class="drawer">
          <button class="drawer-tab" type="button" :disabled="!selectedTour" @click="openDurationPanel">
            <span>Vreme obilaska</span>
            <span class="drawer-icon">{{ isDurationOpen ? '×' : '⏱' }}</span>
          </button>
          <div v-if="isDurationOpen" class="drawer-body">
            <div class="drawer-title">Vreme obilaska</div>

            <div v-if="durationsLoading" class="state">Učitavanje...</div>
            <div v-else class="durations-list">
              <div v-if="durationsForTour.length === 0" class="state">Nema definisanog vremena. Dodajte bar jedno.</div>
              <div
                v-for="d in durationsForTour"
                :key="d.transportType"
                class="duration-row"
              >
                <span>{{ transportLabel(d.transportType) }}</span>
                <span class="duration-val">{{ d.durationMinutes }} min</span>
              </div>
            </div>

            <div class="form" style="margin-top:8px">
              <div class="field">
                <label>Prevoz</label>
                <select v-model="newDuration.transportType">
                  <option v-for="t in TRANSPORT_TYPES" :key="t.value" :value="t.value">{{ t.label }}</option>
                </select>
              </div>
              <div class="field">
                <label>Minuti</label>
                <input v-model="newDuration.durationMinutes" type="number" min="1" placeholder="npr. 120" />
              </div>
              <p v-if="durationError" class="state error">{{ durationError }}</p>
              <div class="actions">
                <button class="btn solid" type="button" :disabled="durationSaving" @click="saveDuration">
                  <span v-if="!durationSaving">Dodaj vreme</span><span v-else class="spinner"></span>
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- ══════════════ PUBLISHED TAB ══════════════ -->
    <!-- Published tab -->
    <div v-if="activeTab === 'published'" class="published-section">
      <div v-if="publishedLoading" class="state">Učitavanje...</div>
      <div v-else-if="publishedError" class="state error">{{ publishedError }}</div>
      <div v-else-if="publishedTours.length === 0" class="state center-state">
        Nemate objavljenih tura. Objavite draftove sa prve kartice.
      </div>
      <div v-else class="pub-grid">
        <div v-for="tour in publishedTours" :key="getTourId(tour)" class="pub-card">
          <div class="pub-card-header">
            <div>
              <div class="pub-title">{{ tour.title }}</div>
              <div class="pub-meta">{{ formatDifficulty(tour.difficulty) }}</div>
            </div>
            <span class="status-badge published">Objavljeno</span>
          </div>
          <div v-if="tour.description" class="pub-desc">{{ tour.description }}</div>
          <div v-if="getTourTags(tour).length" class="tag-row">
            <span v-for="tag in getTourTags(tour)" :key="tag" class="tag-pill">{{ tag }}</span>
          </div>
          <div class="pub-actions">
            <button
              class="btn danger small"
              type="button"
              :disabled="archivingId === getTourId(tour)"
              @click="archiveTour(tour)"
            >
              {{ archivingId === getTourId(tour) ? 'Arhiviranje...' : '📦 Arhiviraj' }}
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- Archived tab -->
    <div v-if="activeTab === 'archived'" class="published-section">
      <div v-if="archivedTours.length === 0" class="state center-state">
        Nema arhiviranih tura.
      </div>
      <div v-else class="pub-grid">
        <div v-for="tour in archivedTours" :key="getTourId(tour)" class="pub-card archived">
          <div class="pub-card-header">
            <div>
              <div class="pub-title">{{ tour.title }}</div>
              <div class="pub-meta">{{ formatDifficulty(tour.difficulty) }}</div>
            </div>
            <span class="status-badge archived">Arhivirano</span>
          </div>
          <div v-if="tour.description" class="pub-desc">{{ tour.description }}</div>
          <div v-if="getTourTags(tour).length" class="tag-row">
            <span v-for="tag in getTourTags(tour)" :key="tag" class="tag-pill">{{ tag }}</span>
          </div>
          <div class="pub-actions">
            <button
              class="btn solid small"
              type="button"
              :disabled="reactivatingId === getTourId(tour)"
              @click="reactivateTour(tour)"
            >
              {{ reactivatingId === getTourId(tour) ? 'Reaktiviranje...' : '▶ Ponovo objavi' }}
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>

  <!-- ── Create tour modal ── -->
  <div v-if="isCreateTourOpen" class="modal-overlay" @click.self="closeCreateTourDialog">
    <div class="modal">
      <div class="modal-header">
        <h2>Kreiraj novu turu</h2>
        <button class="modal-close" @click="closeCreateTourDialog">×</button>
      </div>
      <div v-if="createTourError" class="alert alert-error">{{ createTourError }}</div>
      <div class="form">
        <div class="field">
          <label>Naslov *</label>
          <input v-model="createTourForm.title" type="text" placeholder="npr. Obilazak Beograda" />
        </div>
        <div class="field">
          <label>Opis *</label>
          <textarea v-model="createTourForm.description" rows="4" placeholder="Detaljno opišite turu..."></textarea>
        </div>
        <div class="field">
          <label>Težina *</label>
          <select v-model="createTourForm.difficulty">
            <option v-for="d in difficulties" :key="d" :value="d">{{ formatDifficulty(d) }}</option>
          </select>
        </div>
        <div class="field">
          <label>Cena (opcionalno)</label>
          <input v-model="createTourForm.price" type="number" min="0" step="0.01" placeholder="0.00" />
        </div>
        <div class="field">
          <label>Tagovi *</label>
          <div class="tag-input-group">
            <input v-model="tagInput" type="text" placeholder="Unesite tag pa Enter" @keydown="handleTagInputKeydown" />
            <button type="button" class="btn btn-tag" @click="addTag">Dodaj</button>
          </div>
          <div v-if="createTourForm.tags.length" class="tags-display">
            <div v-for="(tag, i) in createTourForm.tags" :key="i" class="tag-badge">
              <span>{{ tag }}</span>
              <button type="button" class="tag-remove" @click="removeTag(i)">×</button>
            </div>
          </div>
          <div v-else class="tags-empty">Nema tagova</div>
        </div>
        <div class="modal-actions">
          <button type="button" class="btn ghost" @click="closeCreateTourDialog">Otkaži</button>
          <button type="button" class="btn solid" :disabled="createTourSaving" @click="submitCreateTour">
            {{ createTourSaving ? 'Kreiram...' : 'Kreiraj turu' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.tours-page { display: flex; flex-direction: column; gap: 24px; }

.page-header {
  display: flex; align-items: center; justify-content: space-between;
  gap: 20px; padding: 24px; border-radius: 20px;
  background: rgba(20,20,20,.85); border: 1px solid var(--border);
}
.page-header h1 { font-family: 'Syne', sans-serif; font-size: 28px; margin-bottom: 6px; }
.page-header p { color: var(--muted); }

/* Tabs */
.tabs { display: flex; gap: 8px; }
.tab {
  display: flex; align-items: center; gap: 8px;
  padding: 10px 20px; border-radius: 999px; border: 1px solid var(--border);
  background: transparent; color: var(--muted); font-size: 14px; font-weight: 600;
  cursor: pointer; transition: all .2s;
}
.tab:hover { color: var(--text); border-color: rgba(255,255,255,.2); }
.tab.active { background: var(--accent); border-color: var(--accent); color: #fff; }
.tab-badge {
  background: rgba(255,255,255,.2); border-radius: 999px;
  padding: 2px 8px; font-size: 12px;
}

/* Draft layout */
.layout {
  display: grid;
  grid-template-columns: minmax(220px, 280px) minmax(0, 1.2fr) auto;
  gap: 20px; align-items: start;
}

.panel {
  background: rgba(20,20,20,.85); border: 1px solid var(--border);
  border-radius: 18px; padding: 18px;
  display: flex; flex-direction: column; gap: 18px;
}

.section { display: flex; flex-direction: column; gap: 12px; }

.panel-title {
  font-size: 12px; text-transform: uppercase; letter-spacing: .14em; color: var(--muted);
}

.list { display: flex; flex-direction: column; gap: 10px; }

.item {
  display: flex; flex-direction: column; gap: 6px;
  text-align: left; padding: 12px 14px; border-radius: 14px;
  border: 1px solid transparent; background: rgba(255,255,255,.04);
  color: var(--text); cursor: pointer;
  transition: border-color .2s, transform .2s, background .2s;
}
.item:hover { background: rgba(255,255,255,.07); transform: translateY(-1px); }
.item.active { border-color: var(--accent); box-shadow: 0 10px 24px rgba(255,90,30,.18); }
.item-title { font-weight: 600; margin-bottom: 4px; }
.item-meta { font-size: 13px; color: var(--muted); }
.tour-details { display: flex; flex-direction: column; gap: 6px; }

.publish-btn { margin-top: 8px; align-self: flex-start; background: #22c55e !important; }
.publish-btn:hover:not(:disabled) { background: #16a34a !important; }

.tag-row { display: flex; flex-wrap: wrap; gap: 6px; }
.tag-pill {
  padding: 4px 10px; border-radius: 999px;
  background: rgba(255,255,255,.08); border: 1px solid rgba(255,255,255,.12);
  font-size: 11px; letter-spacing: .04em; text-transform: uppercase;
}

.state { font-size: 14px; color: var(--muted); }
.state.error { color: #ff4d4d; }
.center-state { text-align: center; padding: 60px 0; }

.map-panel { position: relative; border-radius: 18px; overflow: hidden; border: 1px solid var(--border); min-height: 520px; }
.map { width: 100%; height: 100%; min-height: 520px; }
.map-hint {
  position: absolute; top: 16px; left: 16px;
  background: rgba(20,20,20,.9); border: 1px solid var(--border);
  color: var(--text); padding: 10px 14px; border-radius: 12px; font-size: 13px;
}

.drawer-column { width: 340px; display: flex; flex-direction: column; gap: 14px; max-height: 520px; overflow-y: auto; }

.drawer { display: flex; flex-direction: column; gap: 12px; }

.drawer-tab {
  width: 100%; display: flex; align-items: center; justify-content: space-between;
  gap: 10px; padding: 12px 14px; border-radius: 14px; border: 1px solid var(--border);
  background: rgba(20,20,20,.85); color: var(--text); font-size: 13px; font-weight: 600;
  cursor: pointer; transition: border-color .2s, transform .2s;
}
.drawer-tab:disabled { opacity: .5; cursor: not-allowed; }
.drawer-tab:hover:not(:disabled) { border-color: var(--accent); transform: translateY(-1px); }
.drawer-icon { font-size: 16px; }

.drawer-body {
  background: rgba(20,20,20,.85); border: 1px solid var(--border); border-radius: 18px;
  padding: 18px; display: flex; flex-direction: column; gap: 16px;
  max-height: 340px; overflow-y: auto;
}
.drawer-title { font-size: 12px; text-transform: uppercase; letter-spacing: .12em; color: var(--muted); }

/* Durations */
.durations-list { display: flex; flex-direction: column; gap: 6px; }
.duration-row {
  display: flex; justify-content: space-between; align-items: center;
  padding: 8px 12px; border-radius: 10px; background: rgba(255,255,255,.04);
  border: 1px solid var(--border); font-size: 13px;
}
.duration-val { font-weight: 600; color: var(--accent); }

/* Published tab */
.published-section { display: flex; flex-direction: column; gap: 20px; }
.pub-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(300px, 1fr)); gap: 16px; }
.pub-card {
  background: rgba(20,20,20,.85); border: 1px solid var(--border);
  border-radius: 18px; padding: 20px; display: flex; flex-direction: column; gap: 12px;
  transition: transform .2s, box-shadow .2s;
}
.pub-card:hover { transform: translateY(-2px); box-shadow: 0 12px 32px rgba(0,0,0,.35); }
.pub-card-header { display: flex; justify-content: space-between; align-items: flex-start; gap: 12px; }
.pub-title { font-family: 'Syne', sans-serif; font-size: 16px; font-weight: 700; }
.pub-meta { font-size: 13px; color: var(--muted); margin-top: 3px; }
.pub-desc { font-size: 13px; color: rgba(245,245,245,.7); line-height: 1.55; }
.pub-actions { display: flex; gap: 8px; margin-top: 4px; }

.status-badge {
  padding: 4px 12px; border-radius: 999px; font-size: 12px; font-weight: 600;
  flex-shrink: 0;
}
.status-badge.published { background: rgba(34,197,94,.15); border: 1px solid rgba(34,197,94,.35); color: #86efac; }
.status-badge.archived { background: rgba(148,163,184,.1); border: 1px solid rgba(148,163,184,.25); color: #94a3b8; }
.pub-card.archived { opacity: .75; }

/* Form shared */
.form { display: flex; flex-direction: column; gap: 14px; }
.field { display: flex; flex-direction: column; gap: 8px; }
label { font-size: 12px; text-transform: uppercase; letter-spacing: .12em; color: var(--muted); }

input, textarea, select {
  background: rgba(255,255,255,.04); border: 1px solid rgba(255,255,255,.12);
  border-radius: 12px; color: var(--text); padding: 10px 12px;
  font-family: 'DM Sans', sans-serif; font-size: 14px;
}
select { cursor: pointer; }
textarea { resize: vertical; min-height: 80px; max-height: 140px; }
input:focus, textarea:focus, select:focus { outline: none; border-color: var(--accent); }

.coords { display: flex; flex-direction: column; gap: 8px; font-size: 14px; }
.coords strong { color: var(--text); }

.actions { display: flex; flex-wrap: wrap; gap: 10px; }

.btn {
  border-radius: 999px; padding: 10px 18px; font-size: 13px; font-weight: 600;
  border: 1px solid transparent; cursor: pointer;
  transition: transform .15s, box-shadow .2s, background .2s;
  font-family: 'DM Sans', sans-serif;
}
.btn.solid { background: var(--accent); color: #fff; }
.btn.ghost { background: transparent; border-color: var(--border); color: var(--text); }
.btn.danger { background: rgba(255,77,77,.2); border-color: rgba(255,77,77,.5); color: #ffb3b3; }
.btn.small { padding: 7px 14px; font-size: 12px; align-self: flex-start; }
.btn:disabled { opacity: .6; cursor: not-allowed; box-shadow: none; }
.btn:hover:not(:disabled) { transform: translateY(-1px); box-shadow: 0 6px 18px rgba(255,90,30,.2); }

/* Map markers */
:deep(.keypoint-marker) { width: 18px; height: 18px; display: grid; place-items: center; }
:deep(.keypoint-marker span) { width: 12px; height: 12px; border-radius: 50%; background: #ff5a1e; box-shadow: 0 0 0 4px rgba(255,90,30,.25); }
:deep(.pick-marker) { width: 16px; height: 16px; display: grid; place-items: center; }
:deep(.pick-marker span) { width: 10px; height: 10px; border-radius: 50%; background: #ffd28a; box-shadow: 0 0 0 4px rgba(255,210,138,.35); }
:deep(.keypoint-tooltip-wrapper) { background: rgba(12,12,12,.92); border: 1px solid rgba(255,255,255,.12); border-radius: 12px; padding: 8px 10px; color: var(--text); box-shadow: 0 16px 40px rgba(0,0,0,.4); }
:deep(.keypoint-tooltip) { display: flex; flex-direction: column; gap: 6px; align-items: center; text-align: center; }
:deep(.keypoint-tooltip img) { width: 150px; height: 90px; object-fit: cover; border-radius: 10px; }
:deep(.keypoint-placeholder) { width: 150px; height: 90px; border-radius: 10px; background: rgba(255,255,255,.08); display: grid; place-items: center; font-size: 12px; color: var(--muted); }
:deep(.keypoint-title) { font-size: 12px; }

/* Spinner */
.spinner { width: 16px; height: 16px; border: 2px solid rgba(255,255,255,.3); border-top-color: #fff; border-radius: 50%; display: inline-block; animation: spin .7s linear infinite; }
@keyframes spin { to { transform: rotate(360deg); } }

/* Modal */
.modal-overlay {
  position: fixed; inset: 0; background: rgba(0,0,0,.65); display: grid; place-items: center;
  z-index: 1000; backdrop-filter: blur(4px);
}
.modal {
  width: min(540px, 92vw); background: #111; border: 1px solid var(--border);
  border-radius: 22px; padding: 28px; box-shadow: 0 24px 60px rgba(0,0,0,.45);
  max-height: 90vh; overflow-y: auto;
}
.modal-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.modal-header h2 { font-family: 'Syne', sans-serif; font-size: 20px; margin: 0; }
.modal-close { border: none; background: transparent; color: var(--muted); font-size: 28px; cursor: pointer; }
.modal-close:hover { color: var(--accent); }
.alert { padding: 10px 12px; border-radius: 12px; margin-bottom: 16px; font-size: 13px; }
.alert-error { background: rgba(255,77,77,.12); border: 1px solid rgba(255,77,77,.25); color: #ffb3b3; }
.modal-actions { display: flex; gap: 10px; margin-top: 8px; }
.modal-actions .btn { flex: 1; }
.tag-input-group { display: flex; gap: 8px; }
.tag-input-group input { flex: 1; }
.btn-tag { border-radius: 10px; background: rgba(255,255,255,.06); border: 1px solid var(--border); color: var(--text); padding: 10px 14px; }
.tags-display { display: flex; flex-wrap: wrap; gap: 8px; margin-top: 10px; }
.tag-badge { display: inline-flex; align-items: center; gap: 6px; padding: 6px 10px; border-radius: 999px; background: rgba(255,90,30,.14); border: 1px solid rgba(255,90,30,.28); font-size: 12px; color: #ffb3a3; }
.tag-remove { border: none; background: transparent; color: inherit; cursor: pointer; font-size: 16px; line-height: 1; }
.tags-empty { margin-top: 8px; font-size: 12px; color: var(--muted); }

@media (max-width: 1100px) {
  .layout { grid-template-columns: 1fr; }
  .map-panel, .map { min-height: 380px; }
  .drawer-column { width: 100%; max-height: none; }
}
@media (max-width: 720px) {
  .page-header { flex-direction: column; align-items: flex-start; }
  .tabs { flex-wrap: wrap; }
}
</style>
