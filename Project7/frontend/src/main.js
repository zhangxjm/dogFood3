import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'
import {
  HomeFilled,
  Collection,
  User,
  Calendar,
  Money,
  ChatDotRound,
  UserFilled,
  Document,
  OfficeBuilding
} from '@element-plus/icons-vue'

import App from './App.vue'
import router from './router'
import './styles/index.scss'

const app = createApp(App)

app.component('HomeFilled', HomeFilled)
app.component('Collection', Collection)
app.component('User', User)
app.component('Calendar', Calendar)
app.component('Money', Money)
app.component('ChatDotRound', ChatDotRound)
app.component('UserFilled', UserFilled)
app.component('Document', Document)
app.component('OfficeBuilding', OfficeBuilding)

app.use(createPinia())
app.use(router)
app.use(ElementPlus, { locale: zhCn })

app.mount('#app')
