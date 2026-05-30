<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import L from 'leaflet'
import 'leaflet/dist/leaflet.css'
import { getAuthHeader } from '../utils/auth'

const baseUrl = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8078'
const defaultCenter = [44.8, 20.46]
const defaultZoom = 6
const focusZoom = 12

const router = useRouter()

// ===== Leaflet icons =====
const keypointIcon = L.divIcon({
  className: 'keypoint-marker',
  html: '<span></span>',
  iconSize: [18, 18],
  iconAnchor: [9, 9],
})

// ===== Map refs =====
const mapRef = ref(null)
let mapInstance = null
let keypointsLayer = null
let routeLine = null

// ===== Tours =====
const tours = ref([])
const toursLoading = ref(false)
const toursError = ref('')

// ===== Selected tour & keypoints =====
const selectedTour = ref(null)
const keypoints = ref([])
const keypointsLoading = ref(false)
const keypointsError = ref('')

// ===== Computed =====
const sortedKeypoints = computed(() => sortKeypoints(keypoints.value))

// ===== Helper functions =====
const getTourId = (tour) => tour?.id ?? tour?.Id ?? tour?.tourId
const getTourTitle = (tour) => tour?.title ?? tour?.name ?? 'Tura bez naziva'
const getTourDescription = (tour) => tour?.description ?? 'Nema opisa.'
const getTourTags = (tour) =>
  (tour?.tags ?? [])
    .map((tag) => tag?.tagName ?? tag?.name ?? tag)
    .filter((tag) => typeof tag === 'string' && tag.trim().length > 0)

const formatDifficulty = (value) => {
  if (!value) return '—'
  const text = String(value).toLowerCase()
  return text.charAt(0).toUpperCase() + text.slice(1)
}

const getKeypointId = (point) => point?.id ?? point?.keyPointId ?? point?.keypointId
const getKeypointTitle = (point) => point?.name ?? point?.title ?? 'Kljucna tacka'
const getKeypointCoords = (point) => {
  const latitude = Number(point?.latitude ?? point?.lat)
  const longitude = Number(point?.longitude ?? point?.lng)
  if (!Number.isFinite(latitude) || !Number.isFinite(longitude)) return null
  return { latitude, longitude }
}

const sortKeypoints = (items) => {
  if (!Array.isArray(items)) return []
  return [...items].sort((a, b) => {
    const left = a?.order ?? a?.sequence ?? a?.position ?? a?.rank ?? 0
    const right = b?.order ?? b?.sequence ?? b?.position ?? b?.rank ?? 0
    return Number(left) - Number(right)
  })
}

const isSelectedTour = (tour) =>
  selectedTour.value && getTourId(selectedTour.value) === getTourId(tour)

const selectTour = (tour) => {
  if (!tour) { selectedTour.value = null; return }
  if (isSelectedTour(tour)) { selectedTour.value = null; return }
  selectedTour.value = tour
}

// ===== Map =====
const initMap = () => {
  if (!mapRef.value) return
  mapInstance = L.map(mapRef.value, { zoomControl: true })
  L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
    attribution: '&copy; OpenStreetMap contributors',
  }).addTo(mapInstance)
  keypointsLayer = L.layerGroup().addTo(mapInstance)
  mapInstance.setView(defaultCenter, defaultZoom)
}

const buildTooltipContent = (point) => {
  const container = document.createElement('div')
  container.className = 'keypoint-tooltip'
  const title = document.createElement('div')
  title.className = 'keypoint-title'
  title.textContent = getKeypointTitle(point)
  container.appendChild(title)
  return container
}

const renderKeypoints = () => {
  if (!mapInstance || !keypointsLayer) return
  keypointsLayer.clearLayers()
  if (routeLine) { routeLine.remove(); routeLine = null }

  const points = []
  sortedKeypoints.value.forEach((point) => {
    const coords = getKeypointCoords(point)
    if (!coords) return
    const latlng = [coords.latitude, coords.longitude]
    points.push(latlng)
    const marker = L.marker(latlng, { icon: keypointIcon }).addTo(keypointsLayer)
    marker.bindTooltip(buildTooltipContent(point), {
      direction: 'top',
      className: 'keypoint-tooltip-wrapper',
      offset: [0, -12],
      opacity: 1,
      sticky: true,
    })
  })

  if (points.length > 1) {
    routeLine = L.polyline(points, { color: '#ff5a1e', weight: 3, opacity: 0.8 }).addTo(mapInstance)
  }
  if (points.length === 1) {
    mapInstance.setView(points[0], focusZoom)
  } else if (points.length > 1) {
    mapInstance.fitBounds(points, { padding: [40, 40], maxZoom: focusZoom })
  } else {
    mapInstance.setView(defaultCenter, defaultZoom)
  }
}

// ===== API calls =====
const fetchPurchasedTours = async () => {
  toursLoading.value = true
  toursError.value = ''
  try {
    const response = await fetch(`${baseUrl}/tour-service/api/tours/purchasedTours`, {
      headers: { ...getAuthHeader() },
    })
    if (!response.ok) {
      const data = await response.json().catch(() => ({}))
      toursError.value = data.message || `Greska pri ucitavanju (${response.status}).`
      tours.value = []
      return
    }
    tours.value = await response.json()
  } catch {
    toursError.value = 'Mrezna greska - server nije dostupan.'
  } finally {
    toursLoading.value = false
  }
}

const fetchKeypoints = async (tour) => {
  if (!tour) return
  keypointsLoading.value = true
  keypointsError.value = ''
  try {
    const tourId = getTourId(tour)
    const response = await fetch(`${baseUrl}/tour-service/api/keypoints/all/${tourId}`, {
      headers: { ...getAuthHeader() },
    })
    if (!response.ok) {
      const data = await response.json().catch(() => ({}))
      keypointsError.value = data.message || `Greska pri ucitavanju (${response.status}).`
      keypoints.value = []
      return
    }
    keypoints.value = await response.json()
  } catch {
    keypointsError.value = 'Mrezna greska - server nije dostupan.'
  } finally {
    keypointsLoading.value = false
  }
}

// ===== Navigation =====
const goToExecution = (tour) => {
  const tourId = getTourId(tour)
  if (!tourId) return
  router.push(`/tour-execution/${tourId}`)
}

// ===== Watchers =====
watch(selectedTour, async (tour) => {
  if (!tour) { keypoints.value = []; keypointsError.value = ''; return }
  await fetchKeypoints(tour)
})

watch(sortedKeypoints, renderKeypoints, { deep: true })

// ===== Lifecycle =====
onMounted(async () => {
  await nextTick()
  initMap()
  await fetchPurchasedTours()
})

onBeforeUnmount(() => {
  if (mapInstance) mapInstance.remove()
})
</script>

<template>
  <div class="purchased-page">
    <header class="page-header">
      <div>
        <h1>Kupljene ture</h1>
        <p>Izaberi turu da vidis detalje i kljucne tacke, zatim je pokreni.</p>
      </div>
    </header>

    <div class="layout">
      <!-- Leva kolona: lista tura -->
      <aside class="panel">
        <div class="panel-title">Lista tura</div>

        <div v-if="toursLoading" class="state">Ucitavanje tura...</div>
        <p v-if="toursError" class="state error">{{ toursError }}</p>
        <div v-if="!toursLoading && !toursError && tours.length === 0" class="state">
          Trenutno nemas kupljenih tura.
        </div>

        <div class="tour-list">
          <button
            v-for="tour in tours"
            :key="getTourId(tour)"
            type="button"
            class="tour-card"
            :class="{ selected: isSelectedTour(tour) }"
            @click="selectTour(tour)"
          >
            <div class="tour-title">{{ getTourTitle(tour) }}</div>
            <div class="tour-meta">
              <span class="pill">{{ formatDifficulty(tour.difficulty) }}</span>
              <span v-if="tour.lengthInKm" class="pill">{{ tour.lengthInKm }} km</span>
            </div>
            <p class="tour-desc">{{ getTourDescription(tour) }}</p>
            <div v-if="getTourTags(tour).length" class="tour-tags">
              <span v-for="tag in getTourTags(tour)" :key="tag" class="tag">#{{ tag }}</span>
            </div>
          </button>
        </div>
      </aside>

      <!-- Srednja kolona: mapa sa rutom -->
      <section class="map-panel">
        <div ref="mapRef" class="map"></div>
        <div class="map-hint">
          <span v-if="!selectedTour">Izaberi turu da vidis rutu kljucnih tacaka na mapi.</span>
          <span v-else-if="keypointsLoading">Ucitavanje kljucnih tacaka...</span>
          <span v-else-if="sortedKeypoints.length === 0">Ova tura nema kljucnih tacaka.</span>
          <span v-else>Ruta ture prikazana na mapi.</span>
        </div>
      </section>

      <!-- Desna kolona: detalji izabrane ture + kljucne tacke -->
      <aside class="drawer-column">
        <div class="drawer">
          <div class="drawer-title">Detalji ture</div>

          <div v-if="!selectedTour" class="state">Izaberi turu sa liste levo.</div>

          <div v-else class="execution-info">
            <div class="info-row">
              <span>Naziv</span>
              <strong>{{ getTourTitle(selectedTour) }}</strong>
            </div>
            <div class="info-row" v-if="selectedTour.difficulty">
              <span>Tezina</span>
              <strong>{{ formatDifficulty(selectedTour.difficulty) }}</strong>
            </div>
            <div class="info-row" v-if="selectedTour.lengthInKm">
              <span>Duzina</span>
              <strong>{{ selectedTour.lengthInKm }} km</strong>
            </div>
            <div class="info-row" v-if="selectedTour.price != null">
              <span>Cena</span>
              <strong>{{ selectedTour.price === 0 ? 'Besplatno' : selectedTour.price + ' RSD' }}</strong>
            </div>
            <p class="tour-desc-detail">{{ getTourDescription(selectedTour) }}</p>
            <div v-if="getTourTags(selectedTour).length" class="tour-tags">
              <span v-for="tag in getTourTags(selectedTour)" :key="tag" class="tag">#{{ tag }}</span>
            </div>
          </div>

          <div v-if="selectedTour" class="drawer-actions">
            <button class="btn solid" type="button" @click="goToExecution(selectedTour)">
              Pokreni turu
            </button>
            <button
              class="btn ghost"
              type="button"
              :disabled="keypointsLoading"
              @click="fetchKeypoints(selectedTour)"
            >
              Osvezi tacke
            </button>
          </div>
        </div>

        <div class="drawer">
          <div class="drawer-title">Kljucne tacke</div>

          <div v-if="!selectedTour" class="state">Izaberi turu da vidis kljucne tacke.</div>
          <div v-else-if="keypointsLoading" class="state">Ucitavanje kljucnih tacaka...</div>
          <div v-else-if="keypointsError" class="state error">{{ keypointsError }}</div>
          <div v-else-if="sortedKeypoints.length === 0" class="state">Kljucne tacke nisu dostupne.</div>
          <div v-else>
            <div class="progress">{{ sortedKeypoints.length }} kljucnih tacaka</div>
            <ul class="keypoint-list">
              <li v-for="point in sortedKeypoints" :key="getKeypointId(point)">
                <span class="dot"></span>
                <div>
                  <div class="kp-title">{{ getKeypointTitle(point) }}</div>
                  <div class="kp-coords" v-if="getKeypointCoords(point)">
                    {{ getKeypointCoords(point).latitude.toFixed(5) }},
                    {{ getKeypointCoords(point).longitude.toFixed(5) }}
                  </div>
                </div>
              </li>
            </ul>
          </div>
        </div>
      </aside>
    </div>
  </div>
</template>

<style scoped>
.purchased-page {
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
  grid-template-columns: minmax(240px, 320px) minmax(0, 1.4fr) minmax(260px, 340px);
  gap: 20px;
  align-items: start;
}

.panel,
.drawer {
  background: rgba(20, 20, 20, 0.85);
  border: 1px solid var(--border);
  border-radius: 18px;
  padding: 18px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.panel-title,
.drawer-title {
  font-size: 14px;
  text-transform: uppercase;
  letter-spacing: 0.14em;
  color: var(--muted);
}

.tour-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.tour-card {
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid transparent;
  border-radius: 16px;
  padding: 14px;
  text-align: left;
  cursor: pointer;
  transition: border-color 0.2s, transform 0.2s, box-shadow 0.2s;
  color: inherit;
}

.tour-card:hover {
  transform: translateY(-1px);
  border-color: rgba(255, 255, 255, 0.12);
}

.tour-card.selected {
  border-color: rgba(255, 90, 30, 0.7);
  box-shadow: 0 0 0 1px rgba(255, 90, 30, 0.3);
}

.tour-title {
  font-weight: 600;
  margin-bottom: 6px;
}

.tour-meta {
  display: flex;
  gap: 8px;
  margin-bottom: 8px;
}

.pill {
  padding: 4px 10px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.08);
  font-size: 12px;
  color: var(--muted);
}

.tour-desc {
  font-size: 14px;
  color: var(--muted);
  margin-bottom: 8px;
}

.tour-desc-detail {
  font-size: 13px;
  color: var(--muted);
  line-height: 1.5;
}

.tour-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.tag {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.45);
}

.map-panel {
  position: relative;
  background: rgba(20, 20, 20, 0.85);
  border: 1px solid var(--border);
  border-radius: 18px;
  overflow: hidden;
}

.map {
  height: 520px;
}

.map-hint {
  position: absolute;
  left: 20px;
  bottom: 18px;
  background: rgba(13, 13, 13, 0.8);
  border: 1px solid var(--border);
  border-radius: 999px;
  padding: 8px 14px;
  font-size: 12px;
  color: var(--muted);
}

.drawer-column {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.state {
  font-size: 14px;
  color: var(--muted);
}

.state.error {
  color: #fca5a5;
}

.execution-info {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.info-row {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  font-size: 14px;
  color: var(--muted);
}

.info-row strong {
  color: var(--text);
  text-align: right;
}

.progress {
  font-size: 13px;
  color: var(--muted);
  margin-bottom: 10px;
}

.keypoint-list {
  list-style: none;
  padding: 0;
  margin: 0;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.keypoint-list li {
  display: flex;
  gap: 10px;
  align-items: center;
  font-size: 14px;
  color: var(--muted);
}

.keypoint-list .dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.2);
  flex-shrink: 0;
}

.kp-title {
  font-weight: 600;
  color: var(--text);
  font-size: 14px;
}

.kp-coords {
  font-size: 12px;
  color: var(--muted);
}

.drawer-actions {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.btn {
  border-radius: 999px;
  padding: 8px 16px;
  font-size: 13px;
  font-weight: 600;
  letter-spacing: 0.02em;
  border: 1px solid transparent;
  cursor: pointer;
  transition: transform 0.15s, box-shadow 0.2s;
  background: transparent;
  color: var(--text);
}

.btn.solid {
  background: var(--accent);
  color: #fff;
}

.btn.ghost {
  border-color: var(--border);
}

.btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  transform: none;
}

.keypoint-marker span {
  display: block;
  width: 14px;
  height: 14px;
  border-radius: 50%;
  border: 2px solid #ff5a1e;
  background: rgba(255, 90, 30, 0.2);
  box-shadow: 0 0 10px rgba(255, 90, 30, 0.3);
}

.keypoint-tooltip-wrapper {
  background: rgba(15, 15, 15, 0.95);
  border: 1px solid rgba(255, 255, 255, 0.08);
  color: var(--text);
  border-radius: 12px;
  padding: 10px 12px;
}

.keypoint-tooltip {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.keypoint-title {
  font-weight: 600;
  font-size: 13px;
}

@media (max-width: 1100px) {
  .layout {
    grid-template-columns: 1fr;
  }

  .map {
    height: 420px;
  }
}
</style>