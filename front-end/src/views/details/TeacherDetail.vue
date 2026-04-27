<template>
  <div class="teacherdetail">
    <div class="center-content">
      <!-- 讲师头部信息卡片 -->
      <div class="teacher-header-card">
        <div class="avatar-section">
          <img
              :src="getDisplayAvatar(teacher)"
              alt="讲师头像"
              @error="handleAvatarLoadError(teacher)"
          />
        </div>

        <div class="basic-info">
          <h1>{{ teacher?.realName || teacher?.username || '未知讲师' }}</h1>

          <div class="title-line">
            <span class="subject">{{ teacher?.subject || '未设置学科' }}</span>
            <span class="title">{{ teacher?.title || '讲师' }}</span>
          </div>

          <div class="meta-info">
            <span v-if="teacher?.school">🏫 {{ teacher.school }}</span>
            <span v-if="teacher?.years">教龄 {{ teacher.years }} 年</span>
            <span v-if="teacher?.gender">性别：{{ teacher.gender }}</span>
            <span v-if="teacher?.age">年龄：{{ teacher.age }} 岁</span>
          </div>
        </div>
      </div>

      <!-- 基本信息 + 职业信息 + 个人介绍 -->
      <div class="detail-content">
        <div class="info-card">
          <h3 class="card-title">基本信息</h3>
          <div class="info-grid">
            <div class="info-item">
              <label>实名</label>
              <span>{{ teacher?.realName || '未填写' }}</span>
            </div>
            <div class="info-item">
              <label>性别</label>
              <span>{{ teacher?.gender || '未设置' }}</span>
            </div>
            <div class="info-item">
              <label>年龄</label>
              <span>{{ teacher?.age ? teacher.age + ' 岁' : '未填写' }}</span>
            </div>
            <div class="info-item">
              <label>地区</label>
              <span v-if="hasRegion">
                <RegionText v-model="region" separator="-" />
              </span>
              <span v-else class="unset">未设置</span>
            </div>
            <div class="info-item">
              <label>学校</label>
              <span>{{ teacher?.school || '未填写' }}</span>
            </div>
            <div class="info-item">
              <label>学科</label>
              <span>{{ teacher?.subject || '未设置' }}</span>
            </div>
          </div>
        </div>

        <div class="info-card">
          <h3 class="card-title">职业信息</h3>
          <div class="info-grid">
            <div class="info-item">
              <label>教龄</label>
              <span>{{ teacher?.years ? teacher.years + ' 年' : '未填写' }}</span>
            </div>
            <div class="info-item">
              <label>职称</label>
              <span>{{ teacher?.title || '未设置' }}</span>
            </div>
          </div>
        </div>

        <div class="info-card full-width">
          <h3 class="card-title">个人介绍</h3>
          <div class="description">
            {{ teacher?.description || '该讲师暂未填写个人介绍' }}
          </div>
        </div>
      </div>

      <!-- 教师发布的资源（保留原始结构） -->
      <div class="teacher-ctx">
        <div class="class-head">
          <span class="active">发布资源</span>
        </div>
        <div class="class-ctx clearfix">
          <None
              v-if="!resourceList || resourceList.length === 0"
              tips="该讲师暂未发布任何资源"
          />

          <div
              class="class-item"
              v-for="item in resourceList"
              :key="item.resourceId"
              @click="toDetail(item)"
          >
            <img :src="item.coverUrl" alt="课程封面" />
            <div class="item-title-row">
              <p :title="item.title">{{ item.title }}</p>
              <span class="resource-type">
                {{ item.resourceType === 'course' ? '课程' :
                  (item.resourceType === 'file' ? '文件' : '练习') }}
              </span>
            </div>
          </div>
        </div>

        <!-- 分页：放到资源块正下方居中，固定每页10条，去掉每页多少条选择 -->
        <div class="pagination-wrapper">
          <el-pagination
              v-model:current-page="current"
              :page-size="10"
              layout="total, prev, pager, next, jumper"
              :total="total"
              @current-change="handleCurrentChange"
              class="pagination"
          />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import request from '@/utils/request'
import None from '@/components/common/no-databox.vue'
import { RegionText } from 'v-region'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()

// 数据
const teacher = ref(null)
const resourceList = ref([])   // 改为 resourceList 与 ResourceCenter 一致
const courseList = ref([])     // 保留兼容
const region = ref({ province: '', city: '', area: '' })
const current = ref(1)
const size = ref(10)
const total = ref(0)
const loading = ref(false)

// 头像处理（保持一致）
const getDisplayAvatar = (item) => item?._avatarFallback || getTeacherAvatar(item)
const getTeacherAvatar = (item) => {
  if (!item || !item.username) return `/api/user/avatar/default.png?t=${Date.now()}`
  return `/api/user/avatar/${item.username}.png?t=${Date.now()}`
}
const handleAvatarLoadError = (item) => {
  if (item) item._avatarFallback = `/api/user/avatar/default.png?t=${Date.now()}`
}

// 地区判断
const hasRegion = computed(() => !!(teacher.value?.province || teacher.value?.city || teacher.value?.area))

// ====================== 封面加载（与 ResourceCenter.vue 完全一致） ======================
const fileIconMap = {
  'pdf': new URL('@/assets/img/pdf.svg', import.meta.url).href,
  'doc': new URL('@/assets/img/doc.svg', import.meta.url).href,
  'docx': new URL('@/assets/img/doc.svg', import.meta.url).href,
  'ppt': new URL('@/assets/img/ppt.svg', import.meta.url).href,
  'pptx': new URL('@/assets/img/ppt.svg', import.meta.url).href,
  'default': new URL('@/assets/img/default.svg', import.meta.url).href
}

const loadResourceCover = async (item) => {
  if (!item.coverImage) {
    return getResourceCoverFromAssets(item)
  }

  const timestamp = Date.now()
  const url = `${item.coverImage}?t=${timestamp}`

  try {
    const response = await request.get(url, { responseType: 'blob' })
    if (response.type && response.type.includes('json')) throw new Error('封面不存在')
    return URL.createObjectURL(response)
  } catch (err) {
    console.warn('封面加载失败，使用默认图标', item.resourceId)
    return getResourceCoverFromAssets(item)
  }
}

const getResourceCoverFromAssets = (item) => {
  const type = item.fileType ? item.fileType.toLowerCase() : ''
  return fileIconMap[type] || fileIconMap['default']
}

// ====================== 获取教师详情 + 资源列表（带分页） ======================
const getTeacherDetail = async () => {
  const id = route.query.id || route.params.id
  if (!id) return ElMessage.error('讲师ID不能为空')

  loading.value = true

  try {
    const res = await request.get(`/api/student/teacher/detail/${id}`, {
      params: {
        page: current.value,
        size: 10                     // 固定每页10条
      }
    })

    if (res.code === 200) {
      teacher.value = res.data

      // 重要：使用后端返回的分页数据
      const list = res.data.resources || res.data.courseList || res.data.records || []

      // 为每条资源预加载封面
      for (const item of list) {
        item.coverUrl = await loadResourceCover(item)
      }

      resourceList.value = list
      total.value = res.data.total || list.length   // 使用后端返回的 total

      // 设置地区
      region.value = {
        province: res.data.province || '',
        city: res.data.city || '',
        area: res.data.area || ''
      }
    } else {
      ElMessage.error(res.msg || '获取讲师信息失败')
    }
  } catch (err) {
    console.error(err)
    ElMessage.error('网络错误，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 分页事件（只保留翻页）
const handleCurrentChange = (val) => {
  current.value = val
  getTeacherDetail()
}

// 跳转详情
const toDetail = (item) => {
  switch (item.resourceType) {
    case 'course':
      router.push({ name: 'CourseDetail', params: { id: item.resourceId } })
      break
    case 'exercise':
      router.push({ name: 'ExerciseDetail', params: { id: item.resourceId } })
      break
    case 'file':
      router.push({ name: 'FileDetail', params: { id: item.resourceId } })
      break
  }
}

// 初始化
onMounted(() => {
  getTeacherDetail()
})
</script>

<style lang="scss" scoped>
@import "@/assets/css/common.scss";

.teacherdetail {
  width: 100%;
  background-color: #f7f7f7;
  overflow: hidden;
  padding-bottom: 100px;
}

.center-content {
  width: 1200px;
  margin: 0 auto;
  padding-top: 30px;
}

.header-search {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  .search_left {
    flex: 1;
    height: 44px;
    line-height: 44px;
  }
}

.user-header {
  width: 100%;
  background: #fff;
  border-radius: 6px;
  overflow: hidden;
  font-size: 16px;
  padding: 40px 0;

  .user-info {
    margin: 0 0 0 40px;
    .user-info-avater {
      float: left;
      width: 120px;
      height: 120px;
      img {
        width: 100%;
        height: 100%;
        border-radius: 50%;
        object-fit: cover;
        border: 4px solid #fff;
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
      }
    }
    .user-info-content {
      margin-left: 140px;
      p {
        margin: 8px 0;
      }
      .className {
        font-size: 14px;
        padding: 4px 12px;
        background: #eef3f7;
        display: inline-block;
        border-radius: 4px;
      }
      .teacher-item-text {
        padding-top: 20px;
        border-top: 1px solid #e3e3e3;
        line-height: 24px;
        font-size: 14px;
        color: #606266;
      }
    }
  }
}

.teacher-ctx {
  margin-top: 40px;
  background: #fff;
  min-height: 600px;
  border-radius: 6px;
  padding: 30px 40px;

  .class-head {
    border-bottom: 1px solid #eef3f7;
    padding-bottom: 15px;
    span {
      font-size: 18px;
      font-weight: 700;
      color: #303133;
      &.active {
        color: $theme-color-font;
      }
    }
  }

  .class-ctx .class-item {
    text-align: center;
    margin-right: 25px;
    margin-bottom: 30px;
    float: left;
    width: 180px;
    cursor: pointer;
    transition: all 0.3s;
    border-radius: 8px;
    overflow: hidden;
    box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);

    img {
      width: 100%;
      height: 120px;
      object-fit: cover;
      margin-bottom: 12px;
    }

    .item-title-row {
      display: flex;
      align-items: center;
      justify-content: center;
      flex-wrap: wrap;
      gap: 8px;
      padding: 0 8px;
    }

    p {
      font-size: 15px;
      margin: 0;
      flex: 1;
      overflow: hidden;
      white-space: nowrap;
      text-overflow: ellipsis;
    }

    .resource-type {
      font-size: 13px;
      color: #909399;
      background: #f0f2f5;
      padding: 2px 10px;
      border-radius: 12px;
      white-space: nowrap;
    }

    &:hover {
      transform: translateY(-6px);
      box-shadow: 0 8px 25px rgba(0, 0, 0, 0.12);
    }
  }
}

/* 分页居中放在资源块正下方 */
.pagination-wrapper {
  width: 100%;
  margin-top: 30px;
  display: flex;
  justify-content: center;
  padding-bottom: 40px;

  .el-pagination {
    text-align: center;
    float: none;
  }
}

.teacherdetail .el-dialog,
.teacherdetail .el-pager li {
  background: transparent !important;
}

/* 讲师头部大卡片 */
.teacher-header-card {
  display: flex;
  background: #fff;
  border-radius: 12px;
  padding: 50px 60px;
  margin-bottom: 30px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);

  .avatar-section {
    margin-right: 50px;
    img {
      width: 160px;
      height: 160px;
      border-radius: 50%;
      object-fit: cover;
      border: 6px solid #f5f7fa;
      box-shadow: 0 8px 25px rgba(0, 0, 0, 0.1);
    }
  }

  .basic-info {
    flex: 1;
    h1 {
      font-size: 28px;
      margin: 10px 0 15px;
      color: #303133;
    }
    .title-line {
      margin-bottom: 20px;
      .subject, .title {
        font-size: 18px;
        padding: 6px 16px;
        background: #f0f2f5;
        border-radius: 20px;
        margin-right: 12px;
      }
    }
    .meta-info {
      display: flex;
      flex-wrap: wrap;
      gap: 18px;
      font-size: 15px;
      color: #606266;
      span {
        background: #f8f9fa;
        padding: 4px 12px;
        border-radius: 16px;
      }
    }
  }
}

/* 详细信息卡片 */
.detail-content {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
  margin-bottom: 40px;
}

.info-card {
  background: #fff;
  border-radius: 10px;
  padding: 28px 32px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);

  &.full-width {
    grid-column: 1 / -1;
  }

  .card-title {
    font-size: 18px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 20px;
    padding-bottom: 12px;
    border-bottom: 1px solid #eef3f7;
  }

  .info-grid {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 18px 40px;
  }

  .info-item {
    label {
      display: block;
      font-size: 14px;
      color: #909399;
      margin-bottom: 6px;
    }
    span {
      font-size: 16px;
      color: #303133;
    }
  }
}

.description {
  line-height: 1.8;
  font-size: 15px;
  color: #606266;
  white-space: pre-wrap;
}
</style>