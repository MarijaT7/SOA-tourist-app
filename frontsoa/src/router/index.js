import { createRouter, createWebHistory } from 'vue-router'

import Home from '../views/Home.vue'
import Login from '../views/Login.vue'
import Register from '../views/Register.vue'
import Profile from '../views/Profile.vue'
import Users from '../views/Users.vue'
import Tours from '../views/Tours.vue'
import PurchasedTours from '../views/PurchasedTours.vue'
import PublishedToursBrowse from '../views/PublishedToursBrowse.vue'
import { isAdmin, isGuide, isLoggedIn, isTourist } from '../utils/auth'
import TourExecution from '../views/TourExecution.vue'
import AdminUsers from '../views/AdminUsers.vue'
import CreateBlog from '../views/CreateBlog.vue'
import ShoppingCart from '../views/ShoppingCart.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', component: Home },
    { path: '/login', component: Login, meta: { guestOnly: true } },
    { path: '/register', component: Register, meta: { guestOnly: true } },
    {
      path: '/profile',
      component: Profile,
      meta: { requiresAuth: true },
    },
    {
      path: '/users',
      component: Users,
      meta: { requiresAuth: true },
    },
    {
      path: '/tours',
      component: Tours,
      meta: { requiresAuth: true, requiresGuide: true },
    },
    {
      path: '/browse-tours',
      component: PublishedToursBrowse,
      meta: { requiresAuth: true, requiresTourist: true },
    },
    {
      path: '/purchased-tours',
      component: PurchasedTours,
      meta: { requiresAuth: true, requiresTourist: true },
    },
    {
      path: '/tour-execution/:tourId',
      component: TourExecution,
      meta: { requiresAuth: true, requiresTourist: true },
    },
    {
      path: '/admin/users',
      component: AdminUsers,
      meta: { requiresAuth: true, requiresAdmin: true },
    },
    {
      path: '/blog/create',
      component: CreateBlog,
      meta: { requiresAuth: true },
    },
    {
    path: '/shopping-cart',
    component: ShoppingCart,
    meta: { requiresAuth: true }
  }
  ],
})

router.beforeEach((to) => {
  if (to.meta?.guestOnly && isLoggedIn()) {
    return '/profile'
  }

  if (to.meta?.requiresGuide) {
    if (!isLoggedIn()) return '/login'
    if (!isGuide()) return '/'
  }

  if (to.meta?.requiresTourist) {
    if (!isLoggedIn()) return '/login'
    if (!isTourist()) return '/'
  }

  if (to.meta?.requiresAdmin) {
    if (!isLoggedIn()) return '/login'
    if (!isAdmin()) return '/'
  }

  if (to.meta?.requiresAuth && !isLoggedIn()) {
    return '/login'
  }
})

export default router