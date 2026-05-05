<template>
  <div id="app">
    <el-config-provider :locale="zhCn">
      <router-view />
    </el-config-provider>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'

const userStore = useUserStore()

onMounted(() => {
  userStore.init()
})
</script>

<style>
#app {
  min-height: 100vh;
}
</style>
