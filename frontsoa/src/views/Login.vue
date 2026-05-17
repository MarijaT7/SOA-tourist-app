<template>
  <div class="login-wrapper">
    <div class="login-card">
      <div class="brand">
        <h1>Welcome back</h1>
        <p class="subtitle">Sign in to continue</p>
      </div>

      <div class="form">
        <div class="field" :class="{ error: errors.username }">
          <label for="username">Username</label>
          <input
            id="username"
            v-model="form.username"
            type="text"
            placeholder="Enter your username"
            autocomplete="username"
            @keyup.enter="login"
          />
          <span v-if="errors.username" class="error-msg">{{ errors.username }}</span>
        </div>

        <div class="field" :class="{ error: errors.password }">
          <label for="password">Password</label>
          <div class="input-wrap">
            <input
              id="password"
              v-model="form.password"
              :type="showPassword ? 'text' : 'password'"
              placeholder="Enter your password"
              autocomplete="current-password"
              @keyup.enter="login"
            />
            <button class="toggle-pw" type="button" @click="showPassword = !showPassword" tabindex="-1">
              {{ showPassword ? 'Hide' : 'Show' }}
            </button>
          </div>
          <span v-if="errors.password" class="error-msg">{{ errors.password }}</span>
        </div>

        <p v-if="serverError" class="server-error">{{ serverError }}</p>

        <button class="btn-login" @click="login" :disabled="loading">
          <span v-if="!loading">Sign In</span>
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

        // If using Vue Router, uncomment the line below:
        // this.$router.push('/dashboard');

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
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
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

.error-msg {
  font-size: 12px;
  color: #ff4d4d;
}

/* Password toggle */
.input-wrap {
  position: relative;
}

.input-wrap input {
  padding-right: 44px;
}

.toggle-pw {
  position: absolute;
  right: 12px;
  top: 50%;
  transform: translateY(-50%);
  background: none;
  border: none;
  cursor: pointer;
  font-size: 16px;
  line-height: 1;
  padding: 0;
  opacity: 0.5;
  transition: opacity 0.15s;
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
