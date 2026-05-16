//导入
import { createApp } from 'vue'
import './style.css'

import App from './App.vue'//导入应用组件
import router from './router/index'//导入路由
createApp(App).use(router).mount('#app')//使用路由并