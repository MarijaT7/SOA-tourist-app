<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import L from 'leaflet'
import 'leaflet/dist/leaflet.css'
import { getAuthHeader } from '../utils/auth'

const keypointIcon = L.divIcon({
  className: 'keypoint-marker',
  html: '<span></span>',
  iconSize: [18, 18],
  iconAnchor: [9, 9],
})

const pickIcon = L.divIcon({
  className: 'pick-marker',
  html: '<span></span>',
  iconSize: [16, 16],
  iconAnchor: [8, 8],
})

const baseUrl = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8078'
const defaultCenter = [44.8, 20.46]
const defaultZoom = 6
const focusZoom = 12

const mapRef = ref(null)
let mapInstance = null
let markersLayer = null
let routeLine = null
let pickMarker = null

const tours = ref([])
const toursLoading = ref(false)
const toursError = ref('')

const selectedTour = ref(null)
const keypoints = ref([])
const keypointsLoading = ref(false)
const keypointsError = ref('')

const selectedKeypoint = ref(null)
const isCreateOpen = ref(false)
const isEditOpen = ref(false)
const isCreateTourOpen = ref(false)

const tagInput = ref('')

const createTourForm = ref({
  title: '',
  description: '',
  difficulty: 'EASY',
  tags: [],
})

const createTourError = ref('')
const createTourSaving = ref(false)

const difficulties = ['EASY', 'MEDIUM', 'HARD']
const mode = ref('create')
const isPickingLocation = ref(false)
const hasPickedLocation = ref(false)
const formError = ref('')
const saving = ref(false)
const deleting = ref(false)

const form = ref({
  name: '',
  description: '',
  imageUrl: '',
  latitude: null,
  longitude: null,
})

const locationLabel = computed(() => {
  if (form.value.latitude == null || form.value.longitude == null) return 'Nije izabrano'
  return `${form.value.latitude.toFixed(5)}, ${form.value.longitude.toFixed(5)}`
})

const getTourId = (tour) => tour?.id ?? tour?.Id

const isSelectedTour = (tour) =>
  selectedTour.value && getTourId(selectedTour.value) === getTourId(tour)

const getTourTags = (tour) =>
  (tour?.tags ?? [])
    .map((tag) => tag?.tagName ?? tag?.name ?? tag)
    .filter((tag) => typeof tag === 'string' && tag.trim().length > 0)

const formatDifficulty = (value) => {
  if (!value) return '—'
  const text = String(value).toLowerCase()
  return text.charAt(0).toUpperCase() + text.slice(1)
}

const initMap = () => {
  if (!mapRef.value) return

  mapInstance = L.map(mapRef.value, { zoomControl: true })
  L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
    attribution: '&copy; OpenStreetMap contributors',
  }).addTo(mapInstance)

  markersLayer = L.layerGroup().addTo(mapInstance)
  mapInstance.setView(defaultCenter, defaultZoom)
  mapInstance.on('click', handleMapClick)
}

const setPickMarker = (latlng) => {
  if (!mapInstance) return

  if (!latlng) {
    if (pickMarker) {
      pickMarker.remove()
      pickMarker = null
    }
    return
  }

  if (!pickMarker) {
    pickMarker = L.marker(latlng, { icon: pickIcon, opacity: 0.95, interactive: false }).addTo(mapInstance)
  } else {
    pickMarker.setLatLng(latlng)
  }
}

const buildTooltipContent = (point) => {
  const container = document.createElement('div')
  container.className = 'keypoint-tooltip'

  if (point.imageUrl) {
    const image = document.createElement('img')
    image.src = point.imageUrl
    image.alt = point.name || 'Ključna tačka'
    container.appendChild(image)
  } else {
    const placeholder = document.createElement('div')
    placeholder.className = 'keypoint-placeholder'
    placeholder.textContent = 'Nema slike'
    container.appendChild(placeholder)
  }

  const title = document.createElement('div')
  title.className = 'keypoint-title'
  title.textContent = point.name || 'Ključna tačka'
  container.appendChild(title)

  return container
}

const beginPickLocation = () => {
  if (!selectedTour.value) {
    formError.value = 'Izaberi turu pre selekcije lokacije.'
    return
  }
  formError.value = ''
  isPickingLocation.value = true
}

const handleMapClick = (event) => {
  if (!isPickingLocation.value) return

  const { lat, lng } = event.latlng
  form.value.latitude = Number(lat.toFixed(6))
  form.value.longitude = Number(lng.toFixed(6))
  hasPickedLocation.value = true
  isPickingLocation.value = false
  setPickMarker([lat, lng])
}

const renderKeypoints = () => {
  if (!mapInstance || !markersLayer) return

  markersLayer.clearLayers()
  if (routeLine) {
    routeLine.remove()
    routeLine = null
  }

  const points = []

  keypoints.value.forEach((point) => {
    if (point.latitude == null || point.longitude == null) return
    const coords = [point.latitude, point.longitude]
    points.push(coords)
    const marker = L.marker(coords, { icon: keypointIcon }).addTo(markersLayer)
    marker.bindTooltip(buildTooltipContent(point), {
      direction: 'top',
      className: 'keypoint-tooltip-wrapper',
      offset: [0, -12],
      opacity: 1,
      sticky: true,
    })
    marker.on('click', () => openEditDrawer(point))
  })

  if (points.length > 1) {
    routeLine = L.polyline(points, {
      color: '#ff5a1e',
      weight: 4,
      opacity: 0.9,
    }).addTo(mapInstance)
  }

  if (points.length === 1) {
    mapInstance.setView(points[0], focusZoom)
  } else if (points.length > 1) {
    mapInstance.fitBounds(points, { padding: [40, 40], maxZoom: focusZoom })
  } else {
    mapInstance.setView(defaultCenter, defaultZoom)
  }
}

const fetchTours = async () => {
  toursLoading.value = true
  toursError.value = ''

  try {
    const response = await fetch(`${baseUrl}/tour-service/api/tours/getMyTours`, {
      headers: {
        ...getAuthHeader(),
      },
    })

    if (!response.ok) {
      const data = await response.json().catch(() => ({}))
      toursError.value = data.message || `Greška pri učitavanju (${response.status}).`
      tours.value = []
      return
    }

    tours.value = await response.json()
  } catch (error) {
    toursError.value = 'Mrežna greška - server nije dostupan.'
  } finally {
    toursLoading.value = false
  }
}

const fetchKeypoints = async () => {
  if (!selectedTour.value) return

  keypointsLoading.value = true
  keypointsError.value = ''

  try {
    const tourId = getTourId(selectedTour.value)
    const response = await fetch(`${baseUrl}/tour-service/api/keypoints/all/${tourId}`, {
      headers: {
        ...getAuthHeader(),
      },
    })

    if (!response.ok) {
      const data = await response.json().catch(() => ({}))
      keypointsError.value = data.message || `Greška pri učitavanju (${response.status}).`
      keypoints.value = []
      return
    }

    keypoints.value = await response.json()
  } catch (error) {
    keypointsError.value = 'Mrežna greška - server nije dostupan.'
  } finally {
    keypointsLoading.value = false
  }
}

const clearTourSelection = () => {
  selectedTour.value = null
  keypoints.value = []
  selectedKeypoint.value = null
  isCreateOpen.value = false
  isEditOpen.value = false
  startCreate()
  formError.value = ''
}

const toggleTour = async (tour) => {
  const tourId = getTourId(tour)
  if (selectedTour.value && getTourId(selectedTour.value) === tourId) {
    clearTourSelection()
    return
  }

  selectedTour.value = tour
  selectedKeypoint.value = null
  keypoints.value = []
  isCreateOpen.value = false
  isEditOpen.value = false
  startCreate()
  await fetchKeypoints()
}

const openCreateDrawer = () => {
  if (!selectedTour.value) {
    formError.value = 'Izaberi turu pre dodavanja ključne tačke.'
    return
  }

  startCreate()
  isCreateOpen.value = true
  isEditOpen.value = false
}

const toggleCreateDrawer = () => {
  if (isCreateOpen.value) {
    isCreateOpen.value = false
    formError.value = ''
    return
  }

  openCreateDrawer()
}

const startCreate = () => {
  mode.value = 'create'
  selectedKeypoint.value = null
  form.value = {
    name: '',
    description: '',
    imageUrl: '',
    latitude: null,
    longitude: null,
  }
  formError.value = ''
  isPickingLocation.value = false
  hasPickedLocation.value = false
  setPickMarker(null)
}

const startEdit = (keypoint) => {
  mode.value = 'edit'
  selectedKeypoint.value = keypoint
  form.value = {
    name: keypoint.name || '',
    description: keypoint.description || '',
    imageUrl: keypoint.imageUrl || '',
    latitude: keypoint.latitude,
    longitude: keypoint.longitude,
  }
  formError.value = ''
  isPickingLocation.value = false
  hasPickedLocation.value = keypoint.latitude != null && keypoint.longitude != null
  setPickMarker([keypoint.latitude, keypoint.longitude])

  if (mapInstance) {
    mapInstance.panTo([keypoint.latitude, keypoint.longitude])
  }
}

const openEditDrawer = (keypoint) => {
  startEdit(keypoint)
  isEditOpen.value = true
  isCreateOpen.value = false
}

const closeEditDrawer = () => {
  isEditOpen.value = false
  selectedKeypoint.value = null
  formError.value = ''
  isPickingLocation.value = false
  hasPickedLocation.value = false
  setPickMarker(null)
}

const toggleKeypoint = (keypoint) => {
  if (selectedKeypoint.value && selectedKeypoint.value.id === keypoint.id) {
    closeEditDrawer()
    return
  }

  openEditDrawer(keypoint)
}

const toggleEditDrawer = () => {
  if (!selectedKeypoint.value) return

  if (isEditOpen.value) {
    closeEditDrawer()
    return
  }

  openEditDrawer(selectedKeypoint.value)
}

const validateForm = () => {
  if (!selectedTour.value) {
    formError.value = 'Izaberi turu pre čuvanja ključne tačke.'
    return false
  }

  if (!form.value.name.trim()) {
    formError.value = 'Naziv je obavezan.'
    return false
  }

  if (!form.value.description.trim()) {
    formError.value = 'Opis je obavezan.'
    return false
  }

  const hasCoords = form.value.latitude != null && form.value.longitude != null
  if (mode.value === 'create' && !hasPickedLocation.value) {
    formError.value = 'Izaberi lokaciju na mapi.'
    return false
  }

  if (mode.value === 'edit' && !hasCoords) {
    formError.value = 'Lokacija je obavezna.'
    return false
  }

  formError.value = ''
  return true
}

const saveKeypoint = async () => {
  if (!validateForm()) return

  saving.value = true

  try {
    const tourId = getTourId(selectedTour.value)
    const payload = {
      tourId,
      name: form.value.name.trim(),
      description: form.value.description.trim(),
      imageUrl: form.value.imageUrl.trim(),
      latitude: form.value.latitude,
      longitude: form.value.longitude,
    }

    const endpoint =
      mode.value === 'create'
        ? `${baseUrl}/tour-service/api/keypoints/create`
        : `${baseUrl}/tour-service/api/keypoints/${selectedKeypoint.value.id}`

    const response = await fetch(endpoint, {
      method: mode.value === 'create' ? 'POST' : 'PUT',
      headers: {
        'Content-Type': 'application/json',
        ...getAuthHeader(),
      },
      body: JSON.stringify(payload),
    })

    if (!response.ok) {
      const data = await response.json().catch(() => ({}))
      formError.value = data.message || `Greška pri čuvanju (${response.status}).`
      return
    }

    await fetchKeypoints()

    if (mode.value === 'create') {
      startCreate()
    } else if (selectedKeypoint.value) {
      const refreshed = keypoints.value.find((point) => point.id === selectedKeypoint.value.id)
      if (refreshed) {
        startEdit(refreshed)
      }
    }
  } catch (error) {
    formError.value = 'Mrežna greška - server nije dostupan.'
  } finally {
    saving.value = false
  }
}

const deleteKeypoint = async () => {
  if (!selectedKeypoint.value) return

  const confirmed = window.confirm('Da li si siguran da želiš da obrišeš tačku?')
  if (!confirmed) return

  deleting.value = true

  try {
    const response = await fetch(
      `${baseUrl}/tour-service/api/keypoints/${selectedKeypoint.value.id}`,
      {
        method: 'DELETE',
        headers: {
          ...getAuthHeader(),
        },
      },
    )

    if (!response.ok) {
      const data = await response.json().catch(() => ({}))
      formError.value = data.message || `Greška pri brisanju (${response.status}).`
      return
    }

    await fetchKeypoints()
    closeEditDrawer()
  } catch (error) {
    formError.value = 'Mrežna greška - server nije dostupan.'
  } finally {
    deleting.value = false
  }
}

const addTag = () => {
  const tag = tagInput.value.trim()

  if (tag && !createTourForm.value.tags.includes(tag)) {
    createTourForm.value.tags.push(tag)
    tagInput.value = ''
  }
}

const removeTag = (index) => {
  createTourForm.value.tags.splice(index, 1)
}

const handleTagInputKeydown = (event) => {
  if (event.key === 'Enter') {
    event.preventDefault()
    addTag()
  }
}

const openCreateTourDialog = () => {
  isCreateTourOpen.value = true

  createTourForm.value = {
    title: '',
    description: '',
    difficulty: 'EASY',
    tags: [],
  }

  createTourError.value = ''
  tagInput.value = ''
}

const closeCreateTourDialog = () => {
  isCreateTourOpen.value = false

  createTourForm.value = {
    title: '',
    description: '',
    difficulty: 'EASY',
    tags: [],
  }

  createTourError.value = ''
  tagInput.value = ''
}

const validateCreateTourForm = () => {
  if (!createTourForm.value.title.trim()) {
    createTourError.value = 'Naslov ture je obavezan.'
    return false
  }

  if (!createTourForm.value.description.trim()) {
    createTourError.value = 'Opis ture je obavezan.'
    return false
  }

  if (createTourForm.value.tags.length === 0) {
    createTourError.value = 'Dodaj bar jedan tag.'
    return false
  }

  return true
}

const submitCreateTour = async (event) => {
  event.preventDefault()

  createTourError.value = ''

  if (!validateCreateTourForm()) return

  createTourSaving.value = true

  try {
    const response = await fetch(`${baseUrl}/tour-service/api/tours/create`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        ...getAuthHeader(),
      },
      body: JSON.stringify(createTourForm.value),
    })

    if (!response.ok) {
      const data = await response.json().catch(() => ({}))

      createTourError.value =
        data.message || `Greška pri kreiranju (${response.status})`

      return
    }

    await fetchTours()

    closeCreateTourDialog()
  } catch (error) {
    createTourError.value =
      'Mrežna greška - server nije dostupan.'
  } finally {
    createTourSaving.value = false
  }
}

onMounted(async () => {
  await nextTick()
  initMap()
  await fetchTours()
})

watch(keypoints, async () => {
  await nextTick()
  renderKeypoints()
})

onBeforeUnmount(() => {
  if (mapInstance) {
    mapInstance.off('click', handleMapClick)
    mapInstance.remove()
  }
})
</script>

<template>
  <div class="tours-page">
    <header class="page-header">
      <div>
        <h1>Moje ture</h1>
        <p>Izaberi turu i upravljaj ključnim tačkama na mapi.</p>
      </div>
      <div>
        <button class="btn solid" @click="openCreateTourDialog">
        + Kreiraj novu turu
        </button>
      </div>
    </header>

    <div class="layout">
      <aside class="panel">
        <div class="section">
          <div class="panel-title">Ture</div>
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
                <div class="item-meta">Opis: {{ tour.description || '—' }}</div>
                <div class="item-meta">Težina: {{ formatDifficulty(tour.difficulty) }}</div>
                <div class="item-meta">Status: {{ tour.status || '—' }}</div>
                <div v-if="getTourTags(tour).length" class="tag-row">
                  <span v-for="tag in getTourTags(tour)" :key="tag" class="tag-pill">{{ tag }}</span>
                </div>
              </div>
            </button>
            <div v-if="tours.length === 0" class="state">Nema tura.</div>
          </div>
        </div>

        <div class="section">
          <div class="panel-title">Ključne tačke</div>
          <div v-if="!selectedTour" class="state">Nijedna tura nije izabrana.</div>
          <div v-else-if="keypointsLoading" class="state">Učitavanje tačaka...</div>
          <div v-else-if="keypointsError" class="state error">{{ keypointsError }}</div>
          <div v-else class="list">
            <button
              v-for="point in keypoints"
              :key="point.id"
              class="item"
              :class="{ active: selectedKeypoint && selectedKeypoint.id === point.id }"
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

      <section class="map-panel">
        <div ref="mapRef" class="map"></div>
        <div v-if="isPickingLocation" class="map-hint">
          Klikni na mapu da izabereš novu lokaciju.
        </div>
      </section>

      <div class="drawer-column">
        <div class="drawer">
          <button class="drawer-tab" type="button" :disabled="!selectedTour" @click="toggleCreateDrawer">
            <span>Dodaj ključnu tačku</span>
            <span class="drawer-icon">{{ isCreateOpen ? '×' : '+' }}</span>
          </button>

          <div v-if="isCreateOpen" class="drawer-body">
            <div class="drawer-title">Nova ključna tačka</div>

            <div class="form">
              <div class="field">
                <label>Naziv</label>
                <input v-model="form.name" type="text" placeholder="Naziv tačke" />
              </div>

              <div class="field">
                <label>Opis</label>
                <textarea v-model="form.description" rows="3" placeholder="Opis tačke"></textarea>
              </div>

              <div class="field">
                <label>Slika (URL)</label>
                <input v-model="form.imageUrl" type="text" placeholder="https://..." />
              </div>

              <div class="coords">
                <div>Koordinate: <strong>{{ locationLabel }}</strong></div>
                <button class="btn ghost small" type="button" @click="beginPickLocation">
                  Izaberi lokaciju na mapi
                </button>
                <div class="hint">Klikni na mapu da potvrdiš lokaciju.</div>
              </div>

              <p v-if="formError" class="state error">{{ formError }}</p>

              <div class="actions">
                <button class="btn solid" type="button" :disabled="saving || !selectedTour" @click="saveKeypoint">
                  <span v-if="!saving">Sačuvaj tačku</span>
                  <span v-else class="spinner"></span>
                </button>
              </div>
            </div>
          </div>
        </div>

        <div class="drawer">
          <button class="drawer-tab" type="button" :disabled="!selectedKeypoint" @click="toggleEditDrawer">
            <span>Izmena ključne tačke</span>
            <span class="drawer-icon">{{ isEditOpen ? '×' : '✎' }}</span>
          </button>

          <div v-if="isEditOpen" class="drawer-body">
            <div class="drawer-title">Izmena ključne tačke</div>

            <div class="form">
              <div class="field">
                <label>Naziv</label>
                <input v-model="form.name" type="text" placeholder="Naziv tačke" />
              </div>

              <div class="field">
                <label>Opis</label>
                <textarea v-model="form.description" rows="3" placeholder="Opis tačke"></textarea>
              </div>

              <div class="field">
                <label>Slika (URL)</label>
                <input v-model="form.imageUrl" type="text" placeholder="https://..." />
              </div>

              <div class="coords">
                <div>Koordinate: <strong>{{ locationLabel }}</strong></div>
                <button class="btn ghost small" type="button" @click="beginPickLocation">
                  Izaberi lokaciju na mapi
                </button>
                <div class="hint">Klikni na mapu da potvrdiš lokaciju.</div>
              </div>

              <p v-if="formError" class="state error">{{ formError }}</p>

              <div class="actions">
                <button class="btn solid" type="button" :disabled="saving || !selectedTour" @click="saveKeypoint">
                  <span v-if="!saving">Sačuvaj izmene</span>
                  <span v-else class="spinner"></span>
                </button>
                <button class="btn danger" type="button" :disabled="deleting" @click="deleteKeypoint">
                  Obriši tačku
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
  <div
  v-if="isCreateTourOpen"
  class="modal-overlay"
  @click="closeCreateTourDialog"
>
  <div class="modal" @click.stop>
    <div class="modal-header">
      <h2>Kreiraj novu turu</h2>

      <button
        class="modal-close"
        @click="closeCreateTourDialog"
      >
        ×
      </button>
    </div>

    <div
      v-if="createTourError"
      class="alert alert-error"
    >
      {{ createTourError }}
    </div>

    <form class="form" @submit.prevent="submitCreateTour">
      <div class="field">
        <label>Naslov ture *</label>

        <input
          v-model="createTourForm.title"
          type="text"
          placeholder="npr. Obilazak Beograda"
          required
        />
      </div>

      <div class="field">
        <label>Opis ture *</label>

        <textarea
          v-model="createTourForm.description"
          rows="5"
          placeholder="Detaljno opišite turu..."
          required
        ></textarea>
      </div>

      <div class="field">
        <label>Težina ture *</label>

        <select
          v-model="createTourForm.difficulty"
          required
        >
          <option
            v-for="diff in difficulties"
            :key="diff"
            :value="diff"
          >
            {{ formatDifficulty(diff) }}
          </option>
        </select>
      </div>

      <div class="field">
        <label>Tagovi *</label>

        <div class="tag-input-group">
          <input
            v-model="tagInput"
            type="text"
            placeholder="Unesite tag"
            @keydown="handleTagInputKeydown"
          />

          <button
            type="button"
            class="btn btn-tag"
            @click="addTag"
          >
            Dodaj
          </button>
        </div>

        <div
          v-if="createTourForm.tags.length > 0"
          class="tags-display"
        >
          <div
            v-for="(tag, index) in createTourForm.tags"
            :key="index"
            class="tag-badge"
          >
            <span>{{ tag }}</span>

            <button
              type="button"
              class="tag-remove"
              @click="removeTag(index)"
            >
              ×
            </button>
          </div>
        </div>

        <div v-else class="tags-empty">
          Nema dodatih tagova
        </div>
      </div>

      <div class="modal-actions">
        <button
          type="button"
          class="btn ghost"
          @click="closeCreateTourDialog"
        >
          Otkaži
        </button>

        <button
          type="submit"
          class="btn solid"
          :disabled="createTourSaving"
        >
          {{ createTourSaving ? 'Kreiram...' : 'Kreiraj turu' }}
        </button>
      </div>
    </form>
  </div>
</div>
</template>

<style scoped>
.tours-page {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  padding: 24px;
  border-radius: 20px;
  background: rgba(20, 20, 20, 0.85);
  border: 1px solid var(--border);
}

.page-header h1 {
  font-family: 'Syne', sans-serif;
  font-size: 28px;
  margin-bottom: 6px;
}

.page-header p {
  color: var(--muted);
}


.layout {
  display: grid;
  grid-template-columns: minmax(220px, 280px) minmax(0, 1.2fr) auto;
  gap: 20px;
  align-items: start;
}

.panel {
  background: rgba(20, 20, 20, 0.85);
  border: 1px solid var(--border);
  border-radius: 18px;
  padding: 18px;
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.section {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.panel-title {
  font-size: 14px;
  text-transform: uppercase;
  letter-spacing: 0.14em;
  color: var(--muted);
}

.list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.item {
  display: flex;
  flex-direction: column;
  gap: 6px;
  text-align: left;
  padding: 12px 14px;
  border-radius: 14px;
  border: 1px solid transparent;
  background: rgba(255, 255, 255, 0.04);
  color: var(--text);
  cursor: pointer;
  transition: border-color 0.2s, transform 0.2s, background 0.2s;
}

.item:hover {
  background: rgba(255, 255, 255, 0.07);
  transform: translateY(-1px);
}

.item.active {
  border-color: var(--accent);
  box-shadow: 0 10px 24px rgba(255, 90, 30, 0.18);
}

.item-title {
  font-weight: 600;
  margin-bottom: 4px;
}

.item-meta {
  font-size: 13px;
  color: var(--muted);
}

.tour-details {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.tag-row {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.tag-pill {
  padding: 4px 10px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.12);
  font-size: 11px;
  letter-spacing: 0.04em;
  text-transform: uppercase;
}

.state {
  font-size: 14px;
  color: var(--muted);
}

.state.error {
  color: #ff4d4d;
}

.map-panel {
  position: relative;
  border-radius: 18px;
  overflow: hidden;
  border: 1px solid var(--border);
  min-height: 520px;
}

.map {
  width: 100%;
  height: 100%;
  min-height: 520px;
}

.map-hint {
  position: absolute;
  top: 16px;
  left: 16px;
  background: rgba(20, 20, 20, 0.9);
  border: 1px solid var(--border);
  color: var(--text);
  padding: 10px 14px;
  border-radius: 12px;
  font-size: 13px;
}

.drawer-column {
  width: 340px;
  display: flex;
  flex-direction: column;
  gap: 14px;
  max-height: 520px;
}

.drawer {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.drawer-tab {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  padding: 12px 14px;
  border-radius: 14px;
  border: 1px solid var(--border);
  background: rgba(20, 20, 20, 0.85);
  color: var(--text);
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: border-color 0.2s, transform 0.2s, background 0.2s;
}

.drawer-tab:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.drawer-tab:hover:not(:disabled) {
  border-color: var(--accent);
  transform: translateY(-1px);
}

.drawer-icon {
  font-size: 16px;
}

.drawer-body {
  background: rgba(20, 20, 20, 0.85);
  border: 1px solid var(--border);
  border-radius: 18px;
  padding: 18px;
  display: flex;
  flex-direction: column;
  gap: 16px;
  max-height: 320px;
  overflow: auto;
}

.drawer-title {
  font-size: 14px;
  text-transform: uppercase;
  letter-spacing: 0.12em;
  color: var(--muted);
}


.form {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.field {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

label {
  font-size: 12px;
  text-transform: uppercase;
  letter-spacing: 0.12em;
  color: var(--muted);
}

input,
textarea {
  background: rgba(255, 255, 255, 0.04);
  border: 1px solid rgba(255, 255, 255, 0.12);
  border-radius: 12px;
  color: var(--text);
  padding: 10px 12px;
  font-family: 'DM Sans', sans-serif;
  font-size: 14px;
}

textarea {
  resize: vertical;
  min-height: 96px;
  max-height: 160px;
}

input:focus,
textarea:focus {
  outline: none;
  border-color: var(--accent);
}

.coords {
  display: flex;
  flex-direction: column;
  gap: 8px;
  font-size: 14px;
}

.coords strong {
  color: var(--text);
}

.hint {
  font-size: 12px;
  color: var(--muted);
}

.actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.btn {
  border-radius: 999px;
  padding: 10px 18px;
  font-size: 13px;
  font-weight: 600;
  border: 1px solid transparent;
  cursor: pointer;
  transition: transform 0.15s, box-shadow 0.2s, background 0.2s;
}

.btn.solid {
  background: var(--accent);
  color: #fff;
}

.btn.ghost {
  background: transparent;
  border-color: var(--border);
  color: var(--text);
}

.btn.danger {
  background: rgba(255, 77, 77, 0.2);
  border-color: rgba(255, 77, 77, 0.5);
  color: #ffb3b3;
}

.btn.small {
  align-self: flex-start;
  padding: 8px 14px;
  font-size: 12px;
}

.btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  box-shadow: none;
}

:deep(.keypoint-marker) {
  width: 18px;
  height: 18px;
  display: grid;
  place-items: center;
}

:deep(.keypoint-marker span) {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: #ff5a1e;
  box-shadow: 0 0 0 4px rgba(255, 90, 30, 0.25);
}

:deep(.pick-marker) {
  width: 16px;
  height: 16px;
  display: grid;
  place-items: center;
}

:deep(.pick-marker span) {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: #ffd28a;
  box-shadow: 0 0 0 4px rgba(255, 210, 138, 0.35);
}

:deep(.keypoint-tooltip-wrapper) {
  background: rgba(12, 12, 12, 0.92);
  border: 1px solid rgba(255, 255, 255, 0.12);
  border-radius: 12px;
  padding: 8px 10px;
  color: var(--text);
  box-shadow: 0 16px 40px rgba(0, 0, 0, 0.4);
}

:deep(.keypoint-tooltip-wrapper .leaflet-tooltip-content) {
  margin: 0;
}

:deep(.keypoint-tooltip) {
  display: flex;
  flex-direction: column;
  gap: 6px;
  align-items: center;
  text-align: center;
}

:deep(.keypoint-tooltip img) {
  width: 150px;
  height: 90px;
  object-fit: cover;
  border-radius: 10px;
}

:deep(.keypoint-placeholder) {
  width: 150px;
  height: 90px;
  border-radius: 10px;
  background: rgba(255, 255, 255, 0.08);
  display: grid;
  place-items: center;
  font-size: 12px;
  color: var(--muted);
}

:deep(.keypoint-title) {
  font-size: 12px;
  letter-spacing: 0.02em;
}

.spinner {
  width: 16px;
  height: 16px;
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-top-color: #fff;
  border-radius: 50%;
  display: inline-block;
  animation: spin 0.7s linear infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

@media (max-width: 1100px) {
  .layout {
    grid-template-columns: 1fr;
  }

  .map-panel,
  .map {
    min-height: 420px;
  }

  .drawer-column,
  .drawer-column.compact {
    width: 100%;
    max-height: none;
  }
}

@media (max-width: 720px) {
  .page-header {
    flex-direction: column;
    align-items: flex-start;
  }
}

.modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.65);
  display: grid;
  place-items: center;
  z-index: 1000;
  backdrop-filter: blur(4px);
}

.modal {
  width: min(520px, 92vw);
  background: #111;
  border: 1px solid var(--border);
  border-radius: 22px;
  padding: 24px;
  box-shadow: 0 24px 60px rgba(0, 0, 0, 0.45);
  max-height: 90vh;
  overflow-y: auto;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.modal-header h2 {
  margin: 0;
  font-size: 22px;
}

.modal-close {
  border: none;
  background: transparent;
  color: var(--muted);
  font-size: 28px;
  cursor: pointer;
}

.modal-close:hover {
  color: var(--accent);
}

.alert {
  padding: 10px 12px;
  border-radius: 12px;
  margin-bottom: 16px;
  font-size: 13px;
}

.alert-error {
  background: rgba(255, 77, 77, 0.12);
  border: 1px solid rgba(255, 77, 77, 0.25);
  color: #ffb3b3;
}

.tag-input-group {
  display: flex;
  gap: 8px;
}

.tag-input-group input {
  flex: 1;
}

.btn-tag {
  border-radius: 10px;
  background: rgba(255, 255, 255, 0.06);
  border: 1px solid var(--border);
  color: var(--text);
}

.tags-display {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 10px;
}

.tag-badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 10px;
  border-radius: 999px;
  background: rgba(255, 90, 30, 0.14);
  border: 1px solid rgba(255, 90, 30, 0.28);
  font-size: 12px;
  color: #ffb3a3;
}

.tag-remove {
  border: none;
  background: transparent;
  color: inherit;
  cursor: pointer;
  font-size: 16px;
}

.tags-empty {
  margin-top: 8px;
  font-size: 12px;
  color: var(--muted);
}

.modal-actions {
  display: flex;
  gap: 10px;
  margin-top: 20px;
}

.modal-actions .btn {
  flex: 1;
}

</style>
