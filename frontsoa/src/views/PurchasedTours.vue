<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { onBeforeRouteLeave } from 'vue-router'
import L from 'leaflet'
import 'leaflet/dist/leaflet.css'
import { getAuthHeader, getToken, parseJwt } from '../utils/auth'

const baseUrl = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8078'
const defaultCenter = [44.8, 20.46]
const defaultZoom = 6
const focusZoom = 12
const pollInterval = 10000

const keypointIcon = L.divIcon({
  className: 'keypoint-marker',
  html: '<span></span>',
  iconSize: [18, 18],
  iconAnchor: [9, 9],
})

const keypointCompletedIcon = L.divIcon({
  className: 'keypoint-marker completed',
  html: '<span></span>',
  iconSize: [18, 18],
  iconAnchor: [9, 9],
})

const locationIcon = L.divIcon({
  className: 'location-marker',
  html: '<span></span>',
  iconSize: [18, 18],
  iconAnchor: [9, 9],
})

const mapRef = ref(null)
let mapInstance = null
let keypointsLayer = null
let routeLine = null
let locationMarker = null

const tours = ref([])
const toursLoading = ref(false)
const toursError = ref('')

const selectedTour = ref(null)
const keypoints = ref([])
const keypointsLoading = ref(false)
const keypointsError = ref('')

const activeExecution = ref(null)
const activeTour = ref(null)
const executionState = ref('idle')
const actionError = ref('')
const actionMessage = ref('')
const completedKeypointIds = ref([])

const positionId = ref(null)
const currentPosition = ref({ latitude: null, longitude: null })
const positionError = ref('')
const positionLoading = ref(false)
const positionSaving = ref(false)
const checkingNearby = ref(false)

const isActive = computed(() => executionState.value === 'active')
const isStarting = computed(() => executionState.value === 'starting')
const hasEnded = computed(() => ['completed', 'abandoned'].includes(executionState.value))
const canStart = computed(() => Boolean(selectedTour.value) && !isActive.value && !isStarting.value)
const canChangeSelection = computed(() => !isActive.value && !isStarting.value)

const statusLabel = computed(() => {
  if (isStarting.value) return 'Pokretanje...'
  if (isActive.value) return 'Aktivna tura'
  if (executionState.value === 'completed') return 'Tura zavrsena'
  if (executionState.value === 'abandoned') return 'Tura napustena'
  return 'Nema aktivne ture'
})

const statusClass = computed(() => ({
  active: isActive.value,
  warning: isStarting.value,
  ended: hasEnded.value,
}))

const hasPosition = computed(
  () => Number.isFinite(currentPosition.value.latitude) && Number.isFinite(currentPosition.value.longitude)
)

const currentPositionLabel = computed(() => {
  if (!hasPosition.value) return 'Nije dostupna'
  const lat = currentPosition.value.latitude
  const lng = currentPosition.value.longitude
  return `${lat.toFixed(5)}, ${lng.toFixed(5)}`
})

const sortedKeypoints = computed(() => sortKeypoints(keypoints.value))

const completedCount = computed(() => completedKeypointIds.value.length)
const totalKeypoints = computed(() => sortedKeypoints.value.length)
const isTourComplete = computed(() => totalKeypoints.value > 0 && completedCount.value >= totalKeypoints.value)

const activeTourTitle = computed(() => getTourTitle(activeTour.value || selectedTour.value))

const lastActivityLabel = computed(() => {
  const raw = getExecutionLastActivity(activeExecution.value)
  return formatDateTime(raw)
})

const mapHint = computed(() => {
  if (!selectedTour.value) {
    return 'Izaberi turu da bi video kljucne tacke. Klikni na mapu da postavis lokaciju.'
  }
  if (keypointsLoading.value) return 'Ucitavanje kljucnih tacaka...'
  if (positionSaving.value) return 'Azuriranje lokacije...'
  if (!hasPosition.value) return 'Klikni na mapu da postavis lokaciju.'
  if (isActive.value) return 'Lokacija se proverava na svakih 10 sekundi.'
  return 'Klikni na mapu da promenis lokaciju ili pokreni turu.'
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
  positionId.value = id
  sessionStorage.setItem(storageKey(), String(id))
}

const clearStoredPositionId = () => {
  positionId.value = null
  sessionStorage.removeItem(storageKey())
}

const ensurePositionId = () => {
  if (positionId.value != null) return positionId.value
  const stored = loadStoredPositionId()
  positionId.value = stored
  return stored
}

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

const isKeypointCompleted = (point) => {
  const id = getKeypointId(point)
  if (id == null) return false
  return completedKeypointIds.value.includes(String(id))
}

const normalizeCompletedList = (list) => {
  if (!Array.isArray(list)) return []
  return list
    .map((item) => item?.id ?? item?.keyPointId ?? item?.keypointId ?? item)
    .filter((id) => id != null)
    .map((id) => String(id))
}

const extractCompletedKeypointIds = (execution) => {
  if (!execution) return []

  const candidates = [
    execution.completedKeyPoints,
    execution.completedKeypoints,
    execution.completedKeyPointIds,
    execution.completedKeypointIds,
    execution.keyPointsCompleted,
    execution.keypointsCompleted,
  ]

  for (const list of candidates) {
    const ids = normalizeCompletedList(list)
    if (ids.length > 0) return ids
  }

  const maybeKeypoints = execution.keyPoints ?? execution.keypoints ?? execution.tourKeyPoints
  if (Array.isArray(maybeKeypoints)) {
    const ids = maybeKeypoints
      .filter((kp) => kp?.completed || kp?.completedOn || kp?.completedAt || kp?.reachedAt)
      .map((kp) => kp?.id ?? kp?.keyPointId ?? kp?.keypointId)
      .filter((id) => id != null)
      .map((id) => String(id))

    if (ids.length > 0) return ids
  }

  return []
}

const isTourCompleteNow = (completedIds) => {
  if (!Array.isArray(completedIds)) return false
  return sortedKeypoints.value.length > 0 && completedIds.length >= sortedKeypoints.value.length
}

const getExecutionId = (execution) =>
  execution?.id ?? execution?.executionId ?? execution?.tourExecutionId ?? execution?.tourExecution?.id

const getExecutionLastActivity = (execution) =>
  execution?.lastActivity ??
  execution?.lastActivityDateTime ??
  execution?.lastActivityAt ??
  execution?.lastActivityTime

const normalizeExecutionStatus = (execution) => {
  const raw = execution?.status ?? execution?.executionStatus ?? execution?.state
  if (!raw) return null
  const normalized = String(raw).toLowerCase()
  if (normalized === 'active') return 'active'
  if (normalized === 'completed') return 'completed'
  if (normalized === 'abandoned') return 'abandoned'
  return null
}

const formatDateTime = (value) => {
  if (!value) return '—'
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return '—'
  return new Intl.DateTimeFormat('sr-RS', {
    dateStyle: 'medium',
    timeStyle: 'short',
  }).format(date)
}

const initMap = () => {
  if (!mapRef.value) return

  mapInstance = L.map(mapRef.value, { zoomControl: true })
  L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
    attribution: '&copy; OpenStreetMap contributors',
  }).addTo(mapInstance)

  keypointsLayer = L.layerGroup().addTo(mapInstance)
  mapInstance.setView(defaultCenter, defaultZoom)
  mapInstance.on('click', handleMapClick)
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

const applyCurrentPosition = (latitude, longitude) => {
  if (!Number.isFinite(latitude) || !Number.isFinite(longitude)) return
  currentPosition.value = { latitude, longitude }
  setLocationMarker([latitude, longitude])
  if (mapInstance) {
    mapInstance.panTo([latitude, longitude])
  }
}

const validateCoords = (latitude, longitude) => {
  if (!Number.isFinite(latitude) || !Number.isFinite(longitude)) return false
  if (latitude < -90 || latitude > 90) return false
  if (longitude < -180 || longitude > 180) return false
  return true
}

const persistLocation = async (latitude, longitude) => {
  if (positionSaving.value) return

  if (!validateCoords(latitude, longitude)) {
    positionError.value = 'Unesi validne koordinate.'
    return
  }

  positionSaving.value = true
  positionError.value = ''

  try {
    const currentId = ensurePositionId()
    const endpoint = currentId
      ? `${baseUrl}/tour-service/api/positions/${currentId}/update-position`
      : `${baseUrl}/tour-service/api/positions`

    const payload = currentId
      ? { longitude, latitude }
      : { currentLongitude: longitude, currentLatitude: latitude }

    const response = await fetch(endpoint, {
      method: currentId ? 'PUT' : 'POST',
      headers: {
        'Content-Type': 'application/json',
        ...getAuthHeader(),
      },
      body: JSON.stringify(payload),
    })

    if (!response.ok) {
      const data = await response.json().catch(() => ({}))
      positionError.value = data.message || `Greska pri cuvanju (${response.status}).`
      return
    }

    const data = await response.json().catch(() => ({}))
    if (data?.id != null) {
      storePositionId(data.id)
    }

    const nextLatitude = Number(data.currentLatitude ?? data.latitude ?? latitude)
    const nextLongitude = Number(data.currentLongitude ?? data.longitude ?? longitude)
    applyCurrentPosition(nextLatitude, nextLongitude)
  } catch (error) {
    positionError.value = 'Mrezna greska - server nije dostupan.'
  } finally {
    positionSaving.value = false
  }
}

const handleMapClick = async (event) => {
  if (positionSaving.value) return
  const latitude = Number(event.latlng.lat.toFixed(6))
  const longitude = Number(event.latlng.lng.toFixed(6))
  await persistLocation(latitude, longitude)
}

const buildTooltipContent = (point, completed) => {
  const container = document.createElement('div')
  container.className = 'keypoint-tooltip'

  const title = document.createElement('div')
  title.className = 'keypoint-title'
  title.textContent = getKeypointTitle(point)
  container.appendChild(title)

  if (completed) {
    const badge = document.createElement('div')
    badge.className = 'keypoint-status'
    badge.textContent = 'Kompletirano'
    container.appendChild(badge)
  }

  return container
}

const renderKeypoints = () => {
  if (!mapInstance || !keypointsLayer) return

  keypointsLayer.clearLayers()
  if (routeLine) {
    routeLine.remove()
    routeLine = null
  }

  const points = []

  sortedKeypoints.value.forEach((point) => {
    const coords = getKeypointCoords(point)
    if (!coords) return

    const latlng = [coords.latitude, coords.longitude]
    points.push(latlng)

    const completed = isKeypointCompleted(point)
    const icon = completed ? keypointCompletedIcon : keypointIcon
    const marker = L.marker(latlng, { icon }).addTo(keypointsLayer)
    marker.bindTooltip(buildTooltipContent(point, completed), {
      direction: 'top',
      className: 'keypoint-tooltip-wrapper',
      offset: [0, -12],
      opacity: 1,
      sticky: true,
    })
  })

  if (points.length > 1) {
    routeLine = L.polyline(points, {
      color: '#ff5a1e',
      weight: 3,
      opacity: 0.8,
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

const fetchPurchasedTours = async () => {
  toursLoading.value = true
  toursError.value = ''

  try {
    const response = await fetch(`${baseUrl}/tour-service/api/tours/purchasedTours`, {
      headers: {
        ...getAuthHeader(),
      },
    })

    if (!response.ok) {
      const data = await response.json().catch(() => ({}))
      toursError.value = data.message || `Greska pri ucitavanju (${response.status}).`
      tours.value = []
      return
    }

    tours.value = await response.json()
  } catch (error) {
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
      headers: {
        ...getAuthHeader(),
      },
    })

    if (!response.ok) {
      const data = await response.json().catch(() => ({}))
      keypointsError.value = data.message || `Greska pri ucitavanju (${response.status}).`
      keypoints.value = []
      return
    }

    keypoints.value = await response.json()
  } catch (error) {
    keypointsError.value = 'Mrezna greska - server nije dostupan.'
  } finally {
    keypointsLoading.value = false
  }
}

const selectTour = (tour) => {
  if (!tour) {
    selectedTour.value = null
    return
  }

  if (!canChangeSelection.value && !isSelectedTour(tour)) return

  if (isSelectedTour(tour)) {
    selectedTour.value = null
    return
  }

  selectedTour.value = tour
}

const isSelectedTour = (tour) =>
  selectedTour.value && getTourId(selectedTour.value) === getTourId(tour)

const isActiveTour = (tour) =>
  activeTour.value && getTourId(activeTour.value) === getTourId(tour) && isActive.value

const fetchCurrentPosition = async ({ silent = false } = {}) => {
  const storedId = ensurePositionId()
  if (!storedId) {
    if (!silent) positionError.value = 'Klikni na mapu da postavis lokaciju pre starta.'
    return null
  }

  positionLoading.value = true
  if (!silent) positionError.value = ''

  try {
    const response = await fetch(`${baseUrl}/tour-service/api/positions/${storedId}`, {
      headers: {
        ...getAuthHeader(),
      },
    })

    if (!response.ok) {
      if (response.status === 404) {
        clearStoredPositionId()
      }

      if (!silent) {
        const data = await response.json().catch(() => ({}))
        positionError.value = data.message || `Greska pri ucitavanju lokacije (${response.status}).`
      }
      return null
    }

    const data = await response.json()
    const latitude = Number(data.currentLatitude ?? data.latitude)
    const longitude = Number(data.currentLongitude ?? data.longitude)

    if (!Number.isFinite(latitude) || !Number.isFinite(longitude)) {
      if (!silent) positionError.value = 'Lokacija nije validna.'
      return null
    }

    applyCurrentPosition(latitude, longitude)
    return { latitude, longitude }
  } catch (error) {
    if (!silent) positionError.value = 'Mrezna greska - server nije dostupan.'
    return null
  } finally {
    positionLoading.value = false
  }
}

const resolveStartPosition = async () => {
  if (hasPosition.value) {
    return {
      latitude: currentPosition.value.latitude,
      longitude: currentPosition.value.longitude,
    }
  }

  const fromStorage = await fetchCurrentPosition({ silent: true })
  if (fromStorage) return fromStorage

  return null
}

const applyExecution = (execution) => {
  activeExecution.value = execution
  completedKeypointIds.value = extractCompletedKeypointIds(execution)
  const nextState = normalizeExecutionStatus(execution)
  if (nextState) {
    executionState.value = nextState
  }
}

const startPolling = () => {
  stopPolling()
  pollTimer = window.setInterval(checkNearby, pollInterval)
}

const stopPolling = () => {
  if (pollTimer) {
    window.clearInterval(pollTimer)
    pollTimer = null
  }
}

let pollTimer = null

const startTour = async () => {
  if (!selectedTour.value || isActive.value || isStarting.value) return

  actionError.value = ''
  actionMessage.value = ''
  executionState.value = 'starting'
  completedKeypointIds.value = []

  if (!keypoints.value.length) {
    await fetchKeypoints(selectedTour.value)
  }

  try {
    const tourId = getTourId(selectedTour.value)
    if (!tourId) {
      actionError.value = 'Tura nema validan ID. Pokusaj ponovo.'
      executionState.value = 'idle'
      return
    }

    const startPosition = await resolveStartPosition()
    if (!startPosition) {
      actionError.value = 'Nema pocetne lokacije. Klikni na mapu da je postavis.'
      executionState.value = 'idle'
      return
    }

    const response = await fetch(`${baseUrl}/tour-service/api/tour-executions/start/${tourId}`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        ...getAuthHeader(),
      },
      body: JSON.stringify({
        longitude: startPosition.longitude,
        latitude: startPosition.latitude,
      }),
    })

    if (!response.ok) {
      const data = await response.json().catch(() => ({}))
      actionError.value = data.message || `Greska pri kreiranju sesije (${response.status}).`
      executionState.value = 'idle'
      return
    }

    const execution = await response.json()
    applyExecution(execution)
    activeTour.value = selectedTour.value
    if (!normalizeExecutionStatus(execution)) {
      executionState.value = 'active'
    }
    actionMessage.value = 'Tura je pokrenuta.'

    startPolling()
    await checkNearby()
  } catch (error) {
    actionError.value = 'Mrezna greska - server nije dostupan.'
    activeExecution.value = null
    activeTour.value = null
    completedKeypointIds.value = []
    executionState.value = 'idle'
  }
}

const checkNearby = async () => {
  if (!isActive.value || checkingNearby.value) return

  const executionId = getExecutionId(activeExecution.value)
  if (!executionId) return

  checkingNearby.value = true
  actionError.value = ''

  try {
    const position = await fetchCurrentPosition({ silent: true })
    if (!position) return

    const response = await fetch(
      `${baseUrl}/tour-service/api/tour-executions/nearKeyPoint/${executionId}`,
      {
        method: 'PATCH',
        headers: {
          'Content-Type': 'application/json',
          ...getAuthHeader(),
        },
        body: JSON.stringify({
          longitude: position.longitude,
          latitude: position.latitude,
        }),
      }
    )

    if (!response.ok) {
      const data = await response.json().catch(() => ({}))
      actionError.value = data.message || `Greska pri proveri (${response.status}).`
      return
    }

    const execution = await response.json()
    applyExecution(execution)

    const status = normalizeExecutionStatus(execution)
    if (status === 'completed') {
      actionMessage.value = 'Tura je uspesno zavrsena.'
      stopPolling()
      return
    }

    if (status === 'abandoned') {
      actionMessage.value = 'Tura je napustena.'
      stopPolling()
      return
    }

    if (isTourCompleteNow(completedKeypointIds.value)) {
      await completeTour()
    }
  } catch (error) {
    actionError.value = 'Mrezna greska - server nije dostupan.'
  } finally {
    checkingNearby.value = false
  }
}

const completeTour = async () => {
  if (!activeExecution.value || !isActive.value) return

  const executionId = getExecutionId(activeExecution.value)
  if (!executionId) return

  try {
    const response = await fetch(
      `${baseUrl}/tour-service/api/tour-executions/complete/${executionId}`,
      {
        method: 'PATCH',
        headers: {
          ...getAuthHeader(),
        },
      }
    )

    if (!response.ok) {
      const data = await response.json().catch(() => ({}))
      actionError.value = data.message || `Greska pri kompletiranju (${response.status}).`
      return
    }

    const data = await response.json().catch(() => ({}))
    executionState.value = 'completed'
    actionMessage.value = 'Tura je uspesno zavrsena.'
    activeExecution.value = { ...activeExecution.value, ...data }
    stopPolling()
  } catch (error) {
    actionError.value = 'Mrezna greska - server nije dostupan.'
  }
}

const abandonTour = async (silent = false) => {
  if (!activeExecution.value || (!isActive.value && !isStarting.value)) return

  const executionId = getExecutionId(activeExecution.value)
  if (!executionId) return

  try {
    const response = await fetch(
      `${baseUrl}/tour-service/api/tour-executions/abandon/${executionId}`,
      {
        method: 'PATCH',
        headers: {
          ...getAuthHeader(),
        },
      }
    )

    if (!response.ok) {
      if (!silent) {
        const data = await response.json().catch(() => ({}))
        actionError.value = data.message || `Greska pri napustanju (${response.status}).`
      }
      return
    }

    const data = await response.json().catch(() => ({}))
    executionState.value = 'abandoned'
    if (!silent) actionMessage.value = 'Tura je napustena.'
    activeExecution.value = { ...activeExecution.value, ...data }
    stopPolling()
  } catch (error) {
    if (!silent) actionError.value = 'Mrezna greska - server nije dostupan.'
  }
}

const resetExecutionState = () => {
  activeExecution.value = null
  activeTour.value = null
  executionState.value = 'idle'
  actionError.value = ''
  actionMessage.value = ''
  completedKeypointIds.value = []
}

watch(selectedTour, async (tour) => {
  if (!tour) {
    keypoints.value = []
    keypointsError.value = ''
    return
  }

  if (isActive.value && activeTour.value && getTourId(activeTour.value) !== getTourId(tour)) return
  await fetchKeypoints(tour)
})

watch([sortedKeypoints, completedKeypointIds], renderKeypoints, { deep: true })

watch(currentPosition, (value) => {
  if (!value) return
  const lat = value.latitude
  const lng = value.longitude
  if (!Number.isFinite(lat) || !Number.isFinite(lng)) return
  setLocationMarker([lat, lng])
})

onMounted(async () => {
  await nextTick()
  initMap()
  positionId.value = loadStoredPositionId()
  await fetchCurrentPosition({ silent: true })
  await fetchPurchasedTours()
})

onBeforeRouteLeave(async () => {
  if (isActive.value || isStarting.value) {
    await abandonTour(true)
  }
})

onBeforeUnmount(() => {
  stopPolling()
  if (mapInstance) {
    mapInstance.off('click', handleMapClick)
    mapInstance.remove()
  }
})
</script>

<template>
  <div class="purchased-page">
    <header class="page-header">
      <div>
        <h1>Kupljene ture</h1>
        <p>Pokreni turu i prati napredak kroz kljucne tacke.</p>
      </div>
      <div class="status-pill" :class="statusClass">{{ statusLabel }}</div>
    </header>

    <div class="layout">
      <aside class="panel">
        <div class="panel-title">Lista tura</div>
        <div v-if="toursLoading" class="state">Ucitavanje tura...</div>
        <p v-if="toursError" class="state error">{{ toursError }}</p>

        <div v-if="!toursLoading && !toursError && tours.length === 0" class="state">
          Trenutno nema kupljenih tura.
        </div>

        <div class="tour-list">
          <button
            v-for="tour in tours"
            :key="getTourId(tour)"
            type="button"
            class="tour-card"
            :class="{ selected: isSelectedTour(tour), active: isActiveTour(tour) }"
            :disabled="!canChangeSelection && !isSelectedTour(tour)"
            @click="selectTour(tour)"
          >
            <div class="tour-title">{{ getTourTitle(tour) }}</div>
            <div class="tour-meta">
              <span class="pill">{{ formatDifficulty(tour.difficulty) }}</span>
              <span v-if="tour.length" class="pill">{{ tour.length }} km</span>
            </div>
            <p class="tour-desc">{{ getTourDescription(tour) }}</p>
            <div v-if="getTourTags(tour).length" class="tour-tags">
              <span v-for="tag in getTourTags(tour)" :key="tag" class="tag">#{{ tag }}</span>
            </div>
          </button>
        </div>

        <div class="panel-actions">
          <button class="btn solid" type="button" :disabled="!canStart" @click="startTour">
            Pokreni turu
          </button>
          <button
            class="btn ghost"
            type="button"
            :disabled="!selectedTour || keypointsLoading"
            @click="fetchKeypoints(selectedTour)"
          >
            Osvezi kljucne tacke
          </button>
        </div>
        <p v-if="!selectedTour" class="state">
          Izaberi turu da bi video detalje i kljucne tacke.
        </p>
        <p v-else-if="!canChangeSelection" class="state warning">
          Aktivna tura je zakljucana dok se ne zavrsi ili napusti.
        </p>
      </aside>

      <section class="map-panel">
        <div ref="mapRef" class="map"></div>
        <div class="map-hint" :class="{ warning: isActive }">{{ mapHint }}</div>
      </section>

      <aside class="drawer-column">
        <div class="drawer">
          <div class="drawer-title">Aktivna tura</div>
          <div v-if="actionError" class="state error">{{ actionError }}</div>
          <div v-if="actionMessage" class="state success">{{ actionMessage }}</div>

          <div v-if="executionState === 'idle'" class="state">
            Nema aktivne ture.
          </div>

          <div v-else class="execution-info">
            <div class="info-row">
              <span>Izabrana tura</span>
              <strong>{{ activeTourTitle }}</strong>
            </div>
            <div class="info-row">
              <span>Stanje</span>
              <strong>{{ statusLabel }}</strong>
            </div>
            <div class="info-row">
              <span>Poslednja aktivnost</span>
              <strong>{{ lastActivityLabel }}</strong>
            </div>
          </div>

          <div class="drawer-actions" v-if="isActive">
            <button class="btn ghost" type="button" :disabled="checkingNearby" @click="checkNearby">
              Proveri blizinu
            </button>
            <button class="btn danger" type="button" @click="abandonTour">
              Napusti turu
            </button>
          </div>

          <div class="drawer-actions" v-else-if="hasEnded">
            <button class="btn ghost" type="button" @click="resetExecutionState">
              Zatvori izvestaj
            </button>
          </div>
        </div>

        <div class="drawer">
          <div class="drawer-title">Trenutna lokacija</div>
          <div class="info-row">
            <span>Koordinate</span>
            <strong>{{ currentPositionLabel }}</strong>
          </div>
          <div v-if="!hasPosition" class="state">Klikni na mapu da postavis lokaciju.</div>
          <div v-else-if="positionSaving" class="state">Azuriranje lokacije...</div>
          <div v-if="positionError" class="state warning">{{ positionError }}</div>
          <div class="drawer-actions">
            <button
              class="btn ghost"
              type="button"
              :disabled="positionLoading || positionSaving"
              @click="fetchCurrentPosition()"
            >
              Osvezi lokaciju
            </button>
          </div>
        </div>

        <div class="drawer">
          <div class="drawer-title">Kljucne tacke</div>
          <div v-if="keypointsLoading" class="state">Ucitavanje kljucnih tacaka...</div>
          <div v-else-if="keypointsError" class="state error">{{ keypointsError }}</div>
          <div v-else-if="sortedKeypoints.length === 0" class="state">
            Kljucne tacke nisu dostupne.
          </div>
                    <div v-else>
            <div class="progress">{{ completedCount }} / {{ totalKeypoints }} kompletirano</div>
            <ul class="keypoint-list">
              <li
                v-for="point in sortedKeypoints"
                :key="getKeypointId(point)"
                :class="{ completed: isKeypointCompleted(point) }"
              >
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

.status-pill.warning {
  color: #fff;
  background: rgba(245, 158, 11, 0.2);
  border-color: rgba(245, 158, 11, 0.5);
}

.status-pill.ended {
  color: #fff;
  background: rgba(34, 197, 94, 0.2);
  border-color: rgba(34, 197, 94, 0.5);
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

.kp-content {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.kp-title-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}

.kp-title {
  font-weight: 600;
  color: var(--text);
  font-size: 14px;
}

.kp-status {
  font-size: 10px;
  letter-spacing: 0.12em;
  text-transform: uppercase;
  padding: 4px 8px;
  border-radius: 999px;
  border: 1px solid rgba(255, 255, 255, 0.12);
  color: rgba(255, 255, 255, 0.6);
}

.kp-status.completed {
  color: #86efac;
  border-color: rgba(34, 197, 94, 0.5);
  background: rgba(34, 197, 94, 0.15);
}

.kp-desc {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.6);
  line-height: 1.4;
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

.tour-card.active {
  border-color: rgba(34, 197, 94, 0.8);
}

.tour-card:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  transform: none;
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

.tour-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.tag {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.45);
}

.panel-actions,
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

.btn.danger {
  border-color: rgba(248, 113, 113, 0.6);
  color: #f87171;
}

.btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  transform: none;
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

.map-hint.warning {
  color: #fff;
  border-color: rgba(255, 90, 30, 0.5);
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

.state.warning {
  color: #facc15;
}

.state.success {
  color: #86efac;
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

.keypoint-list li.completed {
  color: #86efac;
}

.keypoint-list .dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.2);
}

.keypoint-list li.completed .dot {
  background: #22c55e;
}

.kp-title {
  font-weight: 600;
  color: var(--text);
}

.kp-coords {
  font-size: 12px;
  color: var(--muted);
}

.keypoint-marker span,
.location-marker span {
  display: block;
  width: 14px;
  height: 14px;
  border-radius: 50%;
  border: 2px solid #ff5a1e;
  background: rgba(255, 90, 30, 0.2);
  box-shadow: 0 0 10px rgba(255, 90, 30, 0.3);
}

.keypoint-marker.completed span {
  border-color: #22c55e;
  background: rgba(34, 197, 94, 0.3);
  box-shadow: 0 0 10px rgba(34, 197, 94, 0.4);
}

.location-marker span {
  border-color: #38bdf8;
  background: rgba(56, 189, 248, 0.3);
  box-shadow: 0 0 12px rgba(56, 189, 248, 0.5);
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

.keypoint-status {
  font-size: 11px;
  color: #86efac;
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
