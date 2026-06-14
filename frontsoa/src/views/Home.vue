<template>
  <div class="home">
    <!-- Guest -->
    <div v-if="!authState.isLoggedIn" class="guest-hero">
      <h1>Dobrodošli u TourApp</h1>
      <p>Prijavite se kako biste pregledali blogove i objavili vlastiti.</p>
      <RouterLink class="btn-login" to="/login">Prijava</RouterLink>
    </div>

    <template v-else>
      <div class="home-header">
        <RouterLink class="btn-create" to="/blog/create">+ Novi blog</RouterLink>
      </div>

      <div v-if="loading" class="state-msg">Učitavanje blogova...</div>
      <div v-else-if="error" class="state-msg error">{{ error }}</div>
      <div v-else-if="posts.length === 0" class="state-msg">Nema objavljenih blogova. Budi prvi!</div>

      <div v-else class="posts-grid">
        <div
          v-for="post in posts"
          :key="post.id"
          class="post-card"
          @click="openPost(post)"
        >
          <img
            v-if="post.imageUrl"
            :src="post.imageUrl"
            :alt="post.title"
            class="post-img"
            @error="(e) => (e.target.style.display = 'none')"
          />
          <div class="post-body">
            <h2 class="post-title">{{ post.title }}</h2>
            <div class="post-desc markdown-body" v-html="renderMarkdown(post.description)"></div>
            <div class="post-meta">
              <span class="post-date">{{ formatDate(post.createdDate) }}</span>
              <span class="post-likes">♥ {{ post.likes?.length ?? 0 }}</span>
            </div>
          </div>
        </div>
      </div>
    </template>

    <!-- ── Modal ── -->
    <Teleport to="body">
      <div v-if="activePost" class="modal-overlay" @click.self="closePost">
        <div class="modal">
          <button class="modal-close" @click="closePost">✕</button>

          <img
            v-if="activePost.imageUrl"
            :src="activePost.imageUrl"
            :alt="activePost.title"
            class="modal-img"
            @error="(e) => (e.target.style.display = 'none')"
          />

          <div class="modal-body">
            <h1 class="modal-title">{{ activePost.title }}</h1>
            <span class="modal-date">{{ formatDate(activePost.createdDate) }}</span>

            <div class="modal-content markdown-body" v-html="renderMarkdown(activePost.description)"></div>

            <!-- Like -->
            <div class="like-row">
              <button
                class="btn-like"
                :class="{ liked: isLiked }"
                @click="toggleLike"
                :disabled="likeLoading"
              >
                {{ isLiked ? '♥' : '♡' }} {{ likeCount }}
              </button>
            </div>

            <!-- Comments -->
            <div class="comments-section">
              <h3 class="comments-title">Komentari ({{ comments.length }})</h3>

              <div v-if="commentsLoading" class="state-msg small">Učitavanje...</div>
              <div v-else-if="comments.length === 0" class="state-msg small">Nema komentara.</div>
              <div v-else class="comments-list">
                <div v-for="c in comments" :key="c.id" class="comment">
                  <div class="comment-header">
                    <span class="comment-author">{{ c.username }}</span>
                    <span class="comment-date">{{ formatDate(c.createdAt) }}</span>
                  </div>
                  <div class="comment-text markdown-body" v-html="renderMarkdown(c.text)"></div>
                </div>
              </div>

              <!-- New comment -->
              <div class="comment-form">
                <textarea
                  v-model="newComment"
                  rows="3"
                  placeholder="Napišite komentar... "
                ></textarea>
                <button
                  class="btn-comment"
                  @click="postComment"
                  :disabled="commentLoading || !newComment.trim()"
                >
                  <span v-if="!commentLoading">Objavi</span>
                  <span v-else class="spinner"></span>
                </button>
              </div>
              <p v-if="commentError" class="server-error">{{ commentError }}</p>
            </div>
          </div>
        </div>
      </div>
    </Teleport>
  </div>
</template>

<script>
import { marked } from 'marked'
import { getAuthState, getAuthHeader, parseJwt, getToken } from '../utils/auth'

marked.setOptions({ breaks: true })

export default {
  name: 'HomePage',

  data() {
    return {
      posts: [],
      loading: true,
      error: '',
      authState: getAuthState(),

      // modal
      activePost: null,
      likeCount: 0,
      likeLoading: false,

      // comments
      comments: [],
      commentsLoading: false,
      newComment: '',
      commentLoading: false,
      commentError: '',
    }
  },

  computed: {
    isLiked() {
      const payload = parseJwt(getToken())
      const userId = payload?.user_id ?? payload?.sub
      if (!userId || !this.activePost) return false
      return (this.activePost.likes ?? []).includes(Number(userId))
    },
  },

  async mounted() {
    if (this.authState.isLoggedIn) await this.fetchPosts()
    else this.loading = false
  },

  methods: {
    async fetchPosts() {
      this.loading = true
      this.error = ''
      try {
        const base = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8078'
        const res = await fetch(`${base}/blog-service/api/BlogPost`, {
          headers: { 'Content-Type': 'application/json', ...getAuthHeader() },
        })
        if (!res.ok) throw new Error()
        const data = await res.json()
        const payload= parseJwt(getToken())
        const userId= Number(payload?.user_id ?? payload?.sub)
        this.posts = data.filter(p=>p.userId === userId).reverse()
      } catch {
        this.error = 'Nije moguće učitati blogove.'
      } finally {
        this.loading = false
      }
    },

    async openPost(post) {
      this.activePost = { ...post }
      this.likeCount = post.likes?.length ?? 0
      this.newComment = ''
      this.commentError = ''
      document.body.style.overflow = 'hidden'
      await this.fetchComments(post.id)
    },

    closePost() {
      this.activePost = null
      this.comments = []
      document.body.style.overflow = ''
    },

    async fetchComments(postId) {
      this.commentsLoading = true
      try {
        const base = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8078'
        const res = await fetch(`${base}/blog-service/api/Comment/post/${postId}`, {
          headers: { ...getAuthHeader() },
        })
        if (res.ok) this.comments = await res.json()
        else this.comments = []
      } catch {
        this.comments = []
      } finally {
        this.commentsLoading = false
      }
    },

    async toggleLike() {
      if (!this.activePost) return
      this.likeLoading = true
      try {
        const base = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8078'
        const res = await fetch(`${base}/blog-service/api/BlogPost/${this.activePost.id}`, {
          method: 'PUT',
          headers: { ...getAuthHeader() },
        })
        if (!res.ok) return

        const payload = parseJwt(getToken())
        const userId = Number(payload?.user_id ?? payload?.sub)
        const likes = [...(this.activePost.likes ?? [])]
        const idx = likes.indexOf(userId)
        if (idx === -1) likes.push(userId)
        else likes.splice(idx, 1)

        this.activePost = { ...this.activePost, likes }
        this.likeCount = likes.length

        // update card in grid too
        const card = this.posts.find(p => p.id === this.activePost.id)
        if (card) card.likes = likes
      } finally {
        this.likeLoading = false
      }
    },

    async postComment() {
      if (!this.newComment.trim()) return
      this.commentLoading = true
      this.commentError = ''
      try {
        const base = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8078'
        const res = await fetch(`${base}/blog-service/api/Comment`, {
          method: 'POST',
          headers: { 'Content-Type': 'application/json', ...getAuthHeader() },
          body: JSON.stringify({ text: this.newComment, blogPostId: this.activePost.id }),
        })
        if (!res.ok) throw new Error()
        const created = await res.json()
        this.comments.push(created)
        this.newComment = ''
      } catch {
        this.commentError = 'Greška pri slanju komentara.'
      } finally {
        this.commentLoading = false
      }
    },

    renderMarkdown(text) {
      return text ? marked.parse(text) : ''
    },

    formatDate(dateStr) {
      if (!dateStr) return ''
      return new Date(dateStr).toLocaleDateString('sr-Latn', {
        day: '2-digit', month: 'short', year: 'numeric',
      })
    },
  },
}
</script>

<style scoped>
.home { display: flex; flex-direction: column; gap: 24px; }

/* Guest */
.guest-hero {
  display: flex; flex-direction: column; align-items: center;
  justify-content: center; text-align: center; gap: 16px;
  padding: 80px 24px; border-radius: 24px;
  background: linear-gradient(135deg, rgba(20,20,20,0.96), rgba(255,90,30,0.08));
  border: 1px solid var(--border);
}
.guest-hero h1 { font-family: 'Syne', sans-serif; font-size: 34px; margin: 0; }
.guest-hero p { color: var(--muted); font-size: 15px; margin: 0; }
.btn-login {
  margin-top: 8px; padding: 12px 28px; background: var(--accent);
  color: #fff; font-family: 'Syne', sans-serif; font-size: 14px; font-weight: 600;
  border-radius: 999px; text-decoration: none;
  transition: background 0.2s, transform 0.15s, box-shadow 0.2s;
}
.btn-login:hover { background: #ff6e38; transform: translateY(-1px); box-shadow: 0 6px 20px rgba(255,90,30,0.3); }

/* Header */
.home-header { display: flex; justify-content: flex-end; }
.btn-create {
  padding: 10px 22px; background: var(--accent); color: #fff;
  font-family: 'Syne', sans-serif; font-size: 14px; font-weight: 600;
  border-radius: 999px; text-decoration: none;
  transition: background 0.2s, transform 0.15s, box-shadow 0.2s;
}
.btn-create:hover { background: #ff6e38; transform: translateY(-1px); box-shadow: 0 6px 20px rgba(255,90,30,0.3); }

/* State */
.state-msg { text-align: center; color: var(--muted); padding: 48px 0; font-size: 15px; }
.state-msg.small { padding: 16px 0; font-size: 14px; }
.state-msg.error { color: #ff4d4d; }

/* Grid */
.posts-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(300px, 1fr)); gap: 20px; }
.post-card {
  background: var(--panel); border: 1px solid var(--border); border-radius: 16px;
  overflow: hidden; display: flex; flex-direction: column;
  cursor: pointer; transition: transform 0.2s, box-shadow 0.2s;
}
.post-card:hover { transform: translateY(-3px); box-shadow: 0 12px 40px rgba(0,0,0,0.4); }
.post-img { width: 100%; height: 180px; object-fit: cover; display: block; }
.post-body { padding: 20px; display: flex; flex-direction: column; gap: 10px; flex: 1; }
.post-title { font-family: 'Syne', sans-serif; font-size: 17px; font-weight: 600; color: var(--text); line-height: 1.3; margin: 0; }
.post-desc {
  font-size: 14px; color: var(--muted); line-height: 1.55; margin: 0;
  display: -webkit-box; -webkit-line-clamp: 3; -webkit-box-orient: vertical; overflow: hidden;
}
.post-desc :deep(p) { margin: 0; }
.post-desc :deep(h1), .post-desc :deep(h2), .post-desc :deep(h3) { font-size: 14px; font-weight: 600; margin: 0; }
.post-desc :deep(code) { background: rgba(255,255,255,0.08); border-radius: 4px; padding: 1px 4px; font-size: 12px; }
.post-meta { display: flex; justify-content: space-between; align-items: center; margin-top: auto; padding-top: 12px; border-top: 1px solid var(--border); }
.post-date { font-size: 12px; color: var(--muted); }
.post-likes { font-size: 13px; color: var(--accent); font-weight: 500; }

/* Modal overlay */
.modal-overlay {
  position: fixed; inset: 0; z-index: 100;
  background: rgba(0,0,0,0.75); backdrop-filter: blur(4px);
  display: flex; align-items: center; justify-content: center;
  padding: 24px 16px;
}

.modal {
  position: relative; background: var(--panel); border: 1px solid var(--border);
  border-radius: 20px; width: 100%; max-width: 680px;
  max-height: 90vh; overflow-y: auto;
  display: flex; flex-direction: column;
}

.modal-close {
  position: sticky; top: 16px; left: 100%;
  margin: 16px 16px 0 auto;
  width: 36px; height: 36px; border-radius: 50%;
  background: rgba(255,255,255,0.08); border: 1px solid var(--border);
  color: var(--text); font-size: 14px; cursor: pointer;
  display: flex; align-items: center; justify-content: center;
  flex-shrink: 0;
  transition: background 0.2s;
  z-index: 1;
}
.modal-close:hover { background: rgba(255,255,255,0.15); }

.modal-img { width: 100%; max-height: 280px; object-fit: cover; display: block; }

.modal-body { padding: 28px 32px 36px; display: flex; flex-direction: column; gap: 16px; }

.modal-title { font-family: 'Syne', sans-serif; font-size: 26px; font-weight: 700; margin: 0; line-height: 1.2; }
.modal-date { font-size: 12px; color: var(--muted); }

/* Full markdown render in modal */
.modal-content { font-size: 15px; line-height: 1.7; color: var(--text); }
.modal-content :deep(h1), .modal-content :deep(h2), .modal-content :deep(h3) { font-family: 'Syne', sans-serif; color: var(--text); margin: 20px 0 8px; }
.modal-content :deep(h1) { font-size: 22px; }
.modal-content :deep(h2) { font-size: 18px; }
.modal-content :deep(h3) { font-size: 15px; }
.modal-content :deep(p) { margin: 0 0 12px; }
.modal-content :deep(ul), .modal-content :deep(ol) { padding-left: 20px; margin: 0 0 12px; }
.modal-content :deep(li) { margin-bottom: 4px; }
.modal-content :deep(code) { background: rgba(255,255,255,0.08); border-radius: 4px; padding: 2px 6px; font-size: 13px; font-family: ui-monospace, monospace; }
.modal-content :deep(pre) { background: rgba(255,255,255,0.06); border-radius: 8px; padding: 14px 16px; overflow-x: auto; margin: 0 0 12px; }
.modal-content :deep(pre code) { background: none; padding: 0; }
.modal-content :deep(blockquote) { border-left: 3px solid var(--accent); padding-left: 12px; color: var(--muted); margin: 0 0 12px; }
.modal-content :deep(strong) { color: var(--text); }
.modal-content :deep(a) { color: var(--accent); }
.modal-content :deep(hr) { border-color: var(--border); margin: 16px 0; }

/* Like */
.like-row { display: flex; align-items: center; gap: 12px; padding-top: 4px; }
.btn-like {
  padding: 8px 20px; border-radius: 999px; font-size: 15px; font-weight: 600;
  border: 1px solid var(--border); background: transparent; color: var(--muted);
  cursor: pointer; transition: all 0.2s;
}
.btn-like:hover { border-color: var(--accent); color: var(--accent); }
.btn-like.liked { background: rgba(255,90,30,0.12); border-color: var(--accent); color: var(--accent); }
.btn-like:disabled { opacity: 0.5; cursor: not-allowed; }

/* Comments */
.comments-section { display: flex; flex-direction: column; gap: 14px; border-top: 1px solid var(--border); padding-top: 20px; }
.comments-title { font-family: 'Syne', sans-serif; font-size: 16px; font-weight: 600; margin: 0; }
.comments-list { display: flex; flex-direction: column; gap: 12px; }
.comment { background: rgba(255,255,255,0.03); border: 1px solid var(--border); border-radius: 12px; padding: 14px 16px; }
.comment-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 6px; }
.comment-author { font-size: 13px; font-weight: 600; color: var(--accent); }
.comment-date { font-size: 11px; color: var(--muted); }
.comment-text { font-size: 14px; color: var(--text); line-height: 1.55; }
.comment-text :deep(p) { margin: 0; }
.comment-text :deep(code) { background: rgba(255,255,255,0.08); border-radius: 4px; padding: 1px 4px; font-size: 12px; font-family: ui-monospace, monospace; }

/* New comment form */
.comment-form { display: flex; flex-direction: column; gap: 8px; }
.comment-form textarea {
  width: 100%; padding: 12px 14px;
  background: rgba(255,255,255,0.04); border: 1px solid var(--border);
  border-radius: 10px; color: var(--text); font-family: 'DM Sans', sans-serif;
  font-size: 14px; resize: vertical; outline: none;
  transition: border-color 0.2s;
}
.comment-form textarea::placeholder { color: var(--muted); opacity: 0.6; }
.comment-form textarea:focus { border-color: var(--accent); }

.btn-comment {
  align-self: flex-end; padding: 10px 24px;
  background: var(--accent); color: #fff;
  font-family: 'Syne', sans-serif; font-size: 14px; font-weight: 600;
  border: none; border-radius: 999px; cursor: pointer;
  display: inline-flex; align-items: center; justify-content: center; min-width: 80px;
  transition: background 0.2s, transform 0.15s;
}
.btn-comment:hover:not(:disabled) { background: #ff6e38; transform: translateY(-1px); }
.btn-comment:disabled { opacity: 0.5; cursor: not-allowed; }

.server-error { font-size: 13px; color: #ff4d4d; margin: 0; }

.spinner {
  width: 16px; height: 16px;
  border: 2px solid rgba(255,255,255,0.3); border-top-color: #fff;
  border-radius: 50%; animation: spin 0.7s linear infinite;
}
@keyframes spin { to { transform: rotate(360deg); } }
</style>
