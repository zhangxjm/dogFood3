<template>
  <router-view />
</template>

<script setup lang="ts">
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body, #app {
  height: 100%;
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', Arial, sans-serif;
}

.kindergarten-bg {
  background: linear-gradient(135deg, #ffeaa7 0%, #fdcb6e 50%, #f8c291 100%);
}

.kindergarten-card {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 20px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.1);
}

.kindergarten-btn {
  background: linear-gradient(135deg, #74b9ff, #0984e3);
  border: none;
  border-radius: 25px;
  color: white;
  font-weight: 500;
}

.kindergarten-btn:hover {
  background: linear-gradient(135deg, #0984e3, #74b9ff);
}

.kindergarten-header {
  background: linear-gradient(135deg, #a29bfe, #6c5ce7);
}

.kindergarten-sidebar {
  background: linear-gradient(180deg, #dfe6e9 0%, #b2bec3 100%);
}
</style>