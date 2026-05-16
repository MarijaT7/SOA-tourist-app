<script setup>
import { useRouter, useRoute } from 'vue-router'

const router = useRouter()
const route = useRoute()

const go = (path) => {
  router.push(path)
}
</script>

<template>
  <div class="app">

    <header class="header">
      <div class="logo">
        <h2>TouristApp</h2>
      </div>

      <div class="auth-buttons">
        <button class="btn-ghost" @click="go('/login')">Login</button>
        <button class="btn-solid" @click="go('/register')">Register</button>
      </div>
    </header>

    <main class="content">
      <router-view v-slot="{ Component }">
          <component :is="Component" />
      </router-view>
    </main>

    <footer class="bottom-nav">
      <button
        class="nav-item"
        :class="{ active: route.path === '/' }"
        @click="go('/')"
      >
        <span class="nav-icon">🏠</span>
        <span class="nav-label">Home</span>
      </button>
      <button
        class="nav-item"
        :class="{ active: route.path === '/users' }"
        @click="go('/users')"
      >
        <span class="nav-icon">🧑‍🤝‍🧑</span>
        <span class="nav-label">Users</span>
      </button>
      <button
        class="nav-item"
        :class="{ active: route.path === '/profile' }"
        @click="go('/profile')"
      >
        <span class="nav-icon">👤</span>
        <span class="nav-label">Profile</span>
      </button>
    </footer>

  </div>
</template>

<style>
*, *::before, *::after {
  box-sizing: border-box;
  margin: 0;
  padding: 0;
}

:root {
  --navy:    #2F3A55;
  --slate:   #5C6B8A;
  --muted:   #6E6F73;
  --stone:   #E7E2DE;
  --cream:   #F5F6F3;
  --white:   #ffffff;

  --header-h: 62px;
  --footer-h: 64px;
}

body {
  font-family: Arial, sans-serif;
  background: var(--cream);
  color: var(--navy);
}

.app {
  display: flex;
  flex-direction: column;
  height: 100vh;
  overflow: hidden;
}

.header {
  height: var(--header-h);
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 24px;
  background: var(--navy);
  box-shadow: var(--shadow-md);
  flex-shrink: 0;
}


.logo {
  display: flex;
  align-items: center;
  gap: 8px;
}


.logo h2 {
  font-size: 1.25rem;
  font-weight: 400;
  color: var(--cream);
}

.auth-buttons {
  display: flex;
  gap: 10px;
}

.btn-ghost {
  background: transparent;
  border: 1.5px solid rgba(231,226,222,0.35);
  padding: 7px 18px;
  color: var(--stone);
  font-family: 'DM Sans', sans-serif;
  font-size: 0.85rem;
  font-weight: 500;
  letter-spacing: 0.03em;
  border-radius: var(--radius);
  cursor: pointer;
  transition: background 0.18s, border-color 0.18s;
}


.btn-solid {
  background: var(--slate);
  border: 1.5px solid var(--slate);
  padding: 7px 18px;
  color: var(--white);
  font-family: 'DM Sans', sans-serif;
  font-size: 0.85rem;
  font-weight: 500;
  letter-spacing: 0.03em;
  border-radius: var(--radius);
  cursor: pointer;
  transition: background 0.18s, transform 0.12s;
}


.content {
  flex: 1;
  overflow-y: auto;
  padding: 28px 24px;
  background: var(--cream);
}


.bottom-nav {
  height: var(--footer-h);
  display: flex;
  justify-content: space-around;
  align-items: center;
  background: var(--navy);
  box-shadow: 0 -2px 12px rgba(47,58,85,0.15);
  flex-shrink: 0;
}


.nav-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
  background: transparent;
  border: none;
  cursor: pointer;
  padding: 5px 0;
}

.nav-icon {
  font-size: 1.2rem;
  color: var(--muted);
}

.nav-label {
  font-size: 0.68rem;
  color: var(--muted);
}

.nav-item.active .nav-icon,
.nav-item.active .nav-label {
  color: var(--stone);
  font-weight: bold;
}

</style>