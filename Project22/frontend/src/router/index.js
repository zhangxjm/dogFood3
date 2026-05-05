import { createRouter, createWebHistory } from 'vue-router'
import Home from '../views/Home.vue'
import News from '../views/News.vue'
import NewsDetail from '../views/NewsDetail.vue'
import Works from '../views/Works.vue'
import WorkDetail from '../views/WorkDetail.vue'
import Publish from '../views/Publish.vue'
import UserProfile from '../views/UserProfile.vue'
import MyWorks from '../views/MyWorks.vue'
import Favorites from '../views/Favorites.vue'
import AdminReview from '../views/AdminReview.vue'
import Categories from '../views/Categories.vue'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: Home
  },
  {
    path: '/news',
    name: 'News',
    component: News
  },
  {
    path: '/news/:id',
    name: 'NewsDetail',
    component: NewsDetail
  },
  {
    path: '/works/:type',
    name: 'Works',
    component: Works
  },
  {
    path: '/work/:id',
    name: 'WorkDetail',
    component: WorkDetail
  },
  {
    path: '/publish',
    name: 'Publish',
    component: Publish
  },
  {
    path: '/user/:id',
    name: 'UserProfile',
    component: UserProfile
  },
  {
    path: '/my-works',
    name: 'MyWorks',
    component: MyWorks
  },
  {
    path: '/favorites',
    name: 'Favorites',
    component: Favorites
  },
  {
    path: '/admin/review',
    name: 'AdminReview',
    component: AdminReview
  },
  {
    path: '/admin/categories',
    name: 'Categories',
    component: Categories
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
