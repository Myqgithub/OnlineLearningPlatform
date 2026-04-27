<template>
  <div class="personal">
    <div class="center-content">
      <div class="left_mes">
        <div class="user-avatar" @click="triggerFileInput">
          <img :src="avatarUrl" class="avatar-img" alt="avatar" />

          <div class="avatar-overlay">
              <span class="overlay-text">更换头像</span>
          </div>

          <input
              ref="fileInput"
              type="file"
              accept="image/png, image/jpeg, .png, .jpg, .jpeg"
              class="hidden-file-input"
              @change="handleFileChange"
          />
        </div>
<!--        <ul class="mes-tab">-->
<!--          <router-link to="/personalCenter/information" v-slot="{ navigate, isActive }">-->
<!--            <li @click="navigate" :class="['clearfix', { active: isActive }]">-->
<!--              <div class="icon_box">-->
<!--                <img src="data:image/png;base64,..." alt="" />-->
<!--              </div>-->
<!--              <p>个人资料</p>-->
<!--            </li>-->
<!--          </router-link>-->
<!--        </ul>-->
      </div>
      <div class="right_view clearfix">
        <div class="profile-container">
          <section class="info-section">
            <div class="section-header">
              <h3 class="section-title">账号信息</h3>
            </div>
            <div class="section-content">
              <div class="info-row">
                <span class="label">用户名</span>
                <span class="value">{{ data.user.username }}</span>
              </div>
              <div class="info-row">
                <span class="label">绑定手机号</span>
                <span class="value">{{ data.user.phone }}</span>
              </div>
              <div class="info-row">
                <span class="label">绑定邮箱</span>
                <span class="value">
                  <el-input v-model="data.user.email" style="width: 240px" placeholder="Please input" />
                </span>
              </div>
              <div class="info-row">
                <span class="label">注册日期</span>
                <span class="value">{{ data.user.createdDate }}</span>
              </div>
            </div>
            <div class="section-header">
              <h3 class="section-title">个人信息</h3>
            </div>
            <div class="section-content">
              <div class="info-row">
                <span class="label">实名</span>
                <span class="value">
                  <el-input v-model="data.user.realName" style="width: 240px" placeholder="Please input" />
                </span>
              </div>
              <div class="info-row">
                <span class="label">性别</span>
                <span class="value">
                  <el-select
                      v-model="data.user.gender"
                      clearable
                      style="width: 240px"
                      placeholder="未设置"
                  >
                    <el-option label="男" value="男" />
                    <el-option label="女" value="女" />
                  </el-select>
                </span>
              </div>
              <div class="info-row">
                <span class="label">年龄</span>
                <span class="value">
                  <el-input v-model="data.user.age" style="width: 240px" placeholder="Please input" />
                </span>
              </div>
              <div class="info-row">
                <span class="label">地区</span>
                <span class="value">
                  <RegionDropdown>
                    <RegionColumns v-model="data.region" separator="-" @change="regionChange"/>
                  </RegionDropdown>
                </span>
              </div>
            </div>
            <div class="section-header">
              <h3 class="section-title">学习信息</h3>
            </div>
            <div class="section-content">
              <div class="info-row">
                <span class="label">学校</span>
                <span class="value">
                  <el-input v-model="data.user.school" style="width: 240px" placeholder="Please input" />
                </span>
              </div>
              <div class="info-row">
                <span class="label">年级</span>
                <span class="value">
                  <el-select
                      v-model="data.user.grade"
                      :options="gradeOptions"
                      value-key="value"
                      clearable
                      style="width: 240px"
                      placeholder="未设置"
                  />
                </span>
              </div>
            </div>
            <el-button type="primary" @click="update">确认修改</el-button>
          </section>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import {reactive, ref} from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'
import {RegionColumns, RegionDropdown} from "v-region";
import {onBeforeRouteUpdate} from "vue-router";


const data = reactive({
  user: null,
  region: {
    province: null,
    city: null,
    area: null
  },
})

const loadInfo = () => {
  request.get('/api/student/loadInfo').then(res => {
    if (res.code === 200) {
      data.user = res.data
      data.region.province = data.user.province
      data.region.city = data.user.city
      data.region.area = data.user.area
    } else {
      ElMessage.error(res.msg)
    }
  }).catch(error => {
    ElMessage.error(error)
  })
}
loadInfo()
onBeforeRouteUpdate((to, from) => {
  loadInfo()
})

const regionChange = () => {
  data.user.province = data.region.province;
  data.user.city = data.region.city;
  data.user.area = data.region.area;
}

const gradeOptions = ref([
  { value: 10, label: '高一' },
  { value: 11, label: '高二' },
  { value: 12, label: '高三' }
])

const update = () => {
  request.post('/api/student/updateInfo', data.user).then(res => {
    if (res.code === 200) {
      ElMessage.success("更新成功")
      loadInfo()
    } else {
      ElMessage.error(res.msg)
    }
  }).catch(error => {
    console.error(error)
  })
}

const props = defineProps({
  avatarUrl: String,
  username: String
})

const emit = defineEmits(['update:avatarUrl', 'upload', 'avatar-updated'])  // 新增 avatar-updated 事件

const fileInput = ref(null)

const triggerFileInput = () => {
  fileInput.value?.click()
}

const handleFileChange = async (e) => {
  const file = e.target.files?.[0]
  if (!file) return

  // 前端校验
  if (!/\.(png|jpeg|jpg)$/i.test(file.name)) {
    ElMessage.error('只能上传 png、jpeg、jpg 格式的图片')
    e.target.value = ''
    return
  }
  if (file.size / 1024 / 1024 > 3) {
    ElMessage.error('图片大小不能超过 3MB')
    e.target.value = ''
    return
  }

  // 本地预览（临时显示，成功后会被父容器覆盖为新 blob）
  const previewUrl = URL.createObjectURL(file)
  emit('update:avatarUrl', previewUrl)

  const formData = new FormData()
  formData.append('avatar', file)

  try {
    const res = await request.post('/api/user/uploadAvatar', formData)

    if (res.code === 200) {
      ElMessage.success('头像上传成功')
      emit('upload', true)

      // 通知父容器重新加载头像
      emit('avatar-updated')

      // 释放本地预览
      URL.revokeObjectURL(previewUrl)
    } else {
      throw new Error(res.msg || '上传失败')
    }
  } catch (error) {
    ElMessage.error(error.message || '头像上传失败，请稍后再试')
    // 失败时不回滚
    URL.revokeObjectURL(previewUrl)
    emit('update:avatarUrl', props.avatarUrl) // 恢复原图
  } finally {
    e.target.value = ''
  }
}
</script>

<style lang="scss" scoped>
@import "@/assets/css/common.scss";

.personal {
  width: 100%;
  background-color: #f5f7fa;
  overflow: hidden;
  padding-bottom: 80px;
  img {
    width: 100%;
    height: 100%;
  }

  .center-content {
    height: 100%;
    margin-left: 200px;
    margin-right: 200px;
    min-height: 800px;
    padding-top: 20px;
    display: flex;

    .left_mes {
      min-height: 700px;
      width: 200px;
      background: #ebeef5;
      box-sizing: border-box;
      text-align: center;

      .user-avatar {
        width: 110px;
        height: 110px;
        margin: 45px 45px;
        display: flex;
        align-items: center;
        cursor: pointer;
        user-select: none;
        position: relative;
        border-radius: 50%;
        overflow: hidden;
      }
      .avatar-img {
        object-fit: cover;
        border: 1px solid #ddd;
      }
      .avatar-overlay {
        position: absolute;
        inset: 0;
        background: rgba(0, 0, 0, 0.5);
        color: white;
        opacity: 0;
        transition: opacity 0.25s ease;
        display: flex;
        align-items: center;
        justify-content: center;
      }
      .user-avatar:hover .avatar-overlay {
        opacity: 1;
      }
      .overlay-text {
        font-size: 14px;
        font-weight: 500;
        letter-spacing: 0.5px;
      }
      .hidden-file-input {
        display: none;
      }

      .mes-tab {
        margin-top: 22px;
        list-style: none;
        padding: 0;

        li {
          margin-bottom: 20px;
          color: #303133;
          cursor: pointer;
          display: flex; // 内部对齐
          align-items: center;

          .icon_box {
            width: 36px;
            height: 36px;
            box-sizing: border-box;
          }

          p {
            margin: 0 0 0 10px;
            height: 36px;
            line-height: 36px;
            font-size: 14px;
          }

          &.active {
            color: $theme-color-font;
          }
        }
      }
    }

    .right_view {
      position: relative;
      width: 800px;
      box-sizing: border-box;
      min-height: 700px;
      background: #fff;
    }
  }
}




.profile-container {
  max-width: 700px;
  margin: 0 auto;
  padding: 16px 0;
  border-radius: 12px;
  overflow: hidden;
}

.info-section {
  margin-bottom: 20px;
  border-radius: 10px;
  overflow: hidden;
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 16px;
}

.section-title {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #1a1a1a;
}

.section-content {
  padding: 4px 0;
}

.info-row {
  display: flex;
  padding: 12px 16px;
  border-bottom: 1px solid #f0f0f0;
}

.info-row:last-child {
  border-bottom: none;
}

.label {
  flex: 0 0 120px;
  color: #666;
  font-size: 14px;
}

.value {
  flex: 1;
  color: #333;
  font-size: 14px;
  word-break: break-all;
}
</style>