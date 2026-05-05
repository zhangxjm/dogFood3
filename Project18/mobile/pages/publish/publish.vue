<template>
  <view class="page">
    <view class="header" :style="{ paddingTop: statusBarHeight + 'px' }">
      <view class="back-btn" @tap="goBack">
        <text class="back-icon">←</text>
      </view>
      <view class="header-title">发布商品</view>
      <view class="publish-btn" @tap="handlePublish">
        <text class="publish-text">发布</text>
      </view>
    </view>

    <scroll-view scroll-y class="content">
      <view class="form-section">
        <view class="section-header">
          <text class="section-title">商品图片</text>
          <text class="section-tip">最多上传9张，第一张为主图</text>
        </view>
        <view class="image-grid">
          <view 
            v-for="(img, index) in form.images" 
            :key="index" 
            class="image-item"
          >
            <image class="product-image" :src="img" mode="aspectFill" />
            <view class="delete-btn" @tap="deleteImage(index)">
              <text class="delete-icon">×</text>
            </view>
          </view>
          <view 
            v-if="form.images.length < 9" 
            class="image-add" 
            @tap="chooseImage"
          >
            <text class="add-icon">+</text>
            <text class="add-text">添加图片</text>
          </view>
        </view>
      </view>

      <view class="form-section">
        <view class="section-header">
          <text class="section-title">基本信息</text>
        </view>
        
        <view class="form-item">
          <view class="form-label">
            <text class="required">*</text>
            <text class="label-text">商品标题</text>
          </view>
          <input 
            class="form-input" 
            v-model="form.title" 
            placeholder="请输入商品标题（最多50字）"
            maxlength="50"
          />
          <text class="word-count">{{ form.title.length }}/50</text>
        </view>

        <view class="form-item">
          <view class="form-label">
            <text class="required">*</text>
            <text class="label-text">商品分类</text>
          </view>
          <picker 
            :value="categoryIndex" 
            :range="categoryNames" 
            @change="onCategoryChange"
          >
            <view class="picker-input">
              <text class="picker-text" :class="{ 'text-gray': !form.category_id }">
                {{ selectedCategoryName || '请选择分类' }}
              </text>
              <text class="picker-arrow">▼</text>
            </view>
          </picker>
        </view>

        <view class="form-item">
          <view class="form-label">
            <text class="required">*</text>
            <text class="label-text">售价</text>
          </view>
          <view class="price-input-wrapper">
            <text class="price-prefix">¥</text>
            <input 
              class="price-input" 
              v-model="form.price" 
              placeholder="请输入售价"
              type="digit"
            />
          </view>
        </view>

        <view class="form-item">
          <view class="form-label">
            <text class="label-text">原价</text>
          </view>
          <view class="price-input-wrapper">
            <text class="price-prefix">¥</text>
            <input 
              class="price-input" 
              v-model="form.original_price" 
              placeholder="请输入原价（选填）"
              type="digit"
            />
          </view>
        </view>

        <view class="form-item">
          <view class="form-label">
            <text class="label-text">品牌型号</text>
          </view>
          <view class="brand-inputs">
            <input 
              class="brand-input" 
              v-model="form.brand" 
              placeholder="品牌（选填）"
            />
            <input 
              class="brand-input" 
              v-model="form.model" 
              placeholder="型号（选填）"
            />
          </view>
        </view>

        <view class="form-item">
          <view class="form-label">
            <text class="label-text">成色</text>
          </view>
          <view class="condition-options">
            <view 
              v-for="(item, index) in conditionOptions" 
              :key="index"
              class="condition-item"
              :class="{ 'active': form.condition === item.value }"
              @tap="selectCondition(item.value)"
            >
              <text class="condition-text">{{ item.label }}</text>
            </view>
          </view>
        </view>

        <view class="form-item">
          <view class="form-label">
            <text class="label-text">所在城市</text>
          </view>
          <picker :value="cityIndex" :range="cities" @change="onCityChange">
            <view class="picker-input">
              <text class="picker-text">{{ form.city || '请选择城市' }}</text>
              <text class="picker-arrow">▼</text>
            </view>
          </picker>
        </view>

        <view class="form-item">
          <view class="form-label">
            <text class="label-text">商品描述</text>
          </view>
          <textarea 
            class="form-textarea" 
            v-model="form.description" 
            placeholder="请详细描述商品的使用情况、配置、是否有配件等信息（选填）"
            maxlength="500"
          />
          <text class="word-count">{{ form.description.length }}/500</text>
        </view>
      </view>

      <view class="tips-section">
        <view class="tips-header">
          <text class="tips-icon">📌</text>
          <text class="tips-title">发布须知</text>
        </view>
        <view class="tips-list">
          <text class="tips-item">• 请确保商品图片清晰、真实</text>
          <text class="tips-item">• 请如实描述商品状况</text>
          <text class="tips-item">• 禁止发布违禁物品</text>
          <text class="tips-item">• 商品发布后需审核才能上架</text>
        </view>
      </view>

      <view class="bottom-space"></view>
    </scroll-view>
  </view>
</template>

<script>
import { onLoad, onShow } from '@dcloudio/uni-app'
import { ref, computed } from 'vue'
import { useStore } from 'vuex'
import { product, category, upload } from '@/api'

export default {
  setup() {
    const store = useStore()
    const isLoggedIn = computed(() => store.getters.isLoggedIn)
    
    const statusBarHeight = ref(0)
    const loading = ref(false)
    
    const form = ref({
      title: '',
      category_id: null,
      price: '',
      original_price: '',
      brand: '',
      model: '',
      condition: '95_new',
      city: '北京',
      description: '',
      images: []
    })

    const categories = ref([])
    const categoryIndex = ref(0)
    const selectedCategoryName = ref('')
    
    const cityIndex = ref(0)
    const cities = ref(['北京', '上海', '广州', '深圳', '杭州', '成都', '武汉', '南京', '重庆', '西安'])

    const conditionOptions = [
      { label: '全新', value: 'brand_new' },
      { label: '99新', value: '99_new' },
      { label: '95新', value: '95_new' },
      { label: '90新', value: '90_new' },
      { label: '85新', value: '85_new' },
      { label: '8成新及以下', value: '80_new' }
    ]

    const categoryNames = computed(() => categories.value.map(c => c.name))

    const goBack = () => {
      uni.navigateBack()
    }

    const loadCategories = async () => {
      try {
        const res = await category.getList({ parent_only: true })
        categories.value = res.categories || []
      } catch (e) {
        console.error('加载分类失败', e)
      }
    }

    const onCategoryChange = (e) => {
      categoryIndex.value = e.detail.value
      const selected = categories.value[e.detail.value]
      form.value.category_id = selected.id
      selectedCategoryName.value = selected.name
    }

    const onCityChange = (e) => {
      cityIndex.value = e.detail.value
      form.value.city = cities.value[e.detail.value]
    }

    const selectCondition = (value) => {
      form.value.condition = value
    }

    const chooseImage = () => {
      const remaining = 9 - form.value.images.length
      if (remaining <= 0) {
        uni.showToast({ title: '最多上传9张图片', icon: 'none' })
        return
      }
      
      uni.chooseImage({
        count: remaining,
        sizeType: ['compressed'],
        sourceType: ['album', 'camera'],
        success: async (res) => {
          uni.showLoading({ title: '上传中...' })
          
          try {
            const uploadPromises = res.tempFilePaths.map(filePath => 
              upload.image(filePath)
            )
            
            const results = await Promise.all(uploadPromises)
            
            results.forEach(result => {
              if (result.url) {
                form.value.images.push(result.url)
              }
            })
            
            uni.hideLoading()
          } catch (e) {
            uni.hideLoading()
            console.error('上传图片失败', e)
            uni.showToast({ title: '上传失败', icon: 'none' })
          }
        }
      })
    }

    const deleteImage = (index) => {
      uni.showModal({
        title: '提示',
        content: '确定删除这张图片吗？',
        success: (res) => {
          if (res.confirm) {
            form.value.images.splice(index, 1)
          }
        }
      })
    }

    const validateForm = () => {
      if (!isLoggedIn.value) {
        uni.navigateTo({ url: '/pages/user/login' })
        return false
      }
      if (form.value.images.length === 0) {
        uni.showToast({ title: '请至少上传一张图片', icon: 'none' })
        return false
      }
      if (!form.value.title.trim()) {
        uni.showToast({ title: '请输入商品标题', icon: 'none' })
        return false
      }
      if (!form.value.category_id) {
        uni.showToast({ title: '请选择商品分类', icon: 'none' })
        return false
      }
      if (!form.value.price || parseFloat(form.value.price) <= 0) {
        uni.showToast({ title: '请输入有效的售价', icon: 'none' })
        return false
      }
      return true
    }

    const handlePublish = async () => {
      if (!validateForm()) return
      
      loading.value = true
      uni.showLoading({ title: '发布中...' })
      
      try {
        const data = {
          title: form.value.title,
          description: form.value.description,
          price: parseFloat(form.value.price),
          original_price: form.value.original_price ? parseFloat(form.value.original_price) : null,
          category_id: form.value.category_id,
          brand: form.value.brand || null,
          model: form.value.model || null,
          condition: form.value.condition,
          city: form.value.city,
          images: form.value.images,
          cover_image: form.value.images[0] || null
        }
        
        const res = await product.create(data)
        
        uni.hideLoading()
        
        uni.showToast({
          title: '发布成功，等待审核',
          icon: 'success'
        })
        
        setTimeout(() => {
          uni.navigateBack()
        }, 1500)
        
      } catch (e) {
        uni.hideLoading()
        console.error('发布失败', e)
      } finally {
        loading.value = false
      }
    }

    onLoad(() => {
      loadCategories()
      
      uni.getSystemInfo({
        success: (res) => {
          statusBarHeight.value = res.statusBarHeight
        }
      })
    })

    onShow(() => {
      
    })

    return {
      statusBarHeight,
      loading,
      form,
      categories,
      categoryIndex,
      selectedCategoryName,
      categoryNames,
      cityIndex,
      cities,
      conditionOptions,
      goBack,
      onCategoryChange,
      onCityChange,
      selectCondition,
      chooseImage,
      deleteImage,
      handlePublish
    }
  }
}
</script>

<style scoped>
.page {
  min-height: 100vh;
  background-color: #f5f5f5;
  display: flex;
  flex-direction: column;
}

.header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 100;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 88rpx;
  padding: 0 30rpx;
  background-color: #fff;
  border-bottom: 1rpx solid #e0e0e0;
}

.back-btn {
  width: 60rpx;
}

.back-icon {
  font-size: 36rpx;
  color: #333;
}

.header-title {
  font-size: 34rpx;
  font-weight: bold;
  color: #333;
}

.publish-btn {
  width: 100rpx;
  height: 60rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
  border-radius: 30rpx;
}

.publish-text {
  font-size: 26rpx;
  color: #fff;
  font-weight: 500;
}

.content {
  flex: 1;
  margin-top: 88rpx;
}

.form-section {
  background-color: #fff;
  margin-bottom: 20rpx;
  padding: 30rpx;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24rpx;
}

.section-title {
  font-size: 30rpx;
  color: #333;
  font-weight: bold;
}

.section-tip {
  font-size: 24rpx;
  color: #999;
}

.image-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
}

.image-item {
  position: relative;
  width: 200rpx;
  height: 200rpx;
}

.product-image {
  width: 100%;
  height: 100%;
  border-radius: 12rpx;
}

.delete-btn {
  position: absolute;
  top: -16rpx;
  right: -16rpx;
  width: 40rpx;
  height: 40rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: rgba(0, 0, 0, 0.5);
  border-radius: 50%;
}

.delete-icon {
  font-size: 28rpx;
  color: #fff;
  line-height: 1;
}

.image-add {
  width: 200rpx;
  height: 200rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background-color: #fafafa;
  border: 2rpx dashed #ddd;
  border-radius: 12rpx;
}

.add-icon {
  font-size: 60rpx;
  color: #ccc;
  line-height: 1;
}

.add-text {
  font-size: 24rpx;
  color: #999;
  margin-top: 8rpx;
}

.form-item {
  padding: 24rpx 0;
  border-bottom: 1rpx solid #f0f0f0;
}

.form-item:last-child {
  border-bottom: none;
}

.form-label {
  display: flex;
  align-items: center;
  margin-bottom: 16rpx;
}

.required {
  color: #fa5151;
  margin-right: 6rpx;
}

.label-text {
  font-size: 28rpx;
  color: #333;
}

.form-input {
  width: 100%;
  height: 72rpx;
  padding: 0 16rpx;
  font-size: 28rpx;
  color: #333;
  background-color: #fafafa;
  border-radius: 8rpx;
}

.word-count {
  display: block;
  text-align: right;
  font-size: 24rpx;
  color: #999;
  margin-top: 8rpx;
}

.picker-input {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 72rpx;
  padding: 0 16rpx;
  background-color: #fafafa;
  border-radius: 8rpx;
}

.picker-text {
  font-size: 28rpx;
  color: #333;
}

.picker-arrow {
  font-size: 20rpx;
  color: #999;
}

.text-gray {
  color: #999 !important;
}

.price-input-wrapper {
  display: flex;
  align-items: center;
  height: 72rpx;
  padding: 0 16rpx;
  background-color: #fafafa;
  border-radius: 8rpx;
}

.price-prefix {
  font-size: 32rpx;
  color: #fa5151;
  margin-right: 8rpx;
}

.price-input {
  flex: 1;
  height: 100%;
  font-size: 28rpx;
  color: #333;
}

.brand-inputs {
  display: flex;
  gap: 20rpx;
}

.brand-input {
  flex: 1;
  height: 72rpx;
  padding: 0 16rpx;
  font-size: 28rpx;
  color: #333;
  background-color: #fafafa;
  border-radius: 8rpx;
}

.condition-options {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
}

.condition-item {
  padding: 12rpx 24rpx;
  background-color: #fafafa;
  border-radius: 8rpx;
  border: 2rpx solid transparent;
}

.condition-item.active {
  background-color: rgba(255, 107, 53, 0.1);
  border-color: #FF6B35;
}

.condition-text {
  font-size: 26rpx;
  color: #666;
}

.condition-item.active .condition-text {
  color: #FF6B35;
}

.form-textarea {
  width: 100%;
  height: 200rpx;
  padding: 16rpx;
  font-size: 28rpx;
  color: #333;
  background-color: #fafafa;
  border-radius: 8rpx;
  box-sizing: border-box;
}

.tips-section {
  background-color: #fffbe6;
  margin: 20rpx 30rpx;
  padding: 24rpx;
  border-radius: 12rpx;
}

.tips-header {
  display: flex;
  align-items: center;
  margin-bottom: 16rpx;
}

.tips-icon {
  font-size: 28rpx;
  margin-right: 8rpx;
}

.tips-title {
  font-size: 28rpx;
  color: #333;
  font-weight: bold;
}

.tips-list {
  display: flex;
  flex-direction: column;
  gap: 10rpx;
}

.tips-item {
  font-size: 24rpx;
  color: #666;
}

.bottom-space {
  height: 40rpx;
}
</style>
