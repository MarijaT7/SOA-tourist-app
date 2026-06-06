<template>
  <div class="users-page">
    <div class="page-header">
      <div>
        <h1>{{ showingAll ? 'Svi korisnici' : 'Preporučeni korisnici' }}</h1>
        <p class="page-sub">
          {{ showingAll
            ? 'Zaprati nekoga da bi video prilagođene preporuke'
            : 'Korisnici preporučeni na osnovu tvoje mreže' }}
        </p>
      </div>
    </div>

    <div v-if="loading" class="state-msg">Učitavanje korisnika...</div>
    <div v-else-if="error" class="state-msg error">{{ error }}</div>
    <div v-else-if="users.length === 0" class="state-msg">Nema korisnika za prikaz.</div>

    <div v-else class="users-grid">
      <div
        v-for="user in users"
        :key="user.userId"
        class="user-card"
        @click="openProfile(user)"
      >
        <div class="card-avatar">
          <img
            v-if="user.profileImage"
            :src="user.profileImage"
            :alt="user.firstName"
            @error="(e) => (e.target.style.display = 'none')"
          />
          <div v-else class="avatar-placeholder">
            {{ initials(user) }}
          </div>
        </div>
        <div class="card-body">
          <div class="card-name">{{ user.firstName }} {{ user.lastName }}</div>
          <div class="card-username">@{{ user.username }}</div>
          <div v-if="user.motto" class="card-motto">„{{ user.motto }}"</div>
          <div v-if="user.biography" class="card-bio">{{ user.biography }}</div>
        </div>
        <div class="card-footer">
          <button class="btn-view" @click.stop="openProfile(user)">Pogledaj profil →</button>
        </div>
      </div>
    </div>

    <!-- Profile modal -->
    <Teleport to="body">
      <div v-if="activeUser" class="modal-overlay" @click.self="closeProfile">
        <div class="modal">
          <button class="modal-close" @click="closeProfile">✕</button>

          <div class="modal-avatar">
            <img
              v-if="activeUser.profileImage"
              :src="activeUser.profileImage"
              :alt="activeUser.firstName"
              @error="(e) => (e.target.style.display = 'none')"
            />
            <div v-else class="avatar-placeholder large">{{ initials(activeUser) }}</div>
          </div>

          <div class="modal-body">
            <h2 class="modal-name">{{ activeUser.firstName }} {{ activeUser.lastName }}</h2>
            <span class="modal-username">@{{ activeUser.username }}</span>

            <p v-if="activeUser.motto" class="modal-motto">„{{ activeUser.motto }}"</p>
            <p v-if="activeUser.biography" class="modal-bio">{{ activeUser.biography }}</p>

            <div class="modal-actions">
              <button
                v-if="!followStatus[activeUser.userId]"
                class="btn-follow"
                :disabled="followLoading"
                @click="follow(activeUser)"
              >
                <span v-if="followLoading" class="spinner"></span>
                <span v-else>+ Zaprati</span>
              </button>
              <span v-else class="badge-following">✓ Pratiš</span>
            </div>

            <!-- Blogs - only if following -->
            <div v-if="followStatus[activeUser.userId]" class="blogs-section">
              <h3 class="blogs-title">Blogovi</h3>

              <div v-if="blogsLoading" class="state-msg small">Učitavanje blogova...</div>
              <div v-else-if="userBlogs.length === 0" class="state-msg small">Korisnik nema objavljenih blogova.</div>
              <div v-else class="blogs-list">
                <div v-for="post in userBlogs" :key="post.id" class="blog-item">
                  <div class="blog-title">{{ post.title }}</div>
                  <div class="blog-meta">
                    <span class="blog-date">{{ formatDate(post.createdDate) }}</span>
                    <span class="blog-likes">♥ {{ post.likes?.length ?? 0 }}</span>
                  </div>
                </div>
              </div>
            </div>

            <div v-else class="follow-hint">
              Zaprati korisnika da bi video njegove blogove.
            </div>
          </div>
        </div>
      </div>
    </Teleport>
  </div>
</template>

<script>
import { getAuthHeader, parseJwt, getToken } from '../utils/auth'

const BASE = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8078'

export default {
  name: 'UsersPage',

  data() {
    return {
      users: [],
      showingAll: false,
      loading: true,
      error: '',

      activeUser: null,
      followStatus: {},   // userId -> bool
      followLoading: false,

      userBlogs: [],
      blogsLoading: false,
    }
  },

  async mounted() {
    await this.loadUsers()
  },

  methods: {
    async loadUsers() {
      this.loading = true
      this.error = ''
      try {
        // 1. Dohvati sistemske preporuke
        const recRes = await fetch(`${BASE}/follower-service/followers/recommendations`, {
          headers: getAuthHeader(),
        })
        if (!recRes.ok) throw new Error(`Recommendations ${recRes.status}`)
        const recommended = await recRes.json()

        if (recommended.length > 0) {
          // Korisnik prati nekoga → prikaži sistemske preporuke
          this.users = recommended
          this.showingAll = false
        } else {
          // Korisnik ne prati nikoga → prikaži sve turiste
          const allRes = await fetch(`${BASE}/stakeholder-service/internal/users/tourists`, {
            headers: getAuthHeader(),
          })
          if (!allRes.ok) throw new Error(`Tourists ${allRes.status}`)
          const tourists = await allRes.json()

          // Isključi trenutnog korisnika iz liste
          const myId = this.myUserId()
          this.users = tourists
            .filter(u => u.id !== myId)
            .map(u => ({
              userId: u.id,
              username: u.userName ?? u.username,
              firstName: u.firstName,
              lastName: u.lastName,
              profileImage: u.profileImage,
              biography: u.biography,
              motto: u.motto,
            }))
          this.showingAll = true
        }

        // Provjeri follow status za svakog
        await this.loadFollowStatuses()
      } catch (e) {
        this.error = 'Nije moguće učitati korisnike. (' + e.message + ')'
      } finally {
        this.loading = false
      }
    },

    async loadFollowStatuses() {
      await Promise.all(
        this.users.map(async (u) => {
          try {
            const res = await fetch(`${BASE}/follower-service/followers/is-following/${u.userId}`, {
              headers: getAuthHeader(),
            })
            if (res.ok) {
              const val = await res.json()
              this.followStatus[u.userId] = val
            }
          } catch {
            // ignore
          }
        })
      )
    },

    async openProfile(user) {
      this.activeUser = user
      this.userBlogs = []
      document.body.style.overflow = 'hidden'

      if (this.followStatus[user.userId]) {
        await this.fetchBlogs(user.userId)
      }
    },

    closeProfile() {
      this.activeUser = null
      this.userBlogs = []
      document.body.style.overflow = ''
    },

    async follow(user) {
      this.followLoading = true
      try {
        const res = await fetch(`${BASE}/follower-service/followers/follow/${user.userId}`, {
          method: 'POST',
          headers: getAuthHeader(),
        })
        if (!res.ok) throw new Error()

        const posts = await res.json()
        this.followStatus[user.userId] = true
        this.userBlogs = posts

        // Ako smo bili u "svi korisnici" modu, reload da vidimo prave preporuke
        if (this.showingAll) {
          // Ne reload odmah - korisnik je u modalu, reload kad zatvori
          this._reloadOnClose = true
        }
      } catch {
        // ignore - follow failed silently
      } finally {
        this.followLoading = false
      }
    },

    async fetchBlogs(userId) {
      this.blogsLoading = true
      try {
        const res = await fetch(`${BASE}/blog-service/api/BlogPost/user/${userId}`, {
          headers: getAuthHeader(),
        })
        if (res.ok) {
          const data = await res.json()
          this.userBlogs = data
        } else {
          this.userBlogs = []
        }
      } catch {
        this.userBlogs = []
      } finally {
        this.blogsLoading = false
      }
    },

    myUserId() {
      const payload = parseJwt(getToken())
      return payload ? Number(payload.user_id ?? payload.sub) : null
    },

    initials(user) {
      const f = user.firstName?.[0] ?? ''
      const l = user.lastName?.[0] ?? ''
      return (f + l).toUpperCase() || '?'
    },

    formatDate(dateStr) {
      if (!dateStr) return ''
      return new Date(dateStr).toLocaleDateString('sr-Latn', {
        day: '2-digit', month: 'short', year: 'numeric',
      })
    },

    async handleClose() {
      this.closeProfile()
      if (this._reloadOnClose) {
        this._reloadOnClose = false
        await this.loadUsers()
      }
    },
  },

  watch: {
    activeUser(val) {
      if (!val && this._reloadOnClose) {
        this._reloadOnClose = false
        this.loadUsers()
      }
    },
  },
}
</script>

<style scoped>
.users-page { display: flex; flex-direction: column; gap: 28px; }

.page-header { display: flex; justify-content: space-between; align-items: flex-end; }
.page-header h1 { font-family: 'Syne', sans-serif; font-size: 28px; margin: 0 0 6px; }
.page-sub { color: var(--muted); font-size: 14px; margin: 0; }

.state-msg { text-align: center; color: var(--muted); padding: 48px 0; font-size: 15px; }
.state-msg.small { padding: 16px 0; font-size: 14px; }
.state-msg.error { color: #ff4d4d; }

/* Grid */
.users-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.user-card {
  background: var(--panel);
  border: 1px solid var(--border);
  border-radius: 16px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
}
.user-card:hover { transform: translateY(-3px); box-shadow: 0 12px 40px rgba(0,0,0,0.4); }

.card-avatar {
  height: 120px;
  background: rgba(255,255,255,0.04);
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}
.card-avatar img { width: 100%; height: 100%; object-fit: cover; }

.avatar-placeholder {
  width: 64px; height: 64px; border-radius: 50%;
  background: var(--accent-soft, rgba(255,90,30,0.15));
  border: 1px solid rgba(255,90,30,0.3);
  display: flex; align-items: center; justify-content: center;
  font-family: 'Syne', sans-serif; font-size: 20px; font-weight: 700;
  color: var(--accent);
}
.avatar-placeholder.large { width: 88px; height: 88px; font-size: 28px; }

.card-body { padding: 16px 18px; flex: 1; display: flex; flex-direction: column; gap: 4px; }
.card-name { font-family: 'Syne', sans-serif; font-size: 16px; font-weight: 600; }
.card-username { font-size: 13px; color: var(--accent); }
.card-motto { font-size: 13px; color: var(--muted); font-style: italic; margin-top: 4px; }
.card-bio {
  font-size: 13px; color: var(--muted); line-height: 1.5; margin-top: 4px;
  display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden;
}

.card-footer { padding: 12px 18px; border-top: 1px solid var(--border); }
.btn-view {
  font-size: 13px; color: var(--accent); background: none; border: none;
  cursor: pointer; padding: 0; font-family: 'DM Sans', sans-serif;
  transition: opacity 0.2s;
}
.btn-view:hover { opacity: 0.7; }

/* Modal */
.modal-overlay {
  position: fixed; inset: 0; z-index: 100;
  background: rgba(0,0,0,0.75); backdrop-filter: blur(4px);
  display: flex; align-items: center; justify-content: center;
  padding: 24px 16px;
}
.modal {
  position: relative; background: var(--panel); border: 1px solid var(--border);
  border-radius: 20px; width: 100%; max-width: 560px;
  max-height: 90vh; overflow-y: auto;
  display: flex; flex-direction: column; align-items: center;
  padding-bottom: 32px;
}
.modal-close {
  position: sticky; top: 16px; left: calc(100% - 52px);
  align-self: flex-end; margin: 16px 16px 0;
  width: 36px; height: 36px; border-radius: 50%;
  background: rgba(255,255,255,0.08); border: 1px solid var(--border);
  color: var(--text); font-size: 14px; cursor: pointer;
  display: flex; align-items: center; justify-content: center;
  flex-shrink: 0; transition: background 0.2s; z-index: 1;
}
.modal-close:hover { background: rgba(255,255,255,0.15); }

.modal-avatar {
  width: 88px; height: 88px; border-radius: 50%;
  overflow: hidden; margin-top: 8px; flex-shrink: 0;
  border: 2px solid var(--border);
  display: flex; align-items: center; justify-content: center;
}
.modal-avatar img { width: 100%; height: 100%; object-fit: cover; }

.modal-body {
  padding: 20px 32px 0;
  display: flex; flex-direction: column; align-items: center;
  gap: 8px; width: 100%;
}
.modal-name { font-family: 'Syne', sans-serif; font-size: 22px; font-weight: 700; margin: 0; }
.modal-username { font-size: 14px; color: var(--accent); }
.modal-motto { font-size: 14px; font-style: italic; color: var(--muted); text-align: center; margin: 4px 0 0; }
.modal-bio { font-size: 14px; color: var(--muted); text-align: center; line-height: 1.6; margin: 0; }

.modal-actions { margin-top: 16px; }
.btn-follow {
  padding: 10px 28px; background: var(--accent); color: #fff;
  font-family: 'Syne', sans-serif; font-size: 14px; font-weight: 600;
  border: none; border-radius: 999px; cursor: pointer;
  display: inline-flex; align-items: center; gap: 8px;
  transition: background 0.2s, transform 0.15s;
}
.btn-follow:hover:not(:disabled) { background: #ff6e38; transform: translateY(-1px); }
.btn-follow:disabled { opacity: 0.6; cursor: not-allowed; }

.badge-following {
  display: inline-block; padding: 8px 20px;
  background: rgba(255,90,30,0.12); border: 1px solid rgba(255,90,30,0.3);
  color: var(--accent); border-radius: 999px; font-size: 14px; font-weight: 600;
}

.follow-hint {
  margin-top: 20px; width: 100%;
  text-align: center; font-size: 14px; color: var(--muted);
  padding: 20px; border: 1px dashed var(--border); border-radius: 12px;
}

/* Blogs */
.blogs-section { width: 100%; margin-top: 20px; }
.blogs-title {
  font-family: 'Syne', sans-serif; font-size: 16px; font-weight: 600;
  margin: 0 0 12px; text-align: left;
}
.blogs-list { display: flex; flex-direction: column; gap: 10px; }
.blog-item {
  background: rgba(255,255,255,0.03); border: 1px solid var(--border);
  border-radius: 10px; padding: 12px 16px;
}
.blog-title { font-size: 14px; font-weight: 500; line-height: 1.4; }
.blog-meta { display: flex; gap: 12px; margin-top: 6px; }
.blog-date { font-size: 12px; color: var(--muted); }
.blog-likes { font-size: 12px; color: var(--accent); }

.spinner {
  width: 14px; height: 14px;
  border: 2px solid rgba(255,255,255,0.3); border-top-color: #fff;
  border-radius: 50%; animation: spin 0.7s linear infinite;
}
@keyframes spin { to { transform: rotate(360deg); } }
</style>