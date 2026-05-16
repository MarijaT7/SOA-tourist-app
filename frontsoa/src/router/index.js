import { createRouter, createWebHistory } from 'vue-router'

import Home from '../views/Home.vue'
import Login from '../views/Login.vue'
import Register from '../views/Register.vue'
import Profile from '../views/Profile.vue'
import Users from '../views/Users.vue'

const isAuthenticated = false // ZA SAD statički

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', component: Home },
    { path: '/login', component: Login },
    { path: '/register', component: Register },
    { 
      path: '/profile', 
      component: Profile,
      beforeEnter: () => {
        if (!isAuthenticated) return '/login'
      }
    },
    { 
      path: '/users', 
      component: Users,
      beforeEnter: () => {
        if (!isAuthenticated) return '/login'
      }
    }
  ]
})

export default router