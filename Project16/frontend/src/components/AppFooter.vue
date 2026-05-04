<template>
  <el-footer class="app-footer">
    <div class="footer-content">
      <div class="footer-info">
        <p class="copyright">© 2024 诗词赏析投稿平台. All rights reserved.</p>
        <p class="links">
          <span>关于我们</span>
          <span class="divider">|</span>
          <span>使用条款</span>
          <span class="divider">|</span>
          <span>隐私政策</span>
        </p>
      </div>
    </div>
  </el-footer>
</template>

<script setup>
</script>

<style lang="scss" scoped>
.app-footer {
  background: #303133;
  color: #909399;
  padding: 20px 0;
  height: auto !important;
  
  .footer-content {
    max-width: 1200px;
    margin: 0 auto;
    text-align: center;
    
    .copyright {
      font-size: 14px;
      margin-bottom: 8px;
    }
    
    .links {
      font-size: 13px;
      
      span {
        cursor: pointer;
        transition: color 0.3s;
        
        &:hover {
          color: #409eff;
        }
      }
      
      .divider {
        margin: 0 10px;
        cursor: default;
        color: #606266;
        
        &:hover {
          color: #606266;
        }
      }
    }
  }
}
</style>
