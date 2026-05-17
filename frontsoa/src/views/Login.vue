<template>
  <div class="login-wrapper">
    <div class="login-card">
      <div class="brand">
        <h1>Dobrodošli</h1>
        <p class="subtitle">Prijavite se kako biste nastavili u aplikaciju</p>
      </div>

      <div class="form">
        <div class="field" :class="{ error: errors.username }">
          <label for="username">Korisničko ime</label>
          <input
            id="username"
            v-model="form.username"
            type="text"
            placeholder="Unesite Vaše korisničko ime"
            autocomplete="username"
            @keyup.enter="login"
          />
          <span v-if="errors.username" class="error-msg">{{ errors.username }}</span>
        </div>

        <div class="field" :class="{ error: errors.password }">
          <label for="password">Lozinka</label>
          <div class="input-wrap">
            <input
              id="password"
              v-model="form.password"
              :type="showPassword ? 'text' : 'password'"
              placeholder="Unesite Vašu lozinku"
              autocomplete="current-password"
              @keyup.enter="login"
            />
            <button
              class="toggle-pw"
              type="button"
              @click="showPassword = !showPassword"
              :aria-label="showPassword ? 'Sakrij lozinku' : 'Prikaži lozinku'"
              :title="showPassword ? 'Sakrij lozinku' : 'Prikaži lozinku'"
              tabindex="-1"
            >
              <svg
                v-if="!showPassword"
                viewBox="-2 -2 28 28"
                fill="none"
                stroke="currentColor"
                stroke-width="1.6"
                stroke-linecap="round"
                stroke-linejoin="round"
                aria-hidden="true"
              >
                <path d="M2 12s3.5-6 10-6 10 6 10 6-3.5 6-10 6-10-6-10-6Z" />
                <circle cx="12" cy="12" r="3.2" />
              </svg>
              <svg
                v-else
                viewBox="-2 -2 28 28"
                fill="none"
                stroke="currentColor"
                stroke-width="1.6"
                stroke-linecap="round"
                stroke-linejoin="round"
                aria-hidden="true"
              >
                <path d="M4 4 20 20" />
                <path d="M9.4 9.1a3.5 3.5 0 0 0 4.8 4.8" />
                <path d="M5 7.5C3.2 9.2 2 12 2 12s3.5 6 10 6c2.1 0 3.9-.5 5.4-1.3" />
                <path d="M14.6 6.6A9.8 9.8 0 0 0 12 6c-2.1 0-3.9.5-5.4 1.3" />
              </svg>
            </button>
          </div>
          <span v-if="errors.password" class="error-msg">{{ errors.password }}</span>
        </div>

        <p v-if="serverError" class="server-error">{{ serverError }}</p>

        <button class="btn-login" @click="login" :disabled="loading">
          <span v-if="!loading">Prijava</span>
          <span v-else class="spinner"></span>
        </button>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'LoginPage',

  data() {
    return {
      form: {
        username: '',
        password: '',
      },
      errors: {},
      serverError: '',
      loading: false,
      showPassword: false,
    };
  },

  methods: {
    validate() {
      this.errors = {};
      if (!this.form.username.trim()) {
        this.errors.username = 'Username is required.';
      }
      if (!this.form.password) {
        this.errors.password = 'Password is required.';
      }
      return Object.keys(this.errors).length === 0;
    },

    async login() {
      this.serverError = '';
      if (!this.validate()) return;

      this.loading = true;
      try {
        const baseUrl = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8078'
        const response = await fetch(`${baseUrl}/auth-service/api/login`, {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
          },
          body: JSON.stringify({
            username: this.form.username,
            password: this.form.password,
          }),
        });

        if (!response.ok) {
          const data = await response.json().catch(() => ({}));
          this.serverError = data.message || `Login failed (${response.status}).`;
          return;
        }

        const data = await response.json();

        // Support both { token: '...' } and { access_token: '...' } shapes
        const token = data.token || data.access_token || data.bearerToken;
        if (token) {
          sessionStorage.setItem('bearer_token', token);
        }

        // Emit event so parent / router can react
        this.$emit('login-success', token);

        this.$router.push('/');

      } catch (err) {
        this.serverError = 'Network error — is the server running?';
      } finally {
        this.loading = false;
      }
    },
  },
};
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Syne:wght@400;600;700&family=DM+Sans:wght@300;400;500&display=swap');

* {
  box-sizing: border-box;
  margin: 0;
  padding: 0;
}

.login-wrapper {
  min-height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 32px 16px;
  background: #0d0d0d;
  background-image:
    radial-gradient(ellipse 60% 50% at 70% 20%, rgba(255, 90, 30, 0.12) 0%, transparent 70%),
    radial-gradient(ellipse 40% 60% at 20% 80%, rgba(255, 200, 50, 0.07) 0%, transparent 70%);
  font-family: 'DM Sans', sans-serif;
}

.login-card {
  width: 100%;
  max-width: 420px;
  padding: 48px 44px;
  background: #141414;
  border: 1px solid rgba(255, 255, 255, 0.07);
  border-radius: 20px;
  box-shadow: 0 32px 80px rgba(0, 0, 0, 0.6);
}

/* Brand */
.brand {
  margin-bottom: 36px;
}

.brand h1 {
  font-family: 'Syne', sans-serif;
  font-size: 28px;
  font-weight: 700;
  color: #f5f5f5;
  letter-spacing: -0.5px;
  margin-bottom: 6px;
}

.subtitle {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.35);
  font-weight: 300;
}

/* Fields */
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
  color: rgba(255, 255, 255, 0.45);
}

input {
  width: 100%;
  padding: 13px 16px;
  background: rgba(255, 255, 255, 0.04);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 10px;
  color: #f0f0f0;
  font-family: 'DM Sans', sans-serif;
  font-size: 15px;
  outline: none;
  transition: border-color 0.2s, background 0.2s;
}

input::placeholder {
  color: rgba(255, 255, 255, 0.2);
}

input:focus {
  border-color: #ff5a1e;
  background: rgba(255, 90, 30, 0.05);
}

.field.error input {
  border-color: #ff4d4d;
}

.field.error .input-wrap {
  border-color: #ff4d4d;
}

.error-msg {
  font-size: 12px;
  color: #ff4d4d;
}

/* Password toggle */
.input-wrap {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 0 6px 0 10px;
  background: rgba(255, 255, 255, 0.04);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 10px;
  transition: border-color 0.2s, background 0.2s;
}

.input-wrap input {
  flex: 1;
  background: transparent;
  border: none;
  padding: 13px 8px;
}

.input-wrap input:focus {
  background: transparent;
}

.input-wrap:focus-within {
  border-color: #ff5a1e;
  background: rgba(255, 90, 30, 0.05);
}

.toggle-pw {
  position: static;
  background: none;
  border: none;
  cursor: pointer;
  font-size: 16px;
  line-height: 1;
  padding: 6px;
  width: 34px;
  height: 34px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: visible;
  opacity: 0.5;
  transition: opacity 0.15s;
}

.toggle-pw svg {
  width: 20px;
  height: 20px;
  display: block;
  overflow: visible;
}

.toggle-pw:hover {
  opacity: 1;
}

/* Server error */
.server-error {
  font-size: 13px;
  color: #ff4d4d;
  background: rgba(255, 77, 77, 0.1);
  border: 1px solid rgba(255, 77, 77, 0.25);
  border-radius: 8px;
  padding: 10px 14px;
}

/* Button */
.btn-login {
  margin-top: 4px;
  width: 100%;
  padding: 14px;
  background: #ff5a1e;
  color: #fff;
  font-family: 'Syne', sans-serif;
  font-size: 15px;
  font-weight: 600;
  letter-spacing: 0.03em;
  border: none;
  border-radius: 10px;
  cursor: pointer;
  transition: background 0.2s, transform 0.1s, box-shadow 0.2s;
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 48px;
}

.btn-login:hover:not(:disabled) {
  background: #ff6e38;
  box-shadow: 0 6px 24px rgba(255, 90, 30, 0.35);
  transform: translateY(-1px);
}

.btn-login:active:not(:disabled) {
  transform: translateY(0);
}

.btn-login:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

/* Spinner */
.spinner {
  width: 18px;
  height: 18px;
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-top-color: #fff;
  border-radius: 50%;
  animation: spin 0.7s linear infinite;
  display: inline-block;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}
</style>