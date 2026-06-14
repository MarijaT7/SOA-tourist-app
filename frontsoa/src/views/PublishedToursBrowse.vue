<script setup>
import { onMounted, ref, computed } from 'vue'
import { getAuthHeader } from '../utils/auth'

const baseUrl = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8078'

const tours         = ref([])
const loading       = ref(false)
const error         = ref('')
const selectedTour  = ref(null)
const addingToCart  = ref(false)
const cartMessage   = ref('')
const purchasedTourIds = ref(new Set())

const TRANSPORT_LABELS = { WALKING: '🚶 Peške', BICYCLE: '🚲 Bicikl', CAR: '🚗 Auto' }

const isAlreadyPurchased = computed(() => {
  if (!selectedTour.value) return false
  return purchasedTourIds.value.has(selectedTour.value.id)
})

const difficultyLabel = (v) => ({ EASY: 'Lako', MEDIUM: 'Srednje', HARD: 'Teško' }[v] ?? (v || '—'))
const formatKm = (v) => (v != null ? `${Number(v).toFixed(1)} km` : null)
const formatDate = (s) =>
  s ? new Date(s).toLocaleDateString('sr-Latn', { day: '2-digit', month: 'short', year: 'numeric' }) : null

const fetchPurchasedTours = async () => {
  try {
    const res = await fetch(`${baseUrl}/tour-service/api/shopping-cart/my-purchases`, {
      headers: getAuthHeader()
    })
    if (res.ok) {
      const purchases = await res.json()
      purchasedTourIds.value = new Set(purchases.map(p => p.tourId))
      console.log('Kupljene ture:', Array.from(purchasedTourIds.value))
    }
  } catch (err) {
    console.error('Greška pri preuzimanju kupljenih tura:', err)
  }
}

const fetchTours = async () => {
  loading.value = true
  error.value = ''
  try {
    const res = await fetch(`${baseUrl}/tour-service/api/tours/published`, { headers: getAuthHeader() })
    if (!res.ok) {
      const d = await res.json().catch(() => ({}))
      error.value = d.message || `Greška (${res.status})`
      return
    }
    tours.value = await res.json()
    if (tours.value.length) selectedTour.value = tours.value[0]
  } catch {
    error.value = 'Server nije dostupan.'
  } finally {
    loading.value = false
  }
}

const addToCart = async () => {
  if (!selectedTour.value || isAlreadyPurchased.value) return

  addingToCart.value = true
  cartMessage.value = ''

  try {
    const res = await fetch(`${baseUrl}/tour-service/api/shopping-cart/add`, {
      method: 'POST',
      headers: {
        ...getAuthHeader(),
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({
        tourId: selectedTour.value.id,
        tourName: selectedTour.value.title,
        price: selectedTour.value.price || 0
      })
    })

    if (!res.ok) {
      const d = await res.json().catch(() => ({}))
      cartMessage.value = `  ${d.message || 'Greška pri dodavanju u korpu'}`
      return
    }

    cartMessage.value = '  Tura je dodana u korpu!'
    setTimeout(() => { cartMessage.value = '' }, 3000)
  } catch (err) {
    cartMessage.value = `  ${err.message}`
  } finally {
    addingToCart.value = false
  }
}

onMounted(() => {
  fetchTours()
  fetchPurchasedTours()
})
</script>

<template>
  <div class="browse-page">
    <header class="page-header">
      <div>
        <h1>Dostupne ture</h1>
        <p>Pregledaj objavljene ture i odaberi onu koja te zanima.</p>
      </div>
    </header>

    <div v-if="loading" class="state">Učitavanje tura...</div>
    <div v-else-if="error" class="state error">{{ error }}</div>
    <div v-else-if="tours.length === 0" class="state">Nema objavljenih tura.</div>

    <div v-else class="layout">
      <!-- Tour list (left) -->
      <aside class="list-panel">
        <div class="panel-label">Ture ({{ tours.length }})</div>
        <button
          v-for="tour in tours"
          :key="tour.id"
          class="list-item"
          :class="{ active: selectedTour?.id === tour.id, purchased: purchasedTourIds.has(tour.id) }"
          type="button"
          @click="selectedTour = tour"
        >
          <div class="item-title">{{ tour.title }}</div>
          <div class="item-sub">{{ difficultyLabel(tour.difficulty) }}<span v-if="formatKm(tour.lengthInKm)"> · {{ formatKm(tour.lengthInKm) }}</span></div>
          <div v-if="tour.tags?.length" class="tag-row">
            <span v-for="tag in tour.tags" :key="tag" class="tag-pill">{{ tag }}</span>
          </div>
          <div v-if="purchasedTourIds.has(tour.id)" class="purchased-badge">  Kupljena</div>
        </button>
      </aside>

      <!-- Detail panel (right) -->
      <section v-if="selectedTour" class="detail-panel">
        <div class="detail-header">
          <h2>{{ selectedTour.title }}</h2>
          <div class="badge-row">
            <span class="badge diff">{{ difficultyLabel(selectedTour.difficulty) }}</span>
            <span v-if="formatKm(selectedTour.lengthInKm)" class="badge">{{ formatKm(selectedTour.lengthInKm) }}</span>
            <span v-if="formatDate(selectedTour.publishedAt)" class="badge muted">{{ formatDate(selectedTour.publishedAt) }}</span>
            <span v-if="isAlreadyPurchased" class="badge purchased">  Već kupiljeno</span>
          </div>
        </div>

        <p v-if="selectedTour.description" class="detail-desc">{{ selectedTour.description }}</p>

        <!-- Tags -->
        <div v-if="selectedTour.tags?.length" class="section">
          <div class="section-label">Tagovi</div>
          <div class="tag-row">
            <span v-for="tag in selectedTour.tags" :key="tag" class="tag-pill">{{ tag }}</span>
          </div>
        </div>

        <!-- Durations -->
        <div v-if="selectedTour.durations?.length" class="section">
          <div class="section-label">Vreme obilaska</div>
          <div class="durations-grid">
            <div v-for="d in selectedTour.durations" :key="d.transportType" class="dur-card">
              <span class="dur-transport">{{ TRANSPORT_LABELS[d.transportType] ?? d.transportType }}</span>
              <span class="dur-val">{{ d.durationMinutes }} min</span>
            </div>
          </div>
        </div>

        <!-- First keypoint -->
        <div v-if="selectedTour.firstKeyPoint" class="section">
          <div class="section-label">Prva ključna tačka</div>
          <div class="keypoint-card">
            <img
              v-if="selectedTour.firstKeyPoint.imageUrl"
              :src="selectedTour.firstKeyPoint.imageUrl"
              :alt="selectedTour.firstKeyPoint.name"
              class="kp-img"
              @error="e => e.target.style.display='none'"
            />
            <div class="kp-body">
              <div class="kp-name">{{ selectedTour.firstKeyPoint.name }}</div>
              <div v-if="selectedTour.firstKeyPoint.description" class="kp-desc">{{ selectedTour.firstKeyPoint.description }}</div>
              <div v-if="selectedTour.firstKeyPoint.latitude != null" class="kp-coords">
                📍 {{ Number(selectedTour.firstKeyPoint.latitude).toFixed(4) }}, {{ Number(selectedTour.firstKeyPoint.longitude).toFixed(4) }}
              </div>
            </div>
          </div>
        </div>

        <!-- Action section -->
        <div class="action-section">
          <div v-if="isAlreadyPurchased" class="already-purchased-msg">
            <div class="msg-icon"> </div>
            <div class="msg-text">
              <strong>Već si kupila/o ovu turu!</strong>
              <p>Proverite "Tokeni kupljenih tura" unutar Vaše korpe da vidite token za pristup.</p>
            </div>
          </div>

          <button
            v-else
            class="btn-add-cart"
            @click="addToCart"
            :disabled="addingToCart"
          >
            {{ addingToCart ? '  Dodavanje...' : '🛒 Dodaj u korpu' }}
          </button>

          <div v-if="cartMessage" :class="['cart-message', { success: cartMessage.includes(' ') }]">
            {{ cartMessage }}
          </div>
        </div>
      </section>

      <section v-else class="detail-panel empty">
        <div class="state">Izaberi turu s liste.</div>
      </section>
    </div>
  </div>
</template>

<style scoped>
.browse-page { display: flex; flex-direction: column; gap: 24px; }

.page-header {
  display: flex; align-items: center; justify-content: space-between;
  gap: 20px; padding: 24px; border-radius: 20px;
  background: rgba(20,20,20,.85); border: 1px solid var(--border);
}
.page-header h1 { font-family: 'Syne', sans-serif; font-size: 28px; margin-bottom: 6px; }
.page-header p { color: var(--muted); }

.state { font-size: 14px; color: var(--muted); padding: 40px 0; text-align: center; }
.state.error { color: #ff4d4d; }

.layout {
  display: grid;
  grid-template-columns: minmax(220px, 280px) 1fr;
  gap: 20px; align-items: start;
}

.list-panel {
  background: rgba(20,20,20,.85); border: 1px solid var(--border);
  border-radius: 18px; padding: 16px;
  display: flex; flex-direction: column; gap: 10px;
  max-height: 76vh; overflow-y: auto;
}
.panel-label { font-size: 11px; text-transform: uppercase; letter-spacing: .14em; color: var(--muted); }

.list-item {
  display: flex; flex-direction: column; gap: 5px;
  text-align: left; padding: 12px 14px; border-radius: 14px;
  border: 1px solid transparent; background: rgba(255,255,255,.04);
  color: var(--text); cursor: pointer;
  transition: border-color .2s, background .2s, transform .15s;
  position: relative;
}
.list-item:hover { background: rgba(255,255,255,.07); transform: translateY(-1px); }
.list-item.active { border-color: var(--accent); box-shadow: 0 6px 20px rgba(255,90,30,.18); }
.list-item.purchased { opacity: 0.75; }

.item-title { font-weight: 600; font-size: 14px; }
.item-sub { font-size: 12px; color: var(--muted); }

.tag-row { display: flex; flex-wrap: wrap; gap: 5px; margin-top: 2px; }
.tag-pill {
  padding: 3px 9px; border-radius: 999px;
  background: rgba(255,255,255,.07); border: 1px solid rgba(255,255,255,.1);
  font-size: 11px; letter-spacing: .03em; text-transform: uppercase;
}

.purchased-badge {
  font-size: 11px; font-weight: 700; color: #90ee90;
  margin-top: 4px; padding-top: 6px; border-top: 1px solid rgba(144,238,144,.2);
}

.detail-panel {
  background: rgba(20,20,20,.85); border: 1px solid var(--border);
  border-radius: 18px; padding: 28px;
  display: flex; flex-direction: column; gap: 24px;
  min-height: 300px;
}
.detail-panel.empty { align-items: center; justify-content: center; }

.detail-header { display: flex; flex-direction: column; gap: 10px; }
.detail-header h2 { font-family: 'Syne', sans-serif; font-size: 24px; margin: 0; }

.badge-row { display: flex; flex-wrap: wrap; gap: 8px; }
.badge {
  padding: 5px 14px; border-radius: 999px; font-size: 12px; font-weight: 600;
  background: rgba(255,255,255,.07); border: 1px solid rgba(255,255,255,.12);
}
.badge.diff { background: rgba(255,90,30,.12); border-color: rgba(255,90,30,.3); color: #ffb3a3; }
.badge.muted { color: var(--muted); }
.badge.purchased { background: rgba(144,238,144,.12); border-color: rgba(144,238,144,.3); color: #90ee90; }

.detail-desc {
  font-size: 14px; line-height: 1.7; color: rgba(245,245,245,.8);
  padding: 16px; border-radius: 14px;
  background: rgba(255,255,255,.04); border: 1px solid var(--border);
}

.section { display: flex; flex-direction: column; gap: 10px; }
.section-label { font-size: 11px; text-transform: uppercase; letter-spacing: .14em; color: var(--muted); }

.durations-grid { display: flex; flex-wrap: wrap; gap: 10px; }
.dur-card {
  display: flex; align-items: center; gap: 10px;
  padding: 10px 16px; border-radius: 12px;
  background: rgba(255,255,255,.04); border: 1px solid var(--border);
}
.dur-transport { font-size: 14px; }
.dur-val { font-weight: 700; color: var(--accent); font-size: 14px; }

.keypoint-card {
  display: flex; gap: 16px; align-items: flex-start;
  padding: 16px; border-radius: 14px;
  background: rgba(255,255,255,.04); border: 1px solid var(--border);
}
.kp-img {
  width: 120px; height: 80px; object-fit: cover;
  border-radius: 10px; flex-shrink: 0;
}
.kp-body { display: flex; flex-direction: column; gap: 5px; }
.kp-name { font-weight: 700; font-size: 15px; }
.kp-desc { font-size: 13px; color: var(--muted); line-height: 1.55; }
.kp-coords { font-size: 12px; color: var(--muted); margin-top: 4px; font-family: monospace; }

.action-section {
  display: flex; flex-direction: column; gap: 12px;
  padding-top: 12px; border-top: 1px solid var(--border);
}

.already-purchased-msg {
  display: flex; gap: 12px; align-items: flex-start;
  padding: 14px 16px; border-radius: 12px;
  background: rgba(144,238,144,.08); border: 1px solid rgba(144,238,144,.2);
}
.msg-icon { font-size: 24px; flex-shrink: 0; }
.msg-text { display: flex; flex-direction: column; gap: 4px; }
.msg-text strong { color: #90ee90; font-size: 13px; }
.msg-text p { font-size: 12px; color: var(--muted); margin: 0; }

.btn-add-cart {
  padding: 12px 20px; border-radius: 12px;
  background: linear-gradient(135deg, #ff5a1e, #ff7a3f);
  color: white; font-weight: 700; font-size: 14px;
  border: none; cursor: pointer;
  transition: transform .15s, box-shadow .2s;
}
.btn-add-cart:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 10px 30px rgba(255,90,30,.3);
}
.btn-add-cart:disabled {
  opacity: 0.6; cursor: not-allowed;
}

.cart-message {
  padding: 10px 14px; border-radius: 10px; font-size: 13px;
  background: rgba(255,100,100,.12); border: 1px solid rgba(255,100,100,.3);
  color: #ff8888;
}
.cart-message.success {
  background: rgba(100,200,100,.12); border-color: rgba(100,200,100,.3);
  color: #90ee90;
}

@media (max-width: 760px) {
  .layout { grid-template-columns: 1fr; }
  .list-panel { max-height: none; }
  .keypoint-card { flex-direction: column; }
  .kp-img { width: 100%; height: 160px; }
}
</style>