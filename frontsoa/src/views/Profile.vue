<script setup>
import { ref, onMounted } from 'vue'
import { getAuthHeader } from '../utils/auth'

const baseUrl = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8078'

const profile = ref(null)
const loading = ref(false)
const error = ref('')
const isEditing = ref(false)
const saving = ref(false)

const form = ref({
  username: '',
  email: '',
  firstName: '',
  lastName: '',
  biography: '',
  motto: '',
  profileImage: '',
})

const fetchProfile = async () => {
  loading.value = true
  error.value = ''

  try {
    const response = await fetch(`${baseUrl}/stakeholder-service/api/users/profile`, {
      headers: {
        'Content-Type': 'application/json',
        ...getAuthHeader(),
      }
    })

    if (!response.ok) {
      const data = await response.json().catch(() => ({}))
      error.value = data.message || `Greška pri učitavanju (${response.status})`
      return
    }

    profile.value = await response.json()
    if (profile.value) {
      populateForm()
    }
  } catch (err) {
    error.value = 'Mrežna greška - server nije dostupan.'
  } finally {
    loading.value = false
  }
}

const populateForm = () => {
  if (profile.value) {
    form.value = {
      username: profile.value.username || '',
      email: profile.value.email || '',
      firstName: profile.value.firstName || '',
      lastName: profile.value.lastName || '',
      biography: profile.value.biography || '',
      motto: profile.value.motto || '',
      profileImage: profile.value.profileImage || '',
    }
  }
}

const startEdit = () => {
  isEditing.value = true
  error.value = ''
}

const cancelEdit = () => {
  isEditing.value = false
  populateForm()
  error.value = ''
}

const saveProfile = async () => {
  saving.value = true
  error.value = ''

  try {
    const response = await fetch(`${baseUrl}/stakeholder-service/api/users/profile`, {
      method: 'PATCH',
      headers: {
        'Content-Type': 'application/json',
        ...getAuthHeader(),
      },
      body: JSON.stringify(form.value),
    })

    if (!response.ok) {
      const data = await response.json().catch(() => ({}))
      error.value = data.message || `Greška pri čuvanju (${response.status})`
      return
    }

    profile.value = await response.json()
    isEditing.value = false
  } catch (err) {
    error.value = 'Mrežna greška - server nije dostupan.'
  } finally {
    saving.value = false
  }
}

onMounted(() => {
  fetchProfile()
})
</script>

<template>
  <div class="profile-container">
    <div class="profile-header">
      <h1>Moj profil</h1>
      <button
        v-if="!isEditing && profile"
        class="btn solid"
        @click="startEdit"
      >
        Izmeni profil
      </button>
    </div>

    <div v-if="loading" class="state">
      <span class="spinner"></span> Učitavanje...
    </div>

    <div v-if="error" class="state error">
      {{ error }}
    </div>

    <div v-if="profile && !isEditing" class="profile-view">
      <div class="profile-card">
        <div class="profile-sidebar">
          <div v-if="profile.profileImage" class="profile-image">
            <img :src="profile.profileImage" :alt="profile.firstName" />
          </div>
          <div v-else class="profile-image-placeholder">Nema slike</div>
          
          <div v-if="profile.role" class="profile-role-badge">
            {{ profile.role }}
          </div>
        </div>

        <div class="profile-info">
          <h2 class="profile-name">{{ profile.firstName }} {{ profile.lastName }}</h2>
          <p v-if="profile.motto" class="profile-motto">„{{ profile.motto }}“</p>

          <div class="profile-grid">
            <div class="detail-item">
              <span class="detail-label">Korisničko ime</span>
              <p class="detail-value">@{{ profile.username || '—' }}</p>
            </div>

            <div class="detail-item">
              <span class="detail-label">Email adresa</span>
              <p class="detail-value">{{ profile.email || '—' }}</p>
            </div>
          </div>

          <div class="profile-details-full">
            <div class="detail-item">
              <span class="detail-label">Biografija</span>
              <p class="detail-value bio-text">{{ profile.biography || 'Korisnik još uvek nije dodao biografiju.' }}</p>
            </div>
          </div>
        </div>
      </div>
    </div>

    <form v-if="isEditing" class="profile-form" @submit.prevent="saveProfile">
      <div class="form-row-3">
        <div class="form-group">
          <label for="firstName">Ime</label>
          <input
            id="firstName"
            v-model="form.firstName"
            type="text"
            placeholder="Unesite ime"
            required
          />
        </div>

        <div class="form-group">
          <label for="lastName">Prezime</label>
          <input
            id="lastName"
            v-model="form.lastName"
            type="text"
            placeholder="Unesite prezime"
            required
          />
        </div>

        <div class="form-group">
          <label>Uloga u sistemu (Read-Only)</label>
          <input
            type="text"
            :value="profile?.role || '—'"
            disabled
            class="disabled-input"
          />
        </div>
      </div>

      <div class="form-row-2">
        <div class="form-group">
          <label for="username">Korisničko ime</label>
          <input
            id="username"
            v-model="form.username"
            type="text"
            placeholder="Unesite korisničko ime"
            required
          />
        </div>

        <div class="form-group">
          <label for="email">Email adresa</label>
          <input
            id="email"
            v-model="form.email"
            type="email"
            placeholder="ime@primer.com"
            required
          />
        </div>
      </div>

      <div class="form-group">
        <label for="profileImage">URL profilne slike</label>
        <input
          id="profileImage"
          v-model="form.profileImage"
          type="url"
          placeholder="https://..."
        />
      </div>

      <div class="form-group">
        <label for="motto">Moto / Citat</label>
        <input
          id="motto"
          v-model="form.motto"
          type="text"
          placeholder="Unesite vaš moto"
        />
      </div>

      <div class="form-group">
        <label for="biography">Biografija</label>
        <textarea
          id="biography"
          v-model="form.biography"
          placeholder="Napišite nešto o sebi..."
          rows="5"
        ></textarea>
      </div>

      <div class="form-actions">
        <button
          type="button"
          class="btn ghost"
          :disabled="saving"
          @click="cancelEdit"
        >
          Otkaži
        </button>
        <button
          type="submit"
          class="btn solid"
          :disabled="saving"
        >
          <span v-if="saving" class="spinner"></span>
          {{ saving ? 'Čuvam...' : 'Sačuvaj' }}
        </button>
      </div>
    </form>
  </div>
</template>

<style scoped>
.profile-container {
  /* Prošireno sa 850px na 1050px za bolji pregled detaljnijih informacija */
  max-width: 1050px;
  margin: 0 auto;
  padding: 24px;
}

.profile-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32px;
  gap: 16px;
}

.profile-header h1 {
  font-size: 28px;
  margin: 0;
}

.profile-view {
  animation: fadeIn 0.3s ease-in;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(8px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.profile-card {
  background: rgba(20, 20, 20, 0.5);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 18px;
  padding: 40px;
  display: flex;
  gap: 48px;
}

.profile-sidebar {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
  flex-shrink: 0;
}

.profile-image {
  width: 160px;
  height: 160px;
  border-radius: 16px;
  overflow: hidden;
  border: 2px solid rgba(255, 255, 255, 0.05);
}

.profile-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.profile-image-placeholder {
  width: 160px;
  height: 160px;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  display: grid;
  place-items: center;
  font-size: 13px;
  color: var(--muted);
}

.profile-role-badge {
  background: rgba(var(--accent-rgb, 255, 255, 255), 0.1);
  color: var(--accent, #fff);
  border: 1px solid rgba(var(--accent-rgb, 255, 255, 255), 0.2);
  padding: 6px 14px;
  border-radius: 99px;
  font-size: 12px;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.profile-info {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.profile-name {
  font-size: 28px;
  margin: 0 0 8px 0;
  font-weight: 600;
}

.profile-motto {
  font-size: 15px;
  font-style: italic;
  color: var(--muted);
  margin: 0 0 28px 0;
}

.profile-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 24px;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  padding: 24px 0;
  margin-bottom: 24px;
}

.profile-details-full {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.detail-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.detail-label {
  font-size: 11px;
  text-transform: uppercase;
  letter-spacing: 0.12em;
  color: var(--muted);
  font-weight: 600;
}

.detail-value {
  font-size: 15px;
  line-height: 1.5;
  margin: 0;
  word-break: break-word;
}

.bio-text {
  color: rgba(255, 255, 255, 0.85);
}

.profile-form {
  background: rgba(20, 20, 20, 0.5);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 18px;
  padding: 40px;
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.form-row-2, .form-row-3 {
  display: flex;
  gap: 20px;
}

.form-row-2 .form-group, .form-row-3 .form-group {
  flex: 1;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-group label {
  font-size: 11px;
  text-transform: uppercase;
  letter-spacing: 0.12em;
  color: var(--muted);
  font-weight: 600;
}

.form-group input,
.form-group textarea {
  background: rgba(255, 255, 255, 0.04);
  border: 1px solid rgba(255, 255, 255, 0.12);
  border-radius: 12px;
  color: var(--text);
  padding: 12px 14px;
  font-family: 'DM Sans', sans-serif;
  font-size: 14px;
  width: 100%;
  box-sizing: border-box;
}

.form-group textarea {
  resize: vertical;
  min-height: 120px;
}

.form-group input:focus,
.form-group textarea:focus {
  outline: none;
  border-color: var(--accent);
}

.disabled-input {
  opacity: 0.6;
  cursor: not-allowed;
  background: rgba(255, 255, 255, 0.02) !important;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 8px;
}

.btn {
  border-radius: 999px;
  padding: 10px 24px;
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

.btn:hover:not(:disabled) {
  transform: translateY(-1px);
}

.state {
  font-size: 14px;
  color: var(--muted);
  text-align: center;
  padding: 32px;
}

.state.error {
  color: #ff4d4d;
}

.spinner {
  width: 14px;
  height: 14px;
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-top-color: #fff;
  border-radius: 50%;
  display: inline-block;
  animation: spin 0.7s linear infinite;
  margin-right: 8px;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

@media (max-width: 768px) {
  .profile-container {
    padding: 16px;
  }

  .form-row-2, .form-row-3 {
    flex-direction: column;
    gap: 24px;
  }

  .profile-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .profile-card {
    flex-direction: column;
    padding: 24px;
    gap: 28px;
  }

  .profile-sidebar {
    align-items: flex-start;
  }

  .profile-form {
    padding: 24px;
  }
  
  .form-actions {
    justify-content: flex-start;
  }
}
</style>