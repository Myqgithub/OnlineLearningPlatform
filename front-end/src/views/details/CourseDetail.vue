<template>
  <div class="file-detail">
    <div class="center-content">
      <!-- 课程资源页面核心区域（与 File/Exercise 保持完全一致） -->
      <div class="play-page clearfix" v-if="resource && resource.resourceType === 'course'">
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

      <!-- 资源详情介绍区域 -->
      <div class="play-detail clearfix" v-if="resource">
        <div class="play-detail-left">
          <el-tabs v-model="tabActive">
            <!-- Tab 1: 资源介绍 -->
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

            <!-- Tab 2: 课程详情（核心差异部分） -->
            <el-tab-pane label="课程详情" name="课程详情">
              <h3>课程章节（{{ sections.length }} 节）</h3>
              <div class="catalog-ctx">
                <div
                    v-for="(section, index) in sections"
                    :key="section.sectionId"
                    class="catalog-item"
                >
                  <span class="section-order">{{ index + 1 }}.</span>
                  <span class="section-title">{{ section.sectionTitle }}</span>
                  <span class="section-duration" v-if="section.videoDuration">
                    （{{ Math.floor(section.videoDuration / 60) }}:{{ (section.videoDuration % 60).toString().padStart(2, '0') }}）
                  </span>

                  <el-button
                      type="primary"
                      size="small"
                      style="float: right; margin-top: 2px;"
                      @click="playVideo(section)"
                  >
                    观看视频
                  </el-button>
                </div>
              </div>
            </el-tab-pane>

            <!-- Tab 3: 附件下载 -->
            <el-tab-pane label="附件下载" name="附件下载">
              <h3>可下载附件列表（{{ attachments.length }} 个）</h3>
              <div class="file-list">
                <div v-for="att in attachments" :key="att.attachmentId" class="file-item">
                  <div class="file-meta">
                    <span class="file-name">{{ att.fileName }}</span>
                    <span class="file-size">({{ formatFileSize(att.fileSize) }})</span>
                  </div>
                  <div class="file-actions">
                    <el-button
                        type="success"
                        size="small"
                        :disabled="!isPreviewableAttachment(att)"
                        @click="previewAttachment(att)"
                    >
                      预览
                    </el-button>
                    <el-button
                        type="primary"
                        size="small"
                        @click="downloadAttachment(att)"
                    >
                      下载
                    </el-button>
                  </div>
                </div>
              </div>
              <p v-if="attachments.length === 0" style="padding: 40px; text-align: center; color: #999;">
                该课程暂无附件
              </p>
            </el-tab-pane>

            <!-- Tab 4: 习题集详情 -->
            <el-tab-pane label="习题集详情" name="习题集详情">
              <h3>关联习题集（{{ exerciseSets.length }} 个）</h3>

              <el-table
                  :data="exerciseSets"
                  style="width: 100%"
                  border
                  :empty-text="loading ? '加载中...' : '该课程暂无关联习题集'">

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

        <!-- 右侧教师介绍（与另外两个文件完全一致） -->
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
    <el-dialog v-model="previewDialogVisible" title="附件在线预览" width="70%" top="6vh" @closed="cleanupPreview">
      <div class="preview-container">
        <div v-if="previewType === 'pptx'" class="pptx-toolbar">
          <el-button size="small" :disabled="pptxPage <= 1" @click="pptxPrev">上一页</el-button>
          <span class="pptx-page">{{ pptxPage }} / {{ pptxTotal }}</span>
          <el-button size="small" :disabled="pptxTotal > 0 ? pptxPage >= pptxTotal : true" @click="pptxNext">下一页</el-button>
        </div>
        <iframe v-if="previewType === 'pdf' && previewUrl" :src="previewUrl" class="preview-frame" />
        <div v-else-if="previewType === 'docx'" ref="docxPreviewEl" class="docx-preview"></div>
        <div v-else-if="previewType === 'pptx'" class="pptx-preview">
          <canvas ref="pptxCanvasEl" class="pptx-canvas"></canvas>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch } from 'vue'
import { useRoute, useRouter, onBeforeRouteLeave } from 'vue-router'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'
import { renderAsync } from 'docx-preview'
import { PPTXViewer } from 'pptxviewjs'

const route = useRoute()
const router = useRouter()

const resource = ref(null)
const sections = ref([])           // 课程章节
const attachments = ref([])        // 课程附件
const exerciseSets = ref([])       // 关联习题集
const tabActive = ref('资源介绍')
const teacher = ref(null)
const user = ref(null)
const teacherAvatarUrl = ref('')
const loading = ref(false)
const interaction = ref({
  liked: false,
  favorited: false
})
const previewDialogVisible = ref(false)
const previewUrl = ref('')
const previewType = ref('') // pdf | docx | pptx
const docxPreviewEl = ref(null)
const pptxCanvasEl = ref(null)
let pptxViewer = null
const pptxTotal = ref(0)
const pptxPage = ref(1) // 1-based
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
      resourceType: 'course',
      page: 'CourseDetail'
    })
  } catch (e) {
    console.error('记录浏览事件失败', e)
  }
}

const sendStudyHeartbeat = async (seconds, sectionId = null) => {
  if (!resource.value?.resourceId) return
  if (!seconds || seconds <= 0) return
  try {
    await request.post('/api/user-behavior/study/heartbeat', {
      resourceId: resource.value.resourceId,
      resourceType: 'course',
      seconds: seconds,
      sectionId: sectionId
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

// ==================== 文件图标映射（保持一致） ====================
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

// 获取课程资源详情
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

      // 课程特有数据
      sections.value = data.sections || []
      attachments.value = data.attachments || []
      exerciseSets.value = data.exerciseSets || []

      if (resource.value) {
        resource.value.coverUrl = await loadResourceCover(resource.value)
      }

      await loadInteractionStatus()

      if (user.value?.username) {
        loadTeacherAvatar(user.value.username)
      }

      await recordView()
      startHeartbeat()
    } else {
      ElMessage.error(res.msg || '获取资源失败')
    }
  } catch (error) {
    console.error('获取课程详情失败', error)
    ElMessage.error('获取课程详情失败')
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
    if (resource.value) {
      resource.value.likeCount = res.data.likeCount ?? resource.value.likeCount
      resource.value.viewCount = res.data.viewCount ?? resource.value.viewCount
    }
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
    const newFavorited = !!res.data?.favorited
    interaction.value.favorited = newFavorited
    ElMessage.success(newFavorited ? '收藏成功' : '已取消收藏')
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

// 播放视频（可后续对接视频播放页面）
const playVideo = (section) => {
  if (!section.videoUrl) {
    ElMessage.warning('该章节暂无视频')
    return
  }

  router.push({
    name: 'VideoPlayer',
    query: {
      sectionId: section.sectionId,
      title: section.sectionTitle,
      resourceId: resource.value?.resourceId
    }
  })
}

// 开始练习（与 ExerciseDetail 保持一致）
const startExercise = (setId) => {
  if (!setId) {
    ElMessage.error('习题集ID无效')
    return
  }
  const resourceId = route.params.id
  router.push({
    name: 'ExerciseMain',
    params: { setId: setId },
    query: { resourceId: resourceId }
  })
}

// ==================== 工具方法（与另外两个文件完全一致） ====================
const getSubjectLabel = (subject) => {
  const map = {1:'语文',2:'数学',3:'英语',4:'物理',5:'化学',6:'生物学',7:'思想政治',8:'历史',9:'地理'}
  return map[subject] || '未知学科'
}

const getDifficultyLabel = (diff) => {
  const map = {'beginner':'入门','easy':'简单','medium':'中等','hard':'较难','expert':'困难'}
  return map[diff] || diff
}

const formatFileSize = (bytes) => {
  if (!bytes) return '未知大小'
  if (bytes < 1024) return bytes + ' B'
  if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' KB'
  return (bytes / (1024 * 1024)).toFixed(1) + ' MB'
}

const downloadAttachment = async (att) => {
  if (!att?.filePath) {
    ElMessage.error('文件路径不存在')
    return
  }

  try {
    const response = await request({
      url: att.filePath,
      method: 'GET',
      responseType: 'blob'
    })

    if (response.type === 'application/json') {
      const reader = new FileReader()
      reader.onload = () => {
        const res = JSON.parse(reader.result)
        ElMessage.error(res.msg || '下载失败')
      }
      reader.readAsText(response)
      return
    }

    const blob = new Blob([response])
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', att.fileName || 'download.pdf')
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    ElMessage.success('开始下载')
  } catch (error) {
    console.error('下载文件失败:', error)
    ElMessage.error('下载文件失败，请检查网络或权限')
  }
}

const cleanupPreviewUrl = () => {
  if (previewUrl.value && previewUrl.value.startsWith('blob:')) {
    URL.revokeObjectURL(previewUrl.value)
  }
  previewUrl.value = ''
}

const cleanupPptxViewer = () => {
  pptxViewer = null
  pptxTotal.value = 0
  pptxPage.value = 1
  const canvas = pptxCanvasEl.value
  if (canvas) {
    const ctx = canvas.getContext('2d')
    if (ctx) {
      ctx.clearRect(0, 0, canvas.width, canvas.height)
    }
  }
}

const cleanupPreview = () => {
  cleanupPreviewUrl()
  cleanupPptxViewer()
  previewType.value = ''
  if (docxPreviewEl.value) {
    docxPreviewEl.value.innerHTML = ''
  }
}

const pptxRenderCurrent = async () => {
  if (!pptxViewer) return
  const canvas = pptxCanvasEl.value
  if (!canvas) return
  // pptxviewjs 的 slide index 通常是 1-based（文档示例 goToSlide(5) 表示第 5 页）
  await pptxViewer.renderSlide(pptxPage.value, canvas)
}

const pptxPrev = async () => {
  if (!pptxViewer) return
  if (pptxPage.value <= 1) return
  pptxPage.value -= 1
  await pptxRenderCurrent()
}

const pptxNext = async () => {
  if (!pptxViewer) return
  if (pptxTotal.value > 0 && pptxPage.value >= pptxTotal.value) return
  pptxPage.value += 1
  await pptxRenderCurrent()
}

const getFileExt = (nameOrPath) => {
  if (!nameOrPath) return ''
  const s = String(nameOrPath).split('?')[0].split('#')[0]
  const idx = s.lastIndexOf('.')
  if (idx === -1) return ''
  return s.slice(idx + 1).toLowerCase()
}

const toAbsoluteUrl = (maybeRelativeUrl) => {
  if (!maybeRelativeUrl) return ''
  try {
    return new URL(maybeRelativeUrl, window.location.origin).toString()
  } catch {
    return maybeRelativeUrl
  }
}

const isPreviewableAttachment = (att) => {
  const ext = getFileExt(att?.fileName || att?.filePath)
  return ['pdf', 'doc', 'docx', 'ppt', 'pptx'].includes(ext)
}

const previewAttachment = async (att) => {
  if (!att?.filePath) {
    ElMessage.error('文件路径不存在')
    return
  }
  if (!isPreviewableAttachment(att)) {
    ElMessage.warning('该附件类型暂不支持预览')
    return
  }

  cleanupPreview()

  const ext = getFileExt(att?.fileName || att?.filePath)
  if (ext === 'pdf') {
    try {
      const response = await request({
        url: att.filePath,
        method: 'GET',
        responseType: 'blob'
      })

      if (response.type === 'application/json') {
        const reader = new FileReader()
        reader.onload = () => {
          try {
            const res = JSON.parse(reader.result)
            ElMessage.error(res.msg || '预览失败')
          } catch {
            ElMessage.error('预览失败')
          }
        }
        reader.readAsText(response)
        return
      }

      const blob = new Blob([response], { type: 'application/pdf' })
      previewUrl.value = URL.createObjectURL(blob)
      previewType.value = 'pdf'
      previewDialogVisible.value = true
    } catch (e) {
      console.error('PDF 预览失败', e)
      ElMessage.error('PDF 预览失败，请稍后重试或直接下载')
    }
    return
  }

  if (ext === 'doc' || ext === 'docx') {
    // doc：浏览器端纯前端渲染兼容性较差，这里做降级提示；docx 用 docx-preview
    if (ext === 'doc') {
      ElMessage.warning('暂不支持 .doc 在线预览，请下载后查看')
      return
    }
    try {
      previewType.value = 'docx'
      previewDialogVisible.value = true

      const response = await request({
        url: att.filePath,
        method: 'GET',
        responseType: 'arraybuffer'
      })
      await renderAsync(response, docxPreviewEl.value, null, {
        className: 'docx',
        inWrapper: true,
        ignoreWidth: false,
        ignoreHeight: false
      })
    } catch (e) {
      console.error('DOCX 预览失败', e)
      ElMessage.error('DOCX 预览失败，请下载后查看')
      previewDialogVisible.value = false
      cleanupPreview()
    }
    return
  }

  if (ext === 'ppt' || ext === 'pptx') {
    if (ext === 'ppt') {
      ElMessage.warning('暂不支持 .ppt 在线预览，请下载后查看')
      return
    }
    try {
      previewType.value = 'pptx'
      previewDialogVisible.value = true

      const response = await request({
        url: att.filePath,
        method: 'GET',
        responseType: 'arraybuffer'
      })

      // 画布需要在 dialog 打开后才能拿到尺寸
      await new Promise((r) => setTimeout(r, 0))
      const canvas = pptxCanvasEl.value
      if (!canvas) throw new Error('canvas not ready')

      pptxViewer = new PPTXViewer({ canvas })
      await pptxViewer.loadFile(response)
      // 页数与当前页
      try {
        pptxTotal.value = Number(pptxViewer.getSlideCount?.() || 0) || 0
        const cur = Number(pptxViewer.getCurrentSlideIndex?.() || 1) || 1
        pptxPage.value = cur
      } catch {
        pptxTotal.value = 0
        pptxPage.value = 1
      }
      // 先渲染第一页/当前页
      await pptxRenderCurrent()
    } catch (e) {
      console.error('PPTX 预览失败', e)
      ElMessage.error('PPTX 预览失败，请下载后查看')
      previewDialogVisible.value = false
      cleanupPreview()
    }
    return
  }
}

// ==================== 生命周期 ====================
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

onUnmounted(async () => {
  await flushHeartbeat()
  resetHeartbeat()
  document.removeEventListener('visibilitychange', onVisibilityChange)
  
  if (resource.value?.coverUrl && resource.value.coverUrl.startsWith('blob:')) {
    URL.revokeObjectURL(resource.value.coverUrl)
  }
  cleanupPreview()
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
        display: flex;
        align-items: center;
        gap: 12px;
      }
      .file-meta {
        display: flex;
        align-items: center;
        gap: 8px;
        min-width: 0;
      }
      .file-actions {
        margin-left: auto;
        display: flex;
        align-items: center;
        gap: 8px;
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

.preview-container {
  width: 100%;
  height: 70vh;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.preview-frame {
  width: 100%;
  height: 100%;
  border: none;
}

.docx-preview {
  width: 100%;
  height: 100%;
  overflow: auto;
  background: #fff;
  padding: 12px;
}

.pptx-preview {
  width: 100%;
  flex: 1;
  min-height: 0;
  display: flex;
  justify-content: center;
  align-items: flex-start;
  overflow: auto;
  background: #f3f4f6;
  padding: 12px;
}

.pptx-canvas {
  width: min(100%, 980px);
  height: auto;
  max-width: none;
  background: #fff;
}

.pptx-toolbar {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  padding: 8px 0 12px;
  flex: 0 0 auto;
}

.pptx-page {
  font-size: 14px;
  color: #333;
  min-width: 80px;
  text-align: center;
}

/* 避免 el-dialog body 把内容撑出可视区域 */
.file-detail .el-dialog__body {
  overflow: hidden;
}
</style>