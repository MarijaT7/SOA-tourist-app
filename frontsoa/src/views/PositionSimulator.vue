<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import L from 'leaflet'
import 'leaflet/dist/leaflet.css'
import { getAuthHeader, getToken, parseJwt } from '../utils/auth'

const baseUrl = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8078'
const defaultCenter = [44.8, 20.46]
const defaultZoom = 6
const focusZoom = 13

const mapRef = ref(null)
let mapInstance = null
let locationMarker = null

const locationIcon = L.divIcon({
  className: 'location-marker',
  html: '<span></span>',
  iconSize: [18, 18],
  iconAnchor: [9, 9],
})

const positionId = ref(null)
const location = ref({
  latitude: null,
  longitude: null,
})

const form = ref({
  latitude: '',
  longitude: '',
})

const loading = ref(false)
const saving = ref(false)
const error = ref('')

const hasLocation = computed(() => location.value.latitude != null && location.value.longitude != null)

const statusLabel = computed(() => {
  if (loading.value) return 'Ucitavanje...'
  if (saving.value) return 'Cuvanje...'
  return hasLocation.value ? 'Lokacija aktivna' : 'Lokacija nije definisana'
})

const locationLabel = computed(() => {
  if (!hasLocation.value) return 'Nisu definisane'
  return `${location.value.latitude.toFixed(5)}, ${location.value.longitude.toFixed(5)}`
})

const storageKey = () => {
  const payload = parseJwt(getToken())
  const rawId = payload?.id ?? payload?.userId ?? payload?.userid ?? payload?.sub
  return rawId ? `tour_execution_id_${rawId}` : 'tour_execution_id_session'
}

const loadStoredPositionId = () => {
  const value = sessionStorage.getItem(storageKey())
  if (!value) return null
  const numeric = Number(value)
  return Number.isFinite(numeric) ? numeric : null
}

const storePositionId = (id) => {
  if (id == null) return
  sessionStorage.setItem(storageKey(), String(id))
}

const clearStoredPositionId = () => {
  sessionStorage.removeItem(storageKey())
}

const syncForm = (latitude, longitude) => {
  form.value.latitude = latitude != null ? latitude.toFixed(6) : ''
  form.value.longitude = longitude != null ? longitude.toFixed(6) : ''
}

const setLocationMarker = (latlng) => {
  if (!mapInstance) return

  if (!latlng) {
    if (locationMarker) {
      locationMarker.remove()
      locationMarker = null
    }
    return
  }

  if (!locationMarker) {
    locationMarker = L.marker(latlng, { icon: locationIcon }).addTo(mapInstance)
  } else {
    locationMarker.setLatLng(latlng)
  }
}

const applyLocation = (latitude, longitude) => {
  if (!Number.isFinite(latitude) || !Number.isFinite(longitude)) return

  location.value = {
    latitude,
    longitude,
  }
  syncForm(latitude, longitude)
  setLocationMarker([latitude, longitude])

  if (mapInstance) {
    mapInstance.setView([latitude, longitude], focusZoom)
  }
}

const initMap = () => {
  if (!mapRef.value) return

  mapInstance = L.map(mapRef.value, { zoomControl: true })
  L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
    attribution: '&copy; OpenStreetMap contributors',
  }).addTo(mapInstance)

  mapInstance.setView(defaultCenter, defaultZoom)
  mapInstance.on('click', handleMapClick)
}

const normalizeNumberInput = (value) => {
  const normalized = String(value ?? '').trim().replace(',', '.')
  if (!normalized) return null
  const numeric = Number(normalized)
  return Number.isFinite(numeric) ? numeric : null
}

const validateCoords = (latitude, longitude) => {
  if (!Number.isFinite(latitude) || !Number.isFinite(longitude)) return false
  if (latitude < -90 || latitude > 90) return false
  if (longitude < -180 || longitude > 180) return false
  return true
}

const fetchPosition = async () => {
  const storedId = loadStoredPositionId()
  if (!storedId) {
    positionId.value = null
    location.value = { latitude: null, longitude: null }
    syncForm(null, null)
    setLocationMarker(null)
    return
  }

  positionId.value = storedId
  loading.value = true
  error.value = ''

  try {
    const response = await fetch(`${baseUrl}/tour-service/api/tour-executions/${storedId}`, {
      headers: {
        ...getAuthHeader(),
      },
    })

    if (!response.ok) {
      if (response.status === 404) {
        clearStoredPositionId()
        positionId.value = null
        location.value = { latitude: null, longitude: null }
        syncForm(null, null)
        setLocationMarker(null)
        error.value = 'Lokacija nije pronadjena. Klikni na mapu da je kreiras.'
        return
      }

      const data = await response.json().catch(() => ({}))
      error.value = data.message || `Greska pri ucitavanju (${response.status}).`
      return
    }

    const data = await response.json()
    const latitude = Number(data.currentLatitude ?? data.latitude)
    const longitude = Number(data.currentLongitude ?? data.longitude)
    applyLocation(latitude, longitude)
  } catch (err) {
    error.value = 'Mrezna greska - server nije dostupan.'
  } finally {
    loading.value = false
  }
}

const persistLocation = async (latitude, longitude) => {
  if (saving.value) return

  if (!validateCoords(latitude, longitude)) {
    error.value = 'Unesi validne koordinate.'
    return
  }

  saving.value = true
  error.value = ''

  try {
    const endpoint = positionId.value
      ? `${baseUrl}/tour-service/api/tour-executions/${positionId.value}/update-position`
      : `${baseUrl}/tour-service/api/tour-executions`

    const payload = positionId.value
      ? { longitude, latitude }
      : { currentLongitude: longitude, currentLatitude: latitude }

    const response = await fetch(endpoint, {
      method: positionId.value ? 'PUT' : 'POST',
      headers: {
        'Content-Type': 'application/json',
        ...getAuthHeader(),
      },
      body: JSON.stringify(payload),
    })

    if (!response.ok) {
      const data = await response.json().catch(() => ({}))
      error.value = data.message || `Greska pri cuvanju (${response.status}).`
      return
    }

    const data = await response.json()
    if (data?.id != null) {
      positionId.value = data.id
      storePositionId(data.id)
    }

    const nextLatitude = Number(data.currentLatitude ?? data.latitude ?? latitude)
    const nextLongitude = Number(data.currentLongitude ?? data.longitude ?? longitude)
    applyLocation(nextLatitude, nextLongitude)
  } catch (err) {
    error.value = 'Mrezna greska - server nije dostupan.'
  } finally {
    saving.value = false
  }
}

const handleMapClick = async (event) => {
  if (saving.value) return

  const latitude = Number(event.latlng.lat.toFixed(6))
  const longitude = Number(event.latlng.lng.toFixed(6))
  form.value.latitude = latitude.toFixed(6)
  form.value.longitude = longitude.toFixed(6)
  await persistLocation(latitude, longitude)
}

const saveFromForm = async () => {
  const latitude = normalizeNumberInput(form.value.latitude)
  const longitude = normalizeNumberInput(form.value.longitude)

  if (!validateCoords(latitude, longitude)) {
    error.value = 'Unesi validne koordinate.'
    return
  }

  await persistLocation(latitude, longitude)
}

onMounted(async () => {
  await nextTick()
  initMap()
  await fetchPosition()
})

onBeforeUnmount(() => {
  if (mapInstance) {
    mapInstance.off('click', handleMapClick)
    mapInstance.remove()
  }
})
</script>

<template>
  <div class="simulator-page">
    <header class="page-header">
      <div>
        <h1>Simulator pozicije</h1>
        <p>Klikni na mapu ili unesi koordinate da postavis svoju trenutnu lokaciju.</p>
      </div>
      <div class="status-pill" :class="{ active: hasLocation }">{{ statusLabel }}</div>
    </header>

    <div class="layout">
      <aside class="panel">
        <div class="section">
          <div class="panel-title">Trenutna lokacija</div>
          <div class="coords">
            <div>Koordinate: <strong>{{ locationLabel }}</strong></div>
          </div>
          <div v-if="loading" class="state">Ucitavanje lokacije...</div>
          <p v-if="error" class="state error">{{ error }}</p>
        </div>

        <div class="section">
          <div class="panel-title">Uputstvo</div>
          <p class="state">
            Klikni na mapu da automatski sačuvaš trenutnu lokaciju. Lokacija je dostupna samo tebi.
          </p>
        </div>
      </aside>

      <section class="map-panel">
        <div ref="mapRef" class="map"></div>
        <div v-if="!saving" class="map-hint">
          Klikni na mapu da {{ hasLocation ? 'promenis' : 'postavis' }} lokaciju.
        </div>
        <div v-else class="map-hint saving">Azuriranje lokacije...</div>
      </section>

      <aside class="drawer-column">
        <div class="drawer">
          <div class="drawer-title">Ručni unos</div>
          <div class="form">
            <div class="field">
              <label>Geografska širina</label>
              <div class="hint">Dozvoljen opseg: -90...90</div>
              <input v-model="form.latitude" type="text" placeholder="44.7866" />
            </div>
            <div class="field">
              <label>Geografska dužina</label>
              <div class="hint">Dozvoljen opseg: -180...180</div>
              <input v-model="form.longitude" type="text" placeholder="20.4489" />
            </div>
            <div class="actions">
              <button class="btn solid" type="button" :disabled="saving" @click="saveFromForm">
                <span v-if="!saving">Sačuvaj lokaciju</span>
                <span v-else class="spinner"></span>
              </button>
              <button class="btn ghost" type="button" :disabled="loading" @click="fetchPosition">
                Osveži iz baze
              </button>
            </div>
          </div>
        </div>
      </aside>
    </div>
  </div>
</template>

<style scoped>
.simulator-page {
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

.status-pill {
  padding: 8px 14px;
  border-radius: 999px;
  font-size: 12px;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  background: rgba(255, 255, 255, 0.06);
  border: 1px solid var(--border);
  color: var(--muted);
}

.status-pill.active {
  color: #fff;
  background: rgba(255, 90, 30, 0.2);
  border-color: rgba(255, 90, 30, 0.5);
}

.layout {
  display: grid;
  grid-template-columns: minmax(220px, 280px) minmax(0, 1.2fr) minmax(240px, 320px);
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

.state {
  font-size: 14px;
  color: var(--muted);
}

.state.error {
  color: #ff4d4d;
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

.meta {
  font-size: 12px;
  color: var(--muted);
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

.map-hint.saving {
  border-color: rgba(255, 90, 30, 0.4);
  color: #ffd2bf;
}

.drawer-column {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.drawer {
  background: rgba(20, 20, 20, 0.85);
  border: 1px solid var(--border);
  border-radius: 18px;
  padding: 18px;
  display: flex;
  flex-direction: column;
  gap: 16px;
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

input {
  background: rgba(255, 255, 255, 0.04);
  border: 1px solid rgba(255, 255, 255, 0.12);
  border-radius: 12px;
  color: var(--text);
  padding: 10px 12px;
  font-family: 'DM Sans', sans-serif;
  font-size: 14px;
}

input:focus {
  outline: none;
  border-color: var(--accent);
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

.btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  box-shadow: none;
}

:deep(.location-marker) {
  width: 18px;
  height: 18px;
  display: grid;
  place-items: center;
}

:deep(.location-marker span) {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: #ff5a1e;
  box-shadow: 0 0 0 4px rgba(255, 90, 30, 0.25);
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
}

@media (max-width: 720px) {
  .page-header {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
