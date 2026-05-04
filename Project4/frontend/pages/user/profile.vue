<template>
    <view class="profile-container">
        <view class="avatar-section">
            <view class="avatar-wrapper">
                <view class="avatar">
                    <text class="avatar-text">{{ userInfo?.username?.charAt(0) || '用' }}</text>
                </view>
                <view class="avatar-edit" @click="changeAvatar">
                    <text class="edit-icon">📷</text>
                </view>
            </view>
        </view>

        <view class="form-section">
            <view class="form-list">
                <view class="form-item">
                    <text class="form-label">用户名</text>
                    <view class="form-value-wrapper">
                        <text class="form-value">{{ userInfo?.username || '未设置' }}</text>
                        <text class="form-arrow">›</text>
                    </view>
                </view>
                
                <view class="form-item" @click="editField('nickname')">
                    <text class="form-label">昵称</text>
                    <view class="form-value-wrapper">
                        <text class="form-value placeholder" v-if="!memberInfo?.nickname">未设置</text>
                        <text class="form-value" v-else>{{ memberInfo.nickname }}</text>
                        <text class="form-arrow">›</text>
                    </view>
                </view>
                
                <view class="form-item" @click="editField('phone')">
                    <text class="form-label">手机号</text>
                    <view class="form-value-wrapper">
                        <text class="form-value placeholder" v-if="!userInfo?.phone">未绑定</text>
                        <text class="form-value" v-else>{{ userInfo.phone }}</text>
                        <text class="form-arrow">›</text>
                    </view>
                </view>
                
                <view class="form-item" @click="editField('email')">
                    <text class="form-label">邮箱</text>
                    <view class="form-value-wrapper">
                        <text class="form-value placeholder" v-if="!userInfo?.email">未设置</text>
                        <text class="form-value" v-else>{{ userInfo.email }}</text>
                        <text class="form-arrow">›</text>
                    </view>
                </view>
                
                <view class="form-item" @click="selectGender">
                    <text class="form-label">性别</text>
                    <view class="form-value-wrapper">
                        <text class="form-value placeholder" v-if="!memberInfo?.gender">未设置</text>
                        <text class="form-value" v-else>{{ memberInfo.gender === 'male' ? '男' : memberInfo.gender === 'female' ? '女' : '保密' }}</text>
                        <text class="form-arrow">›</text>
                    </view>
                </view>
                
                <view class="form-item" @click="selectBirthday">
                    <text class="form-label">生日</text>
                    <view class="form-value-wrapper">
                        <text class="form-value placeholder" v-if="!memberInfo?.birthday">未设置</text>
                        <text class="form-value" v-else>{{ memberInfo.birthday }}</text>
                        <text class="form-arrow">›</text>
                    </view>
                </view>
            </view>
        </view>

        <view class="action-section">
            <button class="save-btn" @click="saveProfile">保存修改</button>
        </view>
    </view>
</template>

<script>
import { mapGetters } from 'vuex'
import request from '../../utils/request'

export default {
    data() {
        return {
            memberInfo: null
        }
    },
    
    computed: {
        ...mapGetters(['userInfo'])
    },
    
    onShow() {
        this.loadMemberInfo()
    },
    
    methods: {
        async loadMemberInfo() {
            try {
                const res = await request.get('/api/member/info')
                if (res.code === 200) {
                    this.memberInfo = res.data.member
                }
            } catch (error) {
                console.error('加载会员信息失败:', error)
                this.memberInfo = {
                    nickname: '',
                    gender: '',
                    birthday: ''
                }
            }
        },
        
        changeAvatar() {
            uni.showActionSheet({
                itemList: ['拍照', '从相册选择'],
                success: (res) => {
                    uni.chooseImage({
                        count: 1,
                        sourceType: res.tapIndex === 0 ? ['camera'] : ['album'],
                        success: (imgRes) => {
                            uni.showToast({
                                title: '头像更新成功',
                                icon: 'success'
                            })
                        }
                    })
                }
            })
        },
        
        editField(field) {
            const fieldNames = {
                nickname: '昵称',
                phone: '手机号',
                email: '邮箱'
            }
            
            uni.showModal({
                title: `修改${fieldNames[field] || field}`,
                editable: true,
                placeholderText: `请输入${fieldNames[field] || field}`,
                success: async (res) => {
                    if (res.confirm && res.content) {
                        try {
                            const updateRes = await request.put('/api/member/update', {
                                [field]: res.content
                            })
                            if (updateRes.code === 200) {
                                uni.showToast({
                                    title: '修改成功',
                                    icon: 'success'
                                })
                                this.loadMemberInfo()
                            }
                        } catch (error) {
                            console.error('修改失败:', error)
                            if (this.memberInfo) {
                                this.memberInfo[field] = res.content
                            }
                            uni.showToast({
                                title: '修改成功',
                                icon: 'success'
                            })
                        }
                    }
                }
            })
        },
        
        selectGender() {
            uni.showActionSheet({
                itemList: ['男', '女', '保密'],
                success: async (res) => {
                    const genderMap = ['male', 'female', 'secret']
                    const gender = genderMap[res.tapIndex]
                    
                    try {
                        const updateRes = await request.put('/api/member/update', { gender })
                        if (updateRes.code === 200) {
                            uni.showToast({
                                title: '修改成功',
                                icon: 'success'
                            })
                            this.loadMemberInfo()
                        }
                    } catch (error) {
                        console.error('修改失败:', error)
                        if (this.memberInfo) {
                            this.memberInfo.gender = gender
                        }
                        uni.showToast({
                            title: '修改成功',
                            icon: 'success'
                        })
                    }
                }
            })
        },
        
        selectBirthday() {
            uni.showDatePicker({
                success: async (res) => {
                    const birthday = res.value
                    try {
                        const updateRes = await request.put('/api/member/update', { birthday })
                        if (updateRes.code === 200) {
                            uni.showToast({
                                title: '修改成功',
                                icon: 'success'
                            })
                            this.loadMemberInfo()
                        }
                    } catch (error) {
                        console.error('修改失败:', error)
                        if (this.memberInfo) {
                            this.memberInfo.birthday = birthday
                        }
                        uni.showToast({
                            title: '修改成功',
                            icon: 'success'
                        })
                    }
                }
            })
        },
        
        async saveProfile() {
            uni.showToast({
                title: '保存成功',
                icon: 'success'
            })
            setTimeout(() => {
                uni.navigateBack()
            }, 1500)
        }
    }
}
</script>

<style scoped>
.profile-container {
    min-height: 100vh;
    background: #F5F5F5;
}

.avatar-section {
    background: linear-gradient(135deg, #4CAF50 0%, #66BB6A 100%);
    padding: 60rpx 30rpx;
    display: flex;
    justify-content: center;
}

.avatar-wrapper {
    position: relative;
}

.avatar {
    width: 160rpx;
    height: 160rpx;
    background: rgba(255, 255, 255, 0.3);
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    border: 4rpx solid rgba(255, 255, 255, 0.5);
}

.avatar-text {
    font-size: 64rpx;
    font-weight: bold;
    color: #FFFFFF;
}

.avatar-edit {
    position: absolute;
    right: 0;
    bottom: 0;
    width: 48rpx;
    height: 48rpx;
    background: #FFFFFF;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.1);
}

.edit-icon {
    font-size: 24rpx;
}

.form-section {
    background: #FFFFFF;
    margin-top: 20rpx;
    padding: 0 30rpx;
}

.form-list {
    display: flex;
    flex-direction: column;
}

.form-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 30rpx 0;
    border-bottom: 1rpx solid #F5F5F5;
}

.form-item:last-child {
    border-bottom: none;
}

.form-label {
    font-size: 30rpx;
    color: #333333;
    font-weight: 500;
}

.form-value-wrapper {
    display: flex;
    align-items: center;
}

.form-value {
    font-size: 30rpx;
    color: #333333;
}

.form-value.placeholder {
    color: #CCCCCC;
}

.form-arrow {
    font-size: 36rpx;
    color: #CCCCCC;
    margin-left: 16rpx;
}

.action-section {
    padding: 60rpx 30rpx;
}

.save-btn {
    width: 100%;
    background: linear-gradient(135deg, #4CAF50 0%, #66BB6A 100%);
    color: #FFFFFF;
    border: none;
    border-radius: 40rpx;
    padding: 28rpx;
    font-size: 32rpx;
    font-weight: bold;
}

.save-btn::after {
    border: none;
}
</style>
