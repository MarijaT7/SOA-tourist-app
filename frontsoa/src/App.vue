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

    <!-- HEADER -->
    <header class="header">
      <div class="logo">TourApp</div>
      <div class="auth-buttons">
        <button class="outline" @click="go('/login')">Login</button>
        <button class="filled" @click="go('/register')">Registracija</button>
      </div>
    </header>


    <template v-if="route.path === '/'">

      <section class="info">
        <h2>Dobrodošli!</h2>
        <p>
          Ovde ćete pronaći inspiraciju za putovanja, upoznati nove ljude
          i deliti svoja iskustva.
        </p>
      </section>

    </template>

    <router-view />

    <!-- BOTTOM NAV -->
    <footer class="bottom-nav">
      <button @click="go('/')">Početna</button>
      <button @click="go('/users')">Preporučeni</button>
      <button @click="go('/profile')">Profil</button>
    </footer>

  </div>
</template>

<style>

*, *::before, *::after {
  box-sizing: border-box;
  margin: 0;
  padding: 0;
}

html, body {
  width: 100%;
  height: 100%;
  overflow-x: hidden;
}

.app {
  font-family: Arial, sans-serif;
  background-color: #F5F6F3;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

/* HEADER */
.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 30px;
  background-color: #2F3A55;
  color: #F5F6F3;
}

.logo {
  font-size: 20px;
  font-weight: bold;
}

.auth-buttons button {
  margin-left: 10px;
  padding: 8px 14px;
  border-radius: 6px;
  cursor: pointer;
}

.outline {
  background: transparent;
  border: 1px solid #E7E2DE;
  color: #E7E2DE;
}

.filled {
  background-color: #5C6B8A;
  border: none;
  color: white;
}

/* NASLOV IZNAD SLIKE */
.hero-text {
  background-color: #2F3A55;
  color: white;
  padding: 40px 80px;
}

.hero-text h1 {
  font-size: 48px;
  margin-bottom: 10px;
}

.hero-text p {
  font-size: 18px;
  margin-bottom: 20px;
}

.cta {
  width: 220px;
  padding: 12px;
  background-color: #5C6B8A;
  border: none;
  color: white;
  font-size: 16px;
  border-radius: 8px;
  cursor: pointer;
}


.info {
  text-align: center;
  padding: 40px;
  background-color: #E7E2DE;
  color: #2F3A55;
}

.info h2 {
  margin-bottom: 10px;
}

/* BOTTOM NAV */
.bottom-nav {
  margin-top: auto;
  display: flex;
  justify-content: space-around;
  padding: 10px 0;
  background-color: #2F3A55;
}

.bottom-nav button {
  background: none;
  border: none;
  color: #F5F6F3;
  font-size: 16px;
  cursor: pointer;
  padding: 10px 40px;       
  border-radius: 8px;
  width: 100%;              
  transition: background-color 0.2s ease, color 0.2s ease;
}

.bottom-nav button:hover {
  background-color: #5C6B8A;
  color: #ffffff;
}

.bottom-nav button:active {
  background-color: #3e4f6e;
}
</style>