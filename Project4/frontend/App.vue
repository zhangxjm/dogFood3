<script>
import { onLaunch, onShow, onHide } from '@dcloudio/uni-app'

export default {
    onLaunch: function() {
        console.log('App Launch')
        // 检查登录状态
        const token = uni.getStorageSync('token')
        if (token) {
            console.log('已登录')
        }
    },
    onShow: function() {
        console.log('App Show')
    },
    onHide: function() {
        console.log('App Hide')
    }
}
</script>

<style>
/* 全局样式 */
page {
    background-color: #F5F5F5;
    font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', 'Helvetica Neue', Helvetica, Arial, sans-serif;
    font-size: 28rpx;
    color: #333333;
}

/* 容器 */
.container {
    padding: 20rpx;
}

/* 卡片 */
.card {
    background-color: #FFFFFF;
    border-radius: 16rpx;
    padding: 24rpx;
    margin-bottom: 20rpx;
    box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.05);
}

/* 按钮样式 */
.btn-primary {
    background-color: #4CAF50;
    color: #FFFFFF;
    border-radius: 8rpx;
    padding: 20rpx 40rpx;
    font-size: 28rpx;
    border: none;
}

.btn-primary:active {
    background-color: #43A047;
}

.btn-outline {
    background-color: #FFFFFF;
    color: #4CAF50;
    border: 2rpx solid #4CAF50;
    border-radius: 8rpx;
    padding: 18rpx 38rpx;
    font-size: 28rpx;
}

.btn-danger {
    background-color: #F44336;
    color: #FFFFFF;
    border-radius: 8rpx;
    padding: 20rpx 40rpx;
    font-size: 28rpx;
    border: none;
}

.btn-disabled {
    background-color: #CCCCCC;
    color: #FFFFFF;
}

/* 文本样式 */
.text-primary {
    color: #4CAF50;
}

.text-secondary {
    color: #666666;
}

.text-muted {
    color: #999999;
}

.text-danger {
    color: #F44336;
}

.text-success {
    color: #4CAF50;
}

.text-warning {
    color: #FF9800;
}

.text-center {
    text-align: center;
}

.text-right {
    text-align: right;
}

/* 字体大小 */
.fs-24 {
    font-size: 24rpx;
}

.fs-28 {
    font-size: 28rpx;
}

.fs-32 {
    font-size: 32rpx;
}

.fs-36 {
    font-size: 36rpx;
}

.fs-40 {
    font-size: 40rpx;
}

/* 字体粗细 */
.fw-bold {
    font-weight: bold;
}

/* 间距 */
.mt-10 {
    margin-top: 10rpx;
}

.mt-20 {
    margin-top: 20rpx;
}

.mt-30 {
    margin-top: 30rpx;
}

.mb-10 {
    margin-bottom: 10rpx;
}

.mb-20 {
    margin-bottom: 20rpx;
}

.mb-30 {
    margin-bottom: 30rpx;
}

.ml-10 {
    margin-left: 10rpx;
}

.mr-10 {
    margin-right: 10rpx;
}

.p-10 {
    padding: 10rpx;
}

.p-20 {
    padding: 20rpx;
}

/* 弹性布局 */
.flex {
    display: flex;
}

.flex-column {
    flex-direction: column;
}

.flex-wrap {
    flex-wrap: wrap;
}

.justify-center {
    justify-content: center;
}

.justify-between {
    justify-content: space-between;
}

.justify-around {
    justify-content: space-around;
}

.align-center {
    align-items: center;
}

.flex-1 {
    flex: 1;
}

/* 分割线 */
.divider {
    height: 1rpx;
    background-color: #EEEEEE;
    margin: 20rpx 0;
}

/* 图片 */
.avatar {
    width: 80rpx;
    height: 80rpx;
    border-radius: 50%;
    background-color: #E0E0E0;
}

.avatar-sm {
    width: 60rpx;
    height: 60rpx;
    border-radius: 50%;
}

.avatar-lg {
    width: 120rpx;
    height: 120rpx;
    border-radius: 50%;
}

/* 标签 */
.tag {
    display: inline-block;
    padding: 4rpx 12rpx;
    border-radius: 4rpx;
    font-size: 24rpx;
}

.tag-primary {
    background-color: rgba(76, 175, 80, 0.1);
    color: #4CAF50;
}

.tag-warning {
    background-color: rgba(255, 152, 0, 0.1);
    color: #FF9800;
}

.tag-danger {
    background-color: rgba(244, 67, 54, 0.1);
    color: #F44336;
}

.tag-info {
    background-color: rgba(33, 150, 243, 0.1);
    color: #2196F3;
}

/* 输入框 */
.input-group {
    margin-bottom: 20rpx;
}

.input-group label {
    display: block;
    margin-bottom: 10rpx;
    color: #666666;
    font-size: 26rpx;
}

.input-group input,
.input-group textarea {
    width: 100%;
    padding: 20rpx;
    border: 2rpx solid #E0E0E0;
    border-radius: 8rpx;
    font-size: 28rpx;
    box-sizing: border-box;
}

.input-group input:focus,
.input-group textarea:focus {
    border-color: #4CAF50;
}

/* 空状态 */
.empty-state {
    padding: 100rpx 40rpx;
    text-align: center;
}

.empty-state .empty-icon {
    font-size: 100rpx;
    color: #CCCCCC;
    margin-bottom: 20rpx;
}

.empty-state .empty-text {
    color: #999999;
    font-size: 28rpx;
}

/* 加载中 */
.loading-container {
    display: flex;
    justify-content: center;
    align-items: center;
    padding: 40rpx;
}

/* Toast 样式 */
.toast {
    position: fixed;
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%);
    background-color: rgba(0, 0, 0, 0.7);
    color: #FFFFFF;
    padding: 20rpx 40rpx;
    border-radius: 8rpx;
    font-size: 28rpx;
    z-index: 9999;
}
</style>
