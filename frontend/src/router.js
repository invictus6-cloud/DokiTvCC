import { createRouter, createWebHistory } from 'vue-router'
import Home from './views/Home.vue'
import Category from './views/Category.vue'
import Search from './views/Search.vue'
import Video from './views/Video.vue'
import Upload from './views/Upload.vue'
import Profile from './views/Profile.vue'

const routes = [
  { path: '/', component: Home },
  { path: '/category', component: Category },
  { path: '/search', component: Search },
  { path: '/video/:id', component: Video },
  { path: '/upload', component: Upload },
  { path: '/profile', component: Profile }
]

export default createRouter({
  history: createWebHistory(),
  routes
})
