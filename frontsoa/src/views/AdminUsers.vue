<script setup>
import { computed, onMounted, ref } from 'vue'
import { getAuthHeader } from '../utils/auth'

const baseUrl = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8078'

const users = ref([])
const loading = ref(false)
const error = ref('')
const actionError = ref('')
const actionLoadingId = ref(null)

const search = ref('')
const showBlockedOnly = ref(false)

const getUserId = (user) => user?.userId ?? user?.id ?? user?.Id

const getDisplayName = (user) => {
  const first = user?.firstName?.trim() || ''
  const last = user?.lastName?.trim() || ''
  const full = `${first} ${last}`.trim()
  if (full) return full
  const id = getUserId(user)
  return id ? `Korisnik ${id}` : 'Nepoznat korisnik'
}

const getInitials = (user) => {
  const first = user?.firstName?.trim() || ''
  const last = user?.lastName?.trim() || ''
  const initials = `${first.charAt(0)}${last.charAt(0)}`.trim()
  if (initials) return initials.toUpperCase()
  const id = String(getUserId(user) ?? '')
  return id ? id.slice(-2) : 'NA'
}

const totals = computed(() => {
  const total = users.value.length
  const blocked = users.value.filter((user) => user?.blocked).length
  return {
    total,
    blocked,
    active: total - blocked,
  }
})

const filteredUsers = computed(() => {
  const query = search.value.trim().toLowerCase()
  let list = users.value

  if (showBlockedOnly.value) {
    list = list.filter((user) => user?.blocked)
  }

  if (!query) return list

  return list.filter((user) => {
    const name = getDisplayName(user).toLowerCase()
    const id = String(getUserId(user) ?? '')
    return name.includes(query) || id.includes(query)
  })
})

const fetchUsers = async () => {
  loading.value = true
  error.value = ''
  actionError.value = ''

  try {
    const response = await fetch(`${baseUrl}/stakeholder-service/api/users/all`, {
      headers: {
        ...getAuthHeader(),
      },
    })

    if (!response.ok) {
      const data = await response.json().catch(() => ({}))
      error.value = data.message || `Greška pri učitavanju (${response.status}).`
      users.value = []
      return
    }

    users.value = await response.json()
  } catch (err) {
    error.value = 'Mrežna greška - server nije dostupan.'
  } finally {
    loading.value = false
  }
}

const requestAction = async (userId, action) => {
  const url = `${baseUrl}/stakeholder-service/api/users/${action}/${userId}`
  const headers = {
    ...getAuthHeader(),
  }

  let response = await fetch(url, { method: 'PATCH', headers })

  return response
}

const applyUpdatedUser = (updatedUser) => {
  if (!updatedUser) return
  const updatedId = getUserId(updatedUser)
  if (!updatedId) return

  const index = users.value.findIndex((user) => getUserId(user) === updatedId)
  if (index !== -1) {
    users.value[index] = {
      ...users.value[index],
      ...updatedUser,
    }
  }
}

const toggleBlock = async (user) => {
  const userId = getUserId(user)
  if (!userId) {
    actionError.value = 'Nije moguće pronaći ID korisnika.'
    return
  }

  actionLoadingId.value = userId
  actionError.value = ''

  try {
    const action = user.blocked ? 'unblock' : 'block'
    const response = await requestAction(userId, action)

    if (!response.ok) {
      const data = await response.json().catch(() => ({}))
      actionError.value = data.message || `Greška pri izmeni statusa (${response.status}).`
      return
    }

    const updated = await response.json()
    applyUpdatedUser(updated)
  } catch (err) {
    actionError.value = 'Mrežna greška - server nije dostupan.'
  } finally {
    actionLoadingId.value = null
  }
}

onMounted(() => {
  fetchUsers()
})
</script>

<template>
  <div class="admin-page">
    <header class="page-header">
      <div>
        <p class="eyebrow">Administracija</p>
        <h1>Upravljanje korisnicima</h1>
        <p>Pregledaj naloge, proveri status i upravljaj blokiranjem.</p>
      </div>
      <div class="page-actions">
        <button class="btn ghost" type="button" :disabled="loading" @click="fetchUsers">
          Osveži listu
        </button>
      </div>
    </header>

    <section class="controls">
      <div class="search">
        <label for="search">Pretraga</label>
        <input
          id="search"
          v-model="search"
          type="text"
          placeholder="Ime, prezime ili ID"
          autocomplete="off"
        />
      </div>
      <label class="toggle">
        <input v-model="showBlockedOnly" type="checkbox" />
        <span>Samo blokirani</span>
      </label>
    </section>

    <p v-if="error" class="state error">{{ error }}</p>
    <p v-else-if="actionError" class="state warning">{{ actionError }}</p>
    <div v-if="loading" class="state">Učitavanje korisnika...</div>
    <div v-else-if="filteredUsers.length === 0" class="state">
      Nema korisnika za prikaz.
    </div>

    <section v-else class="user-grid">
      <article
        v-for="(user, index) in filteredUsers"
        :key="getUserId(user) ?? index"
        class="user-card"
        :class="{ blocked: user.blocked }"
      >
        <div class="card-top">
          <div class="avatar">
            <img v-if="user.profileImage" :src="user.profileImage" :alt="getDisplayName(user)" />
            <span v-else>{{ getInitials(user) }}</span>
          </div>
          <div class="card-meta">
            <h3>{{ getDisplayName(user) }}</h3>
            <div class="meta">ID: {{ getUserId(user) ?? '—' }}</div>
            <div v-if="user.motto" class="meta">„{{ user.motto }}“</div>
          </div>
          <span class="badge" :class="user.blocked ? 'danger' : 'success'">
            {{ user.blocked ? 'Blokiran' : 'Aktivan' }}
          </span>
        </div>

        <p class="bio">
          {{ user.biography || 'Biografija nije dostupna.' }}
        </p>

        <div class="card-actions">
          <button
            class="btn"
            :class="user.blocked ? 'solid' : 'danger'"
            type="button"
            :disabled="actionLoadingId === getUserId(user)"
            @click="toggleBlock(user)"
          >
            <span v-if="actionLoadingId === getUserId(user)" class="spinner"></span>
            {{ user.blocked ? 'Odblokiraj' : 'Blokiraj' }}
          </button>
        </div>
      </article>
    </section>
  </div>
</template>

<style scoped>
.admin-page {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.page-header {
  display: flex;
  align-items: flex-start;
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

.eyebrow {
  text-transform: uppercase;
  font-size: 11px;
  letter-spacing: 0.18em;
  color: var(--accent);
  margin-bottom: 8px;
}

.page-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.summary-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 16px;
}

.summary-card {
  background: rgba(20, 20, 20, 0.8);
  border: 1px solid var(--border);
  border-radius: 16px;
  padding: 16px 18px;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.summary-label {
  font-size: 11px;
  text-transform: uppercase;
  letter-spacing: 0.12em;
  color: var(--muted);
}

.summary-value {
  font-size: 24px;
  font-weight: 600;
  font-family: 'Syne', sans-serif;
}

.controls {
  display: flex;
  align-items: flex-end;
  gap: 16px;
  flex-wrap: wrap;
  padding: 16px 18px;
  border-radius: 16px;
  background: rgba(20, 20, 20, 0.75);
  border: 1px solid var(--border);
}

.search {
  display: flex;
  flex-direction: column;
  gap: 6px;
  flex: 1;
  min-width: 220px;
}

.search label {
  font-size: 11px;
  text-transform: uppercase;
  letter-spacing: 0.12em;
  color: var(--muted);
}

.search input {
  width: 100%;
  padding: 12px 14px;
  border-radius: 12px;
  border: 1px solid rgba(255, 255, 255, 0.12);
  background: rgba(255, 255, 255, 0.04);
  color: var(--text);
  font-family: 'DM Sans', sans-serif;
  font-size: 14px;
}

.search input:focus {
  outline: none;
  border-color: var(--accent);
}

.toggle {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: var(--muted);
  background: rgba(255, 255, 255, 0.04);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 999px;
  padding: 8px 14px;
}

.toggle input {
  accent-color: var(--accent);
}

.user-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(260px, 1fr));
  gap: 16px;
}

.user-card {
  background: rgba(20, 20, 20, 0.85);
  border: 1px solid var(--border);
  border-radius: 18px;
  padding: 18px;
  display: flex;
  flex-direction: column;
  gap: 12px;
  position: relative;
}

.user-card.blocked {
  border-color: rgba(248, 113, 113, 0.5);
  box-shadow: 0 10px 28px rgba(248, 113, 113, 0.12);
}

.card-top {
  display: flex;
  gap: 12px;
  align-items: flex-start;
}

.avatar {
  width: 52px;
  height: 52px;
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.06);
  border: 1px solid rgba(255, 255, 255, 0.08);
  display: grid;
  place-items: center;
  font-weight: 600;
  color: var(--text);
  flex-shrink: 0;
  overflow: hidden;
}

.avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.card-meta {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.card-meta h3 {
  font-size: 16px;
  margin: 0;
}

.meta {
  font-size: 12px;
  color: var(--muted);
}

.badge {
  margin-left: auto;
  padding: 6px 10px;
  border-radius: 999px;
  font-size: 11px;
  text-transform: uppercase;
  letter-spacing: 0.08em;
  font-weight: 600;
  align-self: flex-start;
}

.badge.success {
  background: rgba(52, 211, 153, 0.12);
  border: 1px solid rgba(52, 211, 153, 0.25);
  color: #6ee7b7;
}

.badge.danger {
  background: rgba(248, 113, 113, 0.12);
  border: 1px solid rgba(248, 113, 113, 0.25);
  color: #fca5a5;
}

.bio {
  font-size: 13px;
  color: var(--muted);
  line-height: 1.5;
  margin: 0;
  min-height: 40px;
}

.card-actions {
  display: flex;
  gap: 10px;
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
  display: inline-flex;
  align-items: center;
  gap: 8px;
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
  background: rgba(248, 113, 113, 0.08);
}

.btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

.state {
  font-size: 14px;
  color: var(--muted);
  text-align: center;
  padding: 24px;
}

.state.error {
  color: #f87171;
}

.state.warning {
  color: #facc15;
}

.spinner {
  width: 14px;
  height: 14px;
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

@media (max-width: 900px) {
  .page-header {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
