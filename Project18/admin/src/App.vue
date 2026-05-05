<template>
  <router-view />
</template>

<script>
export default {
  name: 'App'
}
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB',
    'Microsoft YaHei', Arial, sans-serif;
  background-color: #f5f7fa;
}

#app {
  min-height: 100vh;
}

.el-table {
  .el-table__cell {
    padding: 12px 0;
  }
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

.status-tag {
  &.pending {
    background-color: #ecf5ff;
    color: #409eff;
  }
  
  &.approved {
    background-color: #f0f9eb;
    color: #67c23a;
  }
  
  &.rejected {
    background-color: #fef0f0;
    color: #f56c6c;
  }
  
  &.offline {
    background-color: #f4f4f5;
    color: #909399;
  }
}
</style>
