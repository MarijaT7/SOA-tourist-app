<script setup>
import { onMounted, ref, computed } from 'vue'
import { getAuthHeader } from '../utils/auth'

const baseUrl = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8078'

const cartItems = ref([])
const purchasedTokens = ref([])
const loading = ref(false)
const error = ref('')
const activeTab = ref('cart')  // 'cart' ili 'purchases'
const checkingOut = ref(false)
const checkoutMessage = ref('')

// ← Izračunaj ukupnu cenu
const totalPrice = computed(() => {
  return cartItems.value.reduce((sum, item) => sum + (item.price || 0), 0)
})

// ← Preuzmi korpu
const fetchCart = async () => {
  loading.value = true
  error.value = ''
  try {
    const res = await fetch(`${baseUrl}/tour-service/api/shopping-cart/my-cart`, {
      headers: getAuthHeader()
    })
    if (!res.ok) throw new Error('Greška pri učitavanju korpe')
    const data = await res.json()
    cartItems.value = data.items || []
  } catch (err) {
    error.value = err.message
  } finally {
    loading.value = false
  }
}

// ← Preuzmi kupljene ture
const fetchPurchases = async () => {
  loading.value = true
  error.value = ''
  try {
    const res = await fetch(`${baseUrl}/tour-service/api/shopping-cart/my-purchases`, {
      headers: getAuthHeader()
    })
    if (!res.ok) throw new Error('Greška pri učitavanju kupljenih tura')
    purchasedTokens.value = await res.json()
  } catch (err) {
    error.value = err.message
  } finally {
    loading.value = false
  }
}

// ← Ukloni iz korpe
const removeFromCart = async (itemId) => {
  try {
    const res = await fetch(`${baseUrl}/tour-service/api/shopping-cart/item/${itemId}`, {
      method: 'DELETE',
      headers: getAuthHeader()
    })
    if (!res.ok) throw new Error('Greška pri uklanjanju')
    cartItems.value = cartItems.value.filter(item => item.id !== itemId)
  } catch (err) {
    error.value = err.message
  }
}

// ← Checkout
const checkout = async () => {
  if (cartItems.value.length === 0) {
    checkoutMessage.value = 'Korpa je prazna!'
    return
  }

  checkingOut.value = true
  checkoutMessage.value = ''
  try {
    const res = await fetch(`${baseUrl}/tour-service/api/shopping-cart/checkout`, {
      method: 'POST',
      headers: getAuthHeader()
    })
    if (!res.ok) {
      const d = await res.json().catch(() => ({}))
      throw new Error(d.message || 'Greška pri checkoutu')
    }
    
    checkoutMessage.value = 'Checkout uspešan! Skinuli ste tokene za sve ture.'
    cartItems.value = []
    
    // Preuzmi nove kupljene ture
    setTimeout(() => {
      fetchPurchases()
      activeTab.value = 'purchases'
    }, 1500)
  } catch (err) {
    checkoutMessage.value = `${err.message}`
  } finally {
    checkingOut.value = false
  }
}

// ← Obriši sve iz korpe
const clearCart = async () => {
  if (!confirm('Da li si sigurna da želiš da obrisieš celu korpu?')) return
  
  try {
    const res = await fetch(`${baseUrl}/tour-service/api/shopping-cart/clear`, {
      method: 'POST',
      headers: getAuthHeader()
    })
    if (!res.ok) throw new Error('Greška pri brisanju')
    cartItems.value = []
    checkoutMessage.value = 'Korpa je obrisana'
    setTimeout(() => { checkoutMessage.value = '' }, 2000)
  } catch (err) {
    error.value = err.message
  }
}

// ← Kopiraj token
const copyToken = (token) => {
  navigator.clipboard.writeText(token)
  alert('Token je kopiran u clipboard!')
}

onMounted(() => {
  fetchCart()
  fetchPurchases()
})
</script>

<template>
  <div class="shopping-cart-page">
    <header class="page-header">
      <div>
        <h1>🛒 Moja Korpa</h1>
        <p>Pregledaj, dodaj, ili ukloni ture iz korpe i izvrši checkout.</p>
      </div>
    </header>

    <!-- Tabs -->
    <div class="tabs">
      <button 
        class="tab-btn"
        :class="{ active: activeTab === 'cart' }"
        @click="activeTab = 'cart'"
      >
        🛒 Korpa ({{ cartItems.length }})
      </button>
      <button 
        class="tab-btn"
        :class="{ active: activeTab === 'purchases' }"
        @click="activeTab = 'purchases'"
      >
        Tokeni kupljenih tura ({{ purchasedTokens.length }})
      </button>
    </div>

    <!-- Error -->
    <div v-if="error" class="error-box">{{ error }}</div>

    <!-- CART TAB -->
    <div v-if="activeTab === 'cart'" class="tab-content">
      <div v-if="loading" class="state">Učitavanje korpe...</div>
      <div v-else-if="cartItems.length === 0" class="empty-state">
        <div class="empty-icon">🛒</div>
        <h3>Korpa je prazna</h3>
        <p>Pregledaj dostupne ture i dodaj ih u korpu.</p>
      </div>
      
      <div v-else>
        <!-- Items -->
        <div class="cart-items">
          <div v-for="item in cartItems" :key="item.id" class="cart-item">
            <div class="item-info">
              <div class="item-name">{{ item.tourName }}</div>
              <div class="item-price">{{ item.price.toFixed(2) }} RSD</div>
            </div>
            <button 
              class="btn-remove"
              @click="removeFromCart(item.id)"
              title="Ukloni iz korpe"
            >
              ✕
            </button>
          </div>
        </div>

        <!-- Summary -->
        <div class="cart-summary">
          <div class="summary-row">
            <span>Stavki:</span>
            <strong>{{ cartItems.length }}</strong>
          </div>
          <div class="summary-row total">
            <span>Ukupno:</span>
            <strong>{{ totalPrice.toFixed(2) }} RSD</strong>
          </div>
        </div>

        <!-- Actions -->
        <div class="cart-actions">
          <button 
            class="btn-checkout"
            @click="checkout"
            :disabled="checkingOut"
          >
            {{ checkingOut ? 'Checkout...' : 'Checkout' }}
          </button>
          <button 
            class="btn-clear"
            @click="clearCart"
          >
            Obriši korpu
          </button>
        </div>

        <!-- Message -->
        <div v-if="checkoutMessage" :class="['checkout-message', { success: checkoutMessage.includes('✅') }]">
          {{ checkoutMessage }}
        </div>
      </div>
    </div>

    <!-- PURCHASES TAB -->
    <div v-if="activeTab === 'purchases'" class="tab-content">
      <div v-if="loading" class="state">Učitavanje kupljenih tura...</div>
      <div v-else-if="purchasedTokens.length === 0" class="empty-state">
        <div class="empty-icon">✅</div>
        <h3>Nemaš kupljenih tura</h3>
        <p>Kada kupite turu kroz checkout, pojavit će se ovde sa tokenima.</p>
      </div>

      <div v-else>
        <div class="purchases-list">
          <div v-for="token in purchasedTokens" :key="token.id" class="purchase-card">
            <div class="purchase-header">
              <div>
                <div class="purchase-title">{{ token.tourName }}</div>
                <div class="purchase-date">{{ new Date(token.purchasedAt).toLocaleDateString('sr-Latn') }}</div>
              </div>
              <div class="purchase-price">{{ token.price.toFixed(2) }} RSD</div>
            </div>

            <!-- Token -->
            <div class="token-section">
              <div class="token-label">🔐 Tvoj Token (prikaži ga pre početka ture):</div>
              <div class="token-display">
                <code class="token-text">{{ token.token }}</code>
                <button 
                  class="btn-copy"
                  @click="copyToken(token.token)"
                  title="Kopiraj token"
                >
                  Kopiraj
                </button>
              </div>
            </div>

            <!-- Status -->
            <div class="token-status">
              <span v-if="!token.used" class="status-active">🟢 Aktivan - Spreman za upotrebu</span>
              <span v-else class="status-used">🔴 Iskorišćen - {{ new Date(token.usedAt).toLocaleDateString('sr-Latn') }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.shopping-cart-page {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.page-header {
  padding: 24px;
  border-radius: 20px;
  background: rgba(20,20,20,.85);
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

/* Tabs */
.tabs {
  display: flex;
  gap: 12px;
  border-bottom: 1px solid var(--border);
}
.tab-btn {
  padding: 12px 20px;
  background: transparent;
  color: var(--muted);
  border: none;
  border-bottom: 2px solid transparent;
  cursor: pointer;
  font-weight: 600;
  font-size: 14px;
  transition: color .2s, border-color .2s;
}
.tab-btn:hover {
  color: var(--text);
}
.tab-btn.active {
  color: var(--accent);
  border-bottom-color: var(--accent);
}

.tab-content {
  min-height: 400px;
}

.state {
  text-align: center;
  padding: 60px 20px;
  color: var(--muted);
  font-size: 14px;
}

.empty-state {
  text-align: center;
  padding: 80px 40px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
}
.empty-icon {
  font-size: 64px;
  opacity: 0.3;
}
.empty-state h3 {
  font-size: 18px;
  margin: 0;
}
.empty-state p {
  color: var(--muted);
  margin: 0;
}

.error-box {
  padding: 14px 18px;
  border-radius: 10px;
  background: rgba(255,100,100,.12);
  border: 1px solid rgba(255,100,100,.3);
  color: #ff8888;
  font-size: 13px;
}

.cart-items {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 24px;
}

.cart-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  border-radius: 12px;
  background: rgba(20,20,20,.85);
  border: 1px solid var(--border);
  gap: 12px;
}

.item-info {
  flex: 1;
}
.item-name {
  font-weight: 600;
  font-size: 14px;
  margin-bottom: 4px;
}
.item-price {
  color: var(--accent);
  font-weight: 700;
  font-size: 13px;
}

.btn-remove {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  background: rgba(255,100,100,.15);
  border: 1px solid rgba(255,100,100,.3);
  color: #ff8888;
  cursor: pointer;
  font-size: 16px;
  transition: background .2s;
}
.btn-remove:hover {
  background: rgba(255,100,100,.25);
}

.cart-summary {
  padding: 16px;
  border-radius: 12px;
  background: rgba(255,90,30,.08);
  border: 1px solid rgba(255,90,30,.2);
  margin-bottom: 20px;
}
.summary-row {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  margin-bottom: 8px;
}
.summary-row.total {
  border-top: 1px solid rgba(255,255,255,.1);
  padding-top: 8px;
  margin: 0;
  font-size: 14px;
  font-weight: 700;
}

.cart-actions {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}
.btn-checkout {
  flex: 1;
  padding: 14px 20px;
  border-radius: 12px;
  background: linear-gradient(135deg, #ff5a1e, #ff7a3f);
  color: white;
  font-weight: 700;
  border: none;
  cursor: pointer;
  font-size: 14px;
  transition: transform .15s, box-shadow .2s;
}
.btn-checkout:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 10px 30px rgba(255,90,30,.3);
}
.btn-checkout:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn-clear {
  padding: 14px 20px;
  border-radius: 12px;
  background: rgba(255,100,100,.1);
  color: #ff8888;
  border: 1px solid rgba(255,100,100,.3);
  font-weight: 600;
  cursor: pointer;
  font-size: 14px;
  transition: background .2s;
}
.btn-clear:hover {
  background: rgba(255,100,100,.2);
}

.checkout-message {
  padding: 12px 16px;
  border-radius: 10px;
  background: rgba(255,100,100,.12);
  border: 1px solid rgba(255,100,100,.3);
  color: #ff8888;
  font-size: 13px;
}
.checkout-message.success {
  background: rgba(100,200,100,.12);
  border-color: rgba(100,200,100,.3);
  color: #90ee90;
}

.purchases-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.purchase-card {
  padding: 20px;
  border-radius: 14px;
  background: rgba(20,20,20,.85);
  border: 1px solid var(--border);
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.purchase-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}
.purchase-title {
  font-weight: 700;
  font-size: 15px;
}
.purchase-date {
  font-size: 12px;
  color: var(--muted);
  margin-top: 4px;
}
.purchase-price {
  font-weight: 700;
  color: var(--accent);
  font-size: 14px;
}

.token-section {
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.token-label {
  font-size: 12px;
  font-weight: 600;
  color: var(--muted);
  text-transform: uppercase;
  letter-spacing: .05em;
}
.token-display {
  display: flex;
  gap: 10px;
  align-items: center;
  padding: 12px;
  border-radius: 10px;
  background: rgba(255,255,255,.03);
  border: 1px solid var(--border);
}
.token-text {
  flex: 1;
  font-family: monospace;
  font-size: 11px;
  word-break: break-all;
  color: rgba(255,255,255,.7);
}
.btn-copy {
  padding: 6px 12px;
  border-radius: 8px;
  background: rgba(255,90,30,.15);
  border: 1px solid rgba(255,90,30,.3);
  color: #ffb3a3;
  cursor: pointer;
  font-size: 12px;
  white-space: nowrap;
  transition: background .2s;
}
.btn-copy:hover {
  background: rgba(255,90,30,.25);
}

.token-status {
  padding: 8px 12px;
  border-radius: 8px;
  font-size: 12px;
  font-weight: 600;
  background: rgba(255,255,255,.03);
  border: 1px solid var(--border);
}
.status-active {
  color: #90ee90;
}
.status-used {
  color: #ff8888;
}

@media (max-width: 600px) {
  .cart-actions {
    flex-direction: column;
  }
  .token-display {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>