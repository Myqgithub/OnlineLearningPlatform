<template>
  <div class="file-detail">
    <div class="center-content">
      <!-- 习题资源页面核心区域 -->
      <div class="play-page clearfix" v-if="resource && resource.resourceType === 'exercise'">
        <div class="play-page-left">
          <div class="file-preview-box">
            <img
                :src="resource.coverUrl"
                :alt="resource.title"
                class="file-icon"
            />
          </div>
        </div>

        <div class="play-page-info">
          <div class="base-info">
            <p class="title ellipsis">{{ resource.title }}</p>
            <p class="title ellipsis">上传教师：{{ user.realName || user.userName || '未知' }}</p>
            <p class="title ellipsis">更新日期：{{ resource.updatedAt.split('T')[0] }}</p>
          </div>
          <ul class="courseinfo clearfix">
            <li>
              学科
              <p>{{ getSubjectLabel(resource.subject) }}</p>
            </li>
            <li>
              难度
              <p>{{ getDifficultyLabel(resource.difficulty) }}</p>
            </li>
            <li>
              预计用时
              <p>{{ resource.durationMinutes || 0 }}分钟</p>
            </li>
            <li>
              浏览量
              <p>{{ resource.viewCount || 0 }}</p>
            </li>
            <li>
              下载量
              <p>{{ resource.downloadCount || 0 }}</p>
            </li>
            <li>
              点赞量
              <p>{{ resource.likeCount || 0 }}</p>
            </li>
          </ul>
          <div class="interaction-actions">
            <el-button :type="interaction.liked ? 'danger' : 'primary'" plain @click="toggleLike">
              {{ interaction.liked ? '取消点赞' : '点赞' }}
            </el-button>
            <el-button :type="interaction.favorited ? 'warning' : 'primary'" plain @click="toggleFavorite">
              {{ interaction.favorited ? '取消收藏' : '收藏' }}
            </el-button>
          </div>
        </div>
      </div>

      <!-- 资源详情介绍 -->
      <div class="play-detail clearfix" v-if="resource">
        <div class="play-detail-left">
          <el-tabs v-model="tabActive">
            <el-tab-pane label="资源介绍" name="资源介绍">
              <div class="playdetail-ctx">
                <div v-if="resource.description" style="padding: 20px;">
                  <div v-html="resource.description"></div>
                </div>
                <p v-else style="padding: 40px; text-align: center; color: #999;">
                  该资源暂无详细介绍
                </p>
              </div>
            </el-tab-pane>

            <!-- 习题集详情 Tab（按要求修改） -->
            <el-tab-pane label="习题集详情" name="习题集详情">
              <h3>关联习题集（{{ exerciseSets.length }} 个）</h3>

              <el-table
                  :data="exerciseSets"
                  style="width: 100%"
                  border
                  :empty-text="loading ? '加载中...' : '该资源暂无关联习题集'">

                <el-table-column prop="title" label="习题集名称" width="320" />
                <el-table-column prop="totalScore" label="总分" width="100" align="center" />
                <el-table-column prop="durationMinutes" label="预计用时" width="120" align="center">
                  <template #default="{ row }">
                    {{ row.durationMinutes || 0 }} 分钟
                  </template>
                </el-table-column>
                <el-table-column prop="passScore" label="及格分" width="100" align="center" />
                <el-table-column prop="submitCount" label="提交次数" width="110" align="center" />

                <el-table-column label="操作" width="160" align="center" fixed="right">
                  <template #default="{ row }">
                    <el-button
                        type="primary"
                        size="small"
                        @click="startExercise(row.setId)">
                      开始练习
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>
            </el-tab-pane>
          </el-tabs>
        </div>

        <!-- 右侧教师介绍（保持不变） -->
        <div class="play-detail-right">
          <div class="right-mok">
            <p class="title">教师介绍</p>
            <div class="info-box">
              <div class="info">
                <div class="info-author">
                  <span class="teacher-info-container">
                    <img :src="teacherAvatarUrl" class="teacher-avatar-img" alt="teacherAvatar" />
                    <div class="text-wrapper">
                      <span class="teacher-name">{{ user.realName || user.userName || '未知' }}</span>
                      <span class="teacher-title">{{ teacher.title || '未知职称' }}</span>
                    </div>
                  </span>
                  <div class="playdetail-ctx">
                    <div v-if="teacher.description" style="margin-top: 20px">
                      <div v-html="teacher.description"></div>
                    </div>
                    <p v-else style="padding: 40px; text-align: center; color: #999;">
                      该教师暂无详细介绍
                    </p>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch } from 'vue'
import { useRoute, useRouter, onBeforeRouteLeave } from 'vue-router'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()

const resource = ref(null)
const exerciseSets = ref([])        // 习题集列表
const tabActive = ref('资源介绍')
const teacher = ref(null)
const user = ref(null)
const teacherAvatarUrl = ref('')
const loading = ref(false)
const interaction = ref({
  liked: false,
  favorited: false
})

const hasRecordedView = ref(false)
let heartbeatTimer = null
let lastHeartbeatTs = Date.now()

const resetHeartbeat = () => {
  if (heartbeatTimer) {
    clearInterval(heartbeatTimer)
    heartbeatTimer = null
  }
  lastHeartbeatTs = Date.now()
}

const recordView = async () => {
  if (!resource.value?.resourceId) return
  if (hasRecordedView.value) return
  hasRecordedView.value = true
  try {
    await request.post('/api/user-behavior/view', {
      resourceId: resource.value.resourceId,
      resourceType: 'exercise',
      page: 'ExerciseDetail'
    })
  } catch (e) {
    console.error('记录浏览事件失败', e)
  }
}

const sendStudyHeartbeat = async (seconds) => {
  if (!resource.value?.resourceId) return
  if (!seconds || seconds <= 0) return
  try {
    await request.post('/api/user-behavior/study/heartbeat', {
      resourceId: resource.value.resourceId,
      resourceType: 'exercise',
      seconds: seconds
    })
  } catch (e) {
    console.error('学习心跳上报失败', e)
  }
}

const flushHeartbeat = async () => {
  if (document.hidden) {
    lastHeartbeatTs = Date.now()
    return
  }
  const now = Date.now()
  const delta = Math.floor((now - lastHeartbeatTs) / 1000)
  lastHeartbeatTs = now
  if (delta > 0) {
    await sendStudyHeartbeat(Math.min(delta, 60))
  }
}

const startHeartbeat = () => {
  resetHeartbeat()
  heartbeatTimer = setInterval(async () => {
    if (document.hidden) {
      lastHeartbeatTs = Date.now()
      return
    }
    await flushHeartbeat()
  }, 15000)
}

const onVisibilityChange = () => {
  if (!document.hidden) {
    lastHeartbeatTs = Date.now()
  }
}

// 文件图标映射（保持不变）
const fileIconMap = {
  'pdf': new URL('@/assets/img/pdf.svg', import.meta.url).href,
  'doc': new URL('@/assets/img/doc.svg', import.meta.url).href,
  'docx': new URL('@/assets/img/doc.svg', import.meta.url).href,
  'ppt': new URL('@/assets/img/ppt.svg', import.meta.url).href,
  'pptx': new URL('@/assets/img/ppt.svg', import.meta.url).href,
  'video': new URL('@/assets/img/video.svg', import.meta.url).href,
  'default': new URL('@/assets/img/default.svg', import.meta.url).href
}

const loadResourceCover = async (item) => {
  if (!item?.coverImage) {
    const type = item?.fileType ? item.fileType.toLowerCase() : ''
    return fileIconMap[type] || fileIconMap['default']
  }

  const timestamp = new Date().getTime()
  const url = `${item.coverImage}?t=${timestamp}`

  try {
    const response = await request.get(url, { responseType: 'blob' })
    if (response.type && response.type.includes('json')) {
      throw new Error('封面不存在')
    }
    return URL.createObjectURL(response)
  } catch (err) {
    console.warn('封面加载失败，使用默认图标', item.resourceId, err)
    const type = item?.fileType ? item.fileType.toLowerCase() : ''
    return fileIconMap[type] || fileIconMap['default']
  }
}

// 获取资源详情（已适配 exercise 类型）
const getResourceDetail = async () => {
  const id = route.params.id
  if (!id) {
    ElMessage.error('资源ID不存在')
    return
  }

  loading.value = true
  try {
    const res = await request({
      url: `/api/resource/detail/${id}`,
      method: 'GET'
    })

    if (res.code === 200) {
      const data = res.data
      resource.value = data.resource || data
      teacher.value = data.teacher || null
      user.value = data.user || null

      // 关键：接收后端返回的习题集列表
      exerciseSets.value = data.exerciseSets || []

      if (resource.value) {
        resource.value.coverUrl = await loadResourceCover(resource.value)
      }
      await loadInteractionStatus()

      if (user.value?.username) {
        loadTeacherAvatar(user.value.username, false)
      }

      await recordView()
      startHeartbeat()
    } else {
      ElMessage.error(res.msg || '获取资源失败')
    }
  } catch (error) {
    console.error('获取资源详情失败', error)
    ElMessage.error('获取资源详情失败')
  } finally {
    loading.value = false
  }
}

const loadInteractionStatus = async () => {
  if (!resource.value?.resourceId) return
  const res = await request.get(`/api/resource/interaction/status/${resource.value.resourceId}`)
  if (res.code === 200 && res.data) {
    interaction.value.liked = !!res.data.liked
    interaction.value.favorited = !!res.data.favorited
    resource.value.likeCount = res.data.likeCount ?? resource.value.likeCount
    resource.value.viewCount = res.data.viewCount ?? resource.value.viewCount
  }
}

const toggleLike = async () => {
  if (!resource.value?.resourceId) return
  const res = await request.post(`/api/resource/like/${resource.value.resourceId}`)
  if (res.code === 200) {
    interaction.value.liked = !!res.data?.liked
    resource.value.likeCount = res.data?.likeCount ?? resource.value.likeCount
    ElMessage.success(interaction.value.liked ? '点赞成功' : '已取消点赞')
  } else {
    ElMessage.error(res.msg || '点赞操作失败')
  }
}

const toggleFavorite = async () => {
  if (!resource.value?.resourceId) return
  const res = await request.post(`/api/resource/favorite/${resource.value.resourceId}`)
  if (res.code === 200) {
    interaction.value.favorited = !!res.data?.favorited
    ElMessage.success(interaction.value.favorited ? '收藏成功' : '已取消收藏')
  } else {
    ElMessage.error(res.msg || '收藏操作失败')
  }
}

const loadTeacherAvatar = async (username, isRetry = false) => {
  if (!username && !isRetry) {
    await loadTeacherAvatar('default', true)
    return
  }

  const timestamp = new Date().getTime()
  const url = `/api/user/avatar/${username}.png?t=${timestamp}`

  try {
    const response = await request.get(url, { responseType: 'blob' })
    if (response.type.includes('json')) {
      throw new Error('教师头像不存在')
    }
    const blobUrl = URL.createObjectURL(response)

    if (teacherAvatarUrl.value && teacherAvatarUrl.value.startsWith('blob:')) {
      URL.revokeObjectURL(teacherAvatarUrl.value)
    }
    teacherAvatarUrl.value = blobUrl
  } catch (err) {
    if (!isRetry && username !== 'default') {
      await loadTeacherAvatar('default', true)
    } else {
      ElMessage.error('系统头像服务异常')
    }
  }
}

// 开始练习
const startExercise = (setId) => {
  if (!setId) {
    ElMessage.error('习题集ID无效')
    return
  }

  // 当前资源的 resourceId（从 route.params.id 获取）
  const resourceId = route.params.id

  router.push({
    name: 'ExerciseMain',
    params: { setId: setId },
    query: { resourceId: resourceId }
  })
}

// 习题集类型转换（保留，但表格中已去掉类型列）
const getSetTypeLabel = (type) => {
  const map = {
    'chapter_practice': '章节练习',
    'course_end': '课程结业',
    'independent': '独立练习'
  }
  return map[type] || type
}

const getSubjectLabel = (subject) => {
  const map = {1:'语文',2:'数学',3:'英语',4:'物理',5:'化学',6:'生物学',7:'思想政治',8:'历史',9:'地理'}
  return map[subject] || '未知学科'
}

const getDifficultyLabel = (diff) => {
  const map = {'beginner':'入门','easy':'简单','medium':'中等','hard':'较难','expert':'困难'}
  return map[diff] || diff
}

watch(() => route.params.id, (newId) => {
  if (!newId) return
  hasRecordedView.value = false
  resetHeartbeat()
  getResourceDetail()
}, { immediate: true })

onMounted(() => {
  document.addEventListener('visibilitychange', onVisibilityChange)
})

onBeforeRouteLeave(async (to, from, next) => {
  await flushHeartbeat()
  resetHeartbeat()
  next()
})

onUnmounted(() => {
  flushHeartbeat()
  resetHeartbeat()
  document.removeEventListener('visibilitychange', onVisibilityChange)
  if (resource.value?.coverUrl && resource.value.coverUrl.startsWith('blob:')) {
    URL.revokeObjectURL(resource.value.coverUrl)
  }
  if (teacherAvatarUrl.value.startsWith('blob:')) {
    URL.revokeObjectURL(teacherAvatarUrl.value)
  }
})
</script>

<style lang="scss">
@import "@/assets/css/common.scss";

.file-detail {
  width: 100%;
  background-color: #f7f7f7;
  overflow: hidden;
  padding-bottom: 80px;
}

.center-content {
  width: 1200px;
  margin: 0 auto;
  padding-top: 20px;
}

/* 文件预览区域样式优化 */
.file-preview-box {
  text-align: center;
  background: #f8f9fa;
  height: 100%;
}

.file-icon {
  width: 100%;
  height: 100%;
  object-fit: contain;
  object-position: center;
  background-color: #f8f9fa;
}

.file-type, .file-size, .duration {
  color: #666;
  margin: 8px 0;
  font-size: 15px;
}

.play-page {
  .play-page-left {
    position: relative;
    float: left;
    width: 910px;
    height: 570px;
    background-color: #000;
    overflow: hidden;
    -webkit-box-sizing: border-box;
    box-sizing: border-box;
    & > img {
      width: 100%;
      height: 100%;
    }
    & > video {
      width: 100%;
      height: 100%;
    }
  }
  .play-page-info {
    float: right;
    width: 290px;
    height: 570px;
    background-color: #1b1d25;
    color: #fff;
    padding: 18px 10px;
    -webkit-box-sizing: border-box;
    box-sizing: border-box;
    .base-info {
      margin-top: 20px;
      border-bottom: 3px solid #333;
      padding-bottom: 18px;
    }
    .title {
      font-size: 16px;
      white-space: nowrap;
      text-overflow: ellipsis;
    }
    .courseContent {
      padding: 18px 0;
      font-size: 12px;
      border-bottom: 1px solid #333;
      word-break: break-all;
      word-wrap: break-word;
      p {
        color: #ccc;
      }
      .courseContent-txt {
        font-size: 12px;
        color: #999;
        line-height: 22px;
        display: inline-block;
        margin-top: 3px;
        text-indent: 2px;
        word-break: break-all;
        word-wrap: break-word;
      }
    }
    .courseinfo {
      border-bottom: 1px solid #333;
      padding: 16px 0;
      list-style: none; // 添加在 ul 上，确保清除整个列表样式

      li {
        float: left;
        width: 90px;
        text-align: center;
        list-style: none; // 也可以明确写在 li 上

        &::after {
          content: none !important;
        }
      }
      p {
        font-size: 14px;
        color: #999;
        margin-top: 12px;
      }
    }
    .interaction-actions {
      display: flex;
      gap: 10px;
      padding: 20px 0; // 增加上下间距
      justify-content: center;
      clear: both; // 关键：清除上方 li 的浮动，确保按钮在下方排列
      width: 100%;

      .el-button {
        flex: 1; // 让两个按钮平分宽度，或者保持 min-width
        max-width: 120px;
        height: 36px;
        font-size: 14px;
      }
    }
  }
}

.play-detail {
  margin-top: 20px;
  box-sizing: content-box;
  .play-detail-left {
    float: left;
    padding: 13px;
    box-sizing: border-box;
    width: 890px;
    background-color: #fff;
    margin-top: 20px;
    min-height: 500px;
    .playdetail-ctx {
      min-height: 410px;
      line-height: 22px;
      word-break: break-all;
      word-wrap: break-word;
      img {
        width: 100%;
      }
    }
    .catalog-ctx {
      padding: 20px;
      .catalog-item {
        cursor: pointer;
        padding: 10px;
        border-bottom: 1px solid #f8f8f8;
        i {
          margin-left: 15px;
          font-size: 12px;
          vertical-align: middle;
          margin-bottom: 2px;
        }
        &:hover {
          background: #f0f6ff;
        }
        &.finish {
          i {
            color: #52cc5c;
          }
        }
        &.active {
          i {
            color: $theme-color-font;
          }
        }
      }
    }
    .file-list {
      min-height: 340px;
      .file-item {
        margin-top: 10px;
      }
    }
  }
  .play-detail-right {
    float: right;
    width: 290px;
    padding: 5px;
    .right-mok {
      background-color: #fff;
      .title {
        padding: 17px 20px;
        font-size: 16px;
        border-bottom: 1px solid #e5e5e5;
      }
      .info-box {
        padding: 15px 20px;
        font-size: 14px;
        color: #333;
        .text {
          text-indent: 28px;
          line-height: 24px;
          margin: 15px 0px;
        }
        .info {
          display: flex;
          align-items: center;
          .info-author {
            margin-left: 10px;
            line-height: 25px;
            .playdetail-ctx {
              font-size: 15px;
              min-height: 300px;
            }
            span {
              font-weight: bold;
            }
          }
        }
      }
    }
  }
}

.teacher-info-container {
  cursor: pointer;
  display: inline-flex;  /* 整体水平排列 */
  align-items: center;   /* 关键：让头像和右侧文字容器以中线对齐 */
  gap: 12px;             /* 头像与文字之间的间距 */
}

.teacher-avatar-img {
  width: 60px;
  height: 60px;
  border-radius: 0;
  object-fit: cover;
}

.text-wrapper {
  display: flex;
  flex-direction: column; /* 让名字和职称上下排列 */
  justify-content: center;
  line-height: 1.4;      /* 调整行高让间距更美观 */
}

.teacher-name {
  font-weight: bold;     /* 名字可以加粗，突出重点 */
  font-size: 16px;
}

.teacher-title {
  font-weight: normal;   /* 职称不加粗 */
  font-size: 14px;
  color: #666;           /* 职称通常颜色稍淡，增加层级感 */
}
</style>