<template>
  <div class="create-wrapper">
    <div class="create-card">
      <h1 class="create-title">Novi blog</h1>

      <div class="form">
        <div class="field" :class="{ error: errors.title }">
          <label for="title">Naslov</label>
          <input
            id="title"
            v-model="form.title"
            type="text"
            placeholder="Unesite naslov bloga"
          />
          <span v-if="errors.title" class="error-msg">{{ errors.title }}</span>
        </div>

        <div class="field" :class="{ error: errors.description }">
          <label>Opis</label>
          <div class="md-tabs">
            <button
              class="md-tab"
              :class="{ active: activeTab === 'write' }"
              type="button"
              @click="activeTab = 'write'"
            >Pisanje</button>
        </div>
          <textarea
            v-if="activeTab === 'write'"
            id="description"
            v-model="form.description"
            rows="8"
            placeholder="Pišite ...&#10;&#10;## Naslov&#10;**bold**, *italic*, `kod`"
          ></textarea>
          <div
            v-else
            class="md-preview markdown-body"
            v-html="renderedDescription"
          ></div>
          <span v-if="errors.description" class="error-msg">{{ errors.description }}</span>
        </div>

        <div class="field">
          <label for="imageUrl">URL slike <span class="label-hint">(opcionalno)</span></label>
          <input
            id="imageUrl"
            v-model="form.imageUrla"
            type="url"
            placeholder="https://..."
          />
        </div>

        <div v-if="form.imageUrla" class="img-preview">
          <img
            :src="form.imageUrla"
            alt="Pregled slike"
            @error="(e) => (e.target.style.display = 'none')"
          />
        </div>

        <p v-if="serverError" class="server-error">{{ serverError }}</p>
        <p v-if="success" class="success-msg">Blog uspješno objavljen! Preusmjeravanje...</p>

        <div class="actions">
          <RouterLink class="btn-cancel" to="/">Odustani</RouterLink>
          <button class="btn-submit" @click="submit" :disabled="loading">
            <span v-if="!loading">Objavi</span>
            <span v-else class="spinner"></span>
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { marked } from 'marked'
import { getAuthHeader } from '../utils/auth'

marked.setOptions({ breaks: true })

export default {
  name: 'CreateBlogPage',

  data() {
    return {
      activeTab: 'write',
      form: {
        title: '',
        description: '',
        imageUrla: '',
      },
      errors: {},
      serverError: '',
      success: false,
      loading: false,
    }
  },

  computed: {
    renderedDescription() {
      return this.form.description ? marked.parse(this.form.description) : '<p style="opacity:0.4">Nema sadržaja za prikaz.</p>'
    },
  },

  methods: {
    validate() {
      this.errors = {}
      if (!this.form.title.trim()) this.errors.title = 'Naslov je obavezan.'
      if (!this.form.description.trim()) this.errors.description = 'Opis je obavezan.'
      return Object.keys(this.errors).length === 0
    },

    async submit() {
      this.serverError = ''
      this.success = false
      if (!this.validate()) return

      this.loading = true
      try {
        const baseUrl = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8078'
        const res = await fetch(`${baseUrl}/blog-service/api/BlogPost`, {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            ...getAuthHeader(),
          },
          body: JSON.stringify({
            title: this.form.title,
            description: this.form.description,
            imageUrla: this.form.imageUrla || null,
          }),
        })

        if (!res.ok) {
          const data = await res.json().catch(() => ({}))
          this.serverError = data.message || `Greška (${res.status}). Pokušajte ponovo.`
          return
        }

        this.success = true
        setTimeout(() => this.$router.push('/'), 1200)
      } catch {
        this.serverError = 'Mrežna greška — da li server radi?'
      } finally {
        this.loading = false
      }
    },
  },
}
</script>

<style scoped>
.create-wrapper {
  display: flex;
  justify-content: center;
  padding: 16px 0 48px;
}

.create-card {
  width: 100%;
  max-width: 680px;
  background: var(--panel);
  border: 1px solid var(--border);
  border-radius: 20px;
  padding: 40px 44px;
}

.create-title {
  font-family: 'Syne', sans-serif;
  font-size: 26px;
  font-weight: 700;
  color: var(--text);
  margin-bottom: 32px;
}

.form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.field {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

label {
  font-size: 12px;
  font-weight: 500;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  color: var(--muted);
}

.label-hint {
  text-transform: none;
  letter-spacing: 0;
  font-weight: 400;
  opacity: 0.6;
}

input, textarea {
  width: 100%;
  padding: 13px 16px;
  background: rgba(255, 255, 255, 0.04);
  border: 1px solid var(--border);
  border-radius: 10px;
  color: var(--text);
  font-family: 'DM Sans', sans-serif;
  font-size: 15px;
  outline: none;
  resize: vertical;
  transition: border-color 0.2s, background 0.2s;
}

input::placeholder, textarea::placeholder {
  color: var(--muted);
  opacity: 0.6;
}

input:focus, textarea:focus {
  border-color: var(--accent);
  background: rgba(255, 90, 30, 0.05);
}

.field.error input,
.field.error textarea,
.field.error .md-preview {
  border-color: #ff4d4d;
}

.error-msg {
  font-size: 12px;
  color: #ff4d4d;
}

/* Markdown tabs */
.md-tabs {
  display: flex;
  gap: 4px;
  background: rgba(255,255,255,0.04);
  border: 1px solid var(--border);
  border-radius: 8px;
  padding: 4px;
  width: fit-content;
}

.md-tab {
  padding: 6px 16px;
  font-size: 13px;
  font-weight: 500;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  background: transparent;
  color: var(--muted);
  transition: background 0.15s, color 0.15s;
}

.md-tab.active {
  background: var(--accent);
  color: #fff;
}

.md-preview {
  min-height: 180px;
  padding: 13px 16px;
  background: rgba(255, 255, 255, 0.04);
  border: 1px solid var(--border);
  border-radius: 10px;
  font-size: 15px;
  line-height: 1.6;
  color: var(--text);
}

/* Markdown content styles (unscoped via :deep) */
.md-preview :deep(h1),
.md-preview :deep(h2),
.md-preview :deep(h3) {
  font-family: 'Syne', sans-serif;
  color: var(--text);
  margin: 16px 0 8px;
}
.md-preview :deep(h1) { font-size: 22px; }
.md-preview :deep(h2) { font-size: 18px; }
.md-preview :deep(h3) { font-size: 15px; }
.md-preview :deep(p) { margin: 0 0 10px; }
.md-preview :deep(ul),
.md-preview :deep(ol) { padding-left: 20px; margin: 0 0 10px; }
.md-preview :deep(li) { margin-bottom: 4px; }
.md-preview :deep(code) {
  background: rgba(255,255,255,0.08);
  border-radius: 4px;
  padding: 2px 6px;
  font-size: 13px;
  font-family: ui-monospace, monospace;
}
.md-preview :deep(pre) {
  background: rgba(255,255,255,0.06);
  border-radius: 8px;
  padding: 14px 16px;
  overflow-x: auto;
  margin: 0 0 10px;
}
.md-preview :deep(pre code) {
  background: none;
  padding: 0;
}
.md-preview :deep(blockquote) {
  border-left: 3px solid var(--accent);
  padding-left: 12px;
  color: var(--muted);
  margin: 0 0 10px;
}
.md-preview :deep(strong) { color: var(--text); }
.md-preview :deep(a) { color: var(--accent); }
.md-preview :deep(hr) { border-color: var(--border); margin: 16px 0; }

/* Image preview */
.img-preview {
  border-radius: 12px;
  overflow: hidden;
  max-height: 220px;
}

.img-preview img {
  width: 100%;
  height: 220px;
  object-fit: cover;
  display: block;
}

/* Feedback */
.server-error {
  font-size: 13px;
  color: #ff4d4d;
  background: rgba(255, 77, 77, 0.1);
  border: 1px solid rgba(255, 77, 77, 0.25);
  border-radius: 8px;
  padding: 10px 14px;
}

.success-msg {
  font-size: 13px;
  color: #4dff91;
  background: rgba(77, 255, 145, 0.08);
  border: 1px solid rgba(77, 255, 145, 0.2);
  border-radius: 8px;
  padding: 10px 14px;
}

/* Actions */
.actions {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
  margin-top: 4px;
}

.btn-cancel {
  display: inline-flex;
  align-items: center;
  padding: 12px 22px;
  background: transparent;
  border: 1px solid var(--border);
  border-radius: 999px;
  color: var(--text);
  font-size: 14px;
  font-weight: 600;
  text-decoration: none;
  transition: background 0.2s;
}

.btn-cancel:hover {
  background: rgba(255, 255, 255, 0.05);
}

.btn-submit {
  padding: 12px 28px;
  background: var(--accent);
  color: #fff;
  font-family: 'Syne', sans-serif;
  font-size: 15px;
  font-weight: 600;
  border: none;
  border-radius: 999px;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 96px;
  transition: background 0.2s, transform 0.15s, box-shadow 0.2s;
}

.btn-submit:hover:not(:disabled) {
  background: #ff6e38;
  transform: translateY(-1px);
  box-shadow: 0 6px 20px rgba(255, 90, 30, 0.35);
}

.btn-submit:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.spinner {
  width: 18px;
  height: 18px;
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-top-color: #fff;
  border-radius: 50%;
  animation: spin 0.7s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

@media (max-width: 640px) {
  .create-card { padding: 28px 20px; }
}
</style>
