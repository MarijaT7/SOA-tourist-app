<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { clearToken, getAuthState } from './utils/auth'

const router = useRouter()
const route = useRoute()

const authState = ref(getAuthState())
const cartCount = ref(0)
const isAuthRoute = computed(() => ['/login', '/register'].includes(route.path))

const refreshAuth = () => {
  authState.value = getAuthState()
}

const fetchCartCount = async () => {
  if (!authState.value.isTourist) return
  try {
    const response = await fetch('http://localhost:8078/tour-service/api/shopping-cart/my-cart', {
      headers: {
        'Authorization': `Bearer ${localStorage.getItem('authToken')}`
      }
    })
    if (response.ok) {
      const data = await response.json()
      cartCount.value = data.items?.length || 0
    }
  } catch (err) {
    console.error('Greška pri učitavanju korpe:', err)
  }
}

watch(() => route.fullPath, refreshAuth, fetchCartCount() , { immediate: true })

const logout = () => {
  clearToken()
  refreshAuth()
  router.push('/login')
}
</script>

<template>
  <div class="app">
    <header class="top-nav">
      <div class="nav-left">
        <RouterLink class="brand" to="/">TourApp</RouterLink>

        <nav class="nav-links">
          <RouterLink class="nav-link" to="/">Početna</RouterLink>
          <RouterLink v-if="authState.isLoggedIn" class="nav-link" to="/users">Preporučeni</RouterLink>
          <RouterLink v-if="authState.isGuide" class="nav-link" to="/tours">Ture</RouterLink>
          <RouterLink v-if="authState.isTourist" class="nav-link" to="/browse-tours">Pregled tura</RouterLink>
          <RouterLink v-if="authState.isTourist" class="nav-link" to="/purchased-tours">Kupljene ture</RouterLink>
          <RouterLink v-if="authState.isAdmin" class="nav-link" to="/admin/users">Administracija</RouterLink>
          <RouterLink v-if="authState.isTourist" class="nav-link cart-link" to="/shopping-cart">
            🛒 Korpa <span v-if="cartCount > 0" class="cart-badge">{{ cartCount }}</span>
          </RouterLink>
        </nav>
      </div>

      <div class="nav-actions">
        <RouterLink v-if="!authState.isLoggedIn" class="nav-button ghost" to="/login">Prijava</RouterLink>
        <RouterLink v-if="!authState.isLoggedIn" class="nav-button solid" to="/register">Registracija</RouterLink>
        <RouterLink v-if="authState.isLoggedIn" class="nav-button ghost" to="/profile">Profil</RouterLink>
        <button v-if="authState.isLoggedIn" class="nav-button solid" type="button" @click="logout">Odjava</button>
      </div>
    </header>

    <main :class="['content', { 'content-auth': isAuthRoute }]">
      <router-view />
    </main>
  </div>
</template>

<style>
@import url('https://fonts.googleapis.com/css2?family=Syne:wght@400;600;700&family=DM+Sans:wght@300;400;500&display=swap');

:root {
  --bg: #0d0d0d;
  --panel: #141414;
  --panel-soft: rgba(255, 255, 255, 0.04);
  --text: #f5f5f5;
  --muted: rgba(255, 255, 255, 0.55);
  --border: rgba(255, 255, 255, 0.08);
  --accent: #ff5a1e;
  --accent-soft: rgba(255, 90, 30, 0.12);
}

*,
*::before,
*::after {
  box-sizing: border-box;
  margin: 0;
  padding: 0;
}

html,
body {
  width: 100%;
  min-height: 100%;
}

body {
  font-family: 'DM Sans', sans-serif;
  background: var(--bg);
  color: var(--text);
}

a {
  color: inherit;
}

.app {
  min-height: 100vh;
  background-image:
    radial-gradient(ellipse 60% 50% at 70% 10%, rgba(255, 90, 30, 0.16) 0%, transparent 65%),
    radial-gradient(ellipse 40% 55% at 20% 80%, rgba(255, 200, 50, 0.08) 0%, transparent 70%);
  display: flex;
  flex-direction: column;
}

.top-nav {
  position: sticky;
  top: 0;
  z-index: 20;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  padding: 18px 32px;
  background: rgba(13, 13, 13, 0.85);
  border-bottom: 1px solid var(--border);
  backdrop-filter: blur(12px);
}

.nav-left {
  display: flex;
  align-items: center;
  gap: 28px;
}

.brand {
  font-family: 'Syne', sans-serif;
  font-size: 20px;
  font-weight: 700;
  letter-spacing: 0.3px;
  text-decoration: none;
}

.nav-links {
  display: flex;
  gap: 12px;
}

.nav-link {
  text-decoration: none;
  color: var(--muted);
  padding: 8px 14px;
  border-radius: 999px;
  transition: color 0.2s, background 0.2s;
}

.nav-link:hover,
.nav-link.router-link-active {
  color: var(--text);
  background: var(--panel-soft);
}

.nav-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.nav-button {
  text-decoration: none;
  border-radius: 999px;
  padding: 8px 16px;
  font-size: 14px;
  font-weight: 600;
  letter-spacing: 0.02em;
  border: 1px solid transparent;
  cursor: pointer;
  transition: transform 0.15s, box-shadow 0.2s, background 0.2s, color 0.2s;
}

.nav-button.ghost {
  background: transparent;
  border-color: var(--border);
  color: var(--text);
}

.nav-button.solid {
  background: var(--accent);
  color: #fff;
  border-color: transparent;
}

.nav-button:hover {
  transform: translateY(-1px);
  box-shadow: 0 8px 24px rgba(255, 90, 30, 0.2);
}

.content {
  width: min(1200px, 92vw);
  margin: 0 auto;
  padding: 32px 0 64px;
  display: flex;
  flex-direction: column;
  gap: 32px;
  flex: 1;
}

.content-auth {
  width: 100%;
  max-width: none;
  margin: 0;
  padding: 0;
  min-height: 0;
}

.hero {
  display: grid;
  grid-template-columns: minmax(0, 1.4fr) minmax(0, 0.9fr);
  gap: 24px;
  padding: 28px;
  border-radius: 24px;
  background: linear-gradient(135deg, rgba(20, 20, 20, 0.96), rgba(255, 90, 30, 0.08));
  border: 1px solid var(--border);
}

.hero h1 {
  font-family: 'Syne', sans-serif;
  font-size: 34px;
  margin-bottom: 10px;
}

.hero p {
  color: var(--muted);
  line-height: 1.6;
}

.hero-label {
  font-size: 12px;
  text-transform: uppercase;
  letter-spacing: 0.16em;
  color: var(--accent);
}

.cart-link {
  position: relative;
  background: var(--accent-soft);
  color: var(--accent) !important;
}

.cart-link:hover {
  background: rgba(255, 90, 30, 0.2);
}

.cart-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 18px;
  height: 18px;
  margin-left: 6px;
  border-radius: 999px;
  background: var(--accent);
  color: white;
  font-size: 11px;
  font-weight: 700;
}

@media (max-width: 960px) {
  .top-nav {
    flex-direction: column;
    align-items: flex-start;
  }

  .nav-left {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }

  .nav-links {
    flex-wrap: wrap;
  }

  .content {
    width: min(100%, 92vw);
  }

  .hero {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 640px) {
  .top-nav {
    padding: 16px 20px;
  }

  .nav-actions {
    flex-wrap: wrap;
  }
}
</style>