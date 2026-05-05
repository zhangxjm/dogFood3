<template>
  <el-footer class="footer">
    <div class="footer-content">
      <div class="footer-info">
        <div class="logo">
          <el-icon size="24" color="#409EFF"><Food /></el-icon>
          <span class="logo-text">美食菜谱分享系统</span>
        </div>
        <p class="description">
          分享美食，分享生活。这里汇聚了来自全国各地的美食爱好者，一起探索美食的乐趣。
        </p>
      </div>
      <div class="footer-links">
        <div class="link-group">
          <h4>关于我们</h4>
          <a href="#">项目介绍</a>
          <a href="#">使用指南</a>
          <a href="#">联系我们</a>
        </div>
        <div class="link-group">
          <h4>帮助中心</h4>
          <a href="#">常见问题</a>
          <a href="#">意见反馈</a>
          <a href="#">用户协议</a>
        </div>
        <div class="link-group">
          <h4>关注我们</h4>
          <div class="social-links">
            <el-icon size="24"><ChatDotRound /></el-icon>
            <el-icon size="24"><Microphone /></el-icon>
            <el-icon size="24"><VideoCamera /></el-icon>
          </div>
        </div>
      </div>
    </div>
    <div class="footer-bottom">
      <p>© 2024 美食菜谱分享系统. All Rights Reserved.</p>
    </div>
  </el-footer>
</template>

<script setup>
</script>

<style scoped>
.footer {
  background: #333;
  color: #999;
  padding: 0;
  height: auto !important;
}

.footer-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 40px 20px;
  display: flex;
  justify-content: space-between;
  gap: 40px;
}

.footer-info {
  max-width: 300px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 16px;
}

.logo-text {
  font-size: 18px;
  font-weight: bold;
  color: #fff;
}

.description {
  font-size: 14px;
  line-height: 1.8;
}

.footer-links {
  display: flex;
  gap: 60px;
}

.link-group {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.link-group h4 {
  color: #fff;
  font-size: 16px;
  margin-bottom: 8px;
}

.link-group a {
  color: #999;
  text-decoration: none;
  transition: color 0.3s;
}

.link-group a:hover {
  color: #409EFF;
}

.social-links {
  display: flex;
  gap: 12px;
}

.social-links .el-icon {
  cursor: pointer;
  transition: color 0.3s;
}

.social-links .el-icon:hover {
  color: #409EFF;
}

.footer-bottom {
  border-top: 1px solid #444;
  text-align: center;
  padding: 20px;
  font-size: 12px;
}
</style>
