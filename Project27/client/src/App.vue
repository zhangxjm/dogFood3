<template>
  <router-view />
</template>

<script setup>
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body, #app {
  height: 100%;
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB',
    'Microsoft YaHei', '微软雅黑', Arial, sans-serif;
}

.el-table {
  margin-top: 16px;
}

.el-pagination {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}

.search-form {
  padding: 16px;
  background: #f5f7fa;
  border-radius: 4px;
  margin-bottom: 16px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.card-container {
  padding: 20px;
  background: #fff;
  border-radius: 4px;
}

.status-tag {
  min-width: 70px;
  text-align: center;
}
</style>
