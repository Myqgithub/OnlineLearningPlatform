<template>
  <div class="video-player-page">
    <!-- 顶部标题栏 -->
    <div class="player-header">
      <el-button
          type="text"
          icon="ArrowLeft"
          @click="goBack"
          style="color: #fff; font-size: 16px;"
      >
        返回课程详情
      </el-button>
      <h2 class="video-title ellipsis">{{ resourceTitle || '视频播放' }}</h2>
    </div>

    <div class="player-main">
      <!-- 左侧视频播放区域 -->
      <div class="video-container">
        <video
            ref="videoRef"
            class="video-js vjs-default-skin"
            controls
            preload="auto"
        ></video>
      </div>

      <!-- 右侧章节列表侧边栏 -->
      <div class="chapter-sidebar">
        <div class="sidebar-header">
          <h3>课程目录（{{ sections.length }} 节）</h3>
        </div>

        <div class="chapter-list">
          <div
              v-for="(section, index) in sections"
              :key="section.sectionId"
              class="chapter-item"
              :class="{ active: currentSectionId === section.sectionId }"
              @click="switchSection(section)"
          >
            <div class="chapter-order">{{ index + 1 }}</div>
            <div class="chapter-content">
              <div class="chapter-title ellipsis">{{ section.sectionTitle }}</div>
              <div class="chapter-duration" v-if="section.videoDuration">
                {{ formatDuration(section.videoDuration) }}
              </div>
            </div>

            <el-icon v-if="currentSectionId === section.sectionId" class="playing-icon">
              <VideoPlay />
            </el-icon>
          </div>
        </div>
      </div>
    </div>

    <!-- 底部信息栏 -->
    <div class="video-info">
      <span>当前章节：{{ currentSectionTitle }}</span>
      <span v-if="resourceTitle">所属课程：{{ resourceTitle }}</span>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import videojs from 'video.js'
import 'video.js/dist/video-js.css'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'
import { VideoPlay } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()

const videoRef = ref(null)
const player = ref(null)

const resourceTitle = ref('')
const sections = ref([])
const currentSectionId = ref(null)
const currentSectionTitle = ref('')

let playTimer = null
let lastPlayTs = 0
let isPlaying = false

const sendStudyHeartbeat = async (seconds) => {
  const resourceId = route.query.resourceId
  if (!resourceId) return
  if (!seconds || seconds <= 0) return
  try {
    await request.post('/api/user-behavior/study/heartbeat', {
      resourceId: Number(resourceId),
      resourceType: 'course',
      seconds: seconds,
      sectionId: currentSectionId.value ? Number(currentSectionId.value) : null
    })
  } catch (e) {
    console.error('视频学习心跳上报失败', e)
  }
}

const flushPlayTime = async () => {
  if (!isPlaying || !lastPlayTs) return
  const now = Date.now()
  const delta = Math.floor((now - lastPlayTs) / 1000)
  lastPlayTs = now
  if (delta > 0) {
    await sendStudyHeartbeat(Math.min(delta, 60))
  }
}

const stopPlayTimer = async () => {
  if (playTimer) {
    clearInterval(playTimer)
    playTimer = null
  }
  await flushPlayTime()
}

// ==================== 返回课程详情 ====================
const goBack = () => {
  router.back()
}

// ==================== 格式化时长 ====================
const formatDuration = (seconds) => {
  if (!seconds) return '00:00'
  const min = Math.floor(seconds / 60)
  const sec = Math.floor(seconds % 60)
  return `${min}:${sec.toString().padStart(2, '0')}`
}

// ==================== 切换章节 ====================
const switchSection = async (section) => {
  if (!section?.videoUrl) {
    ElMessage.warning('该章节暂无视频')
    return
  }

  // 切章节前先把上一章节播放时长冲掉
  await stopPlayTimer()

  currentSectionId.value = section.sectionId
  currentSectionTitle.value = section.sectionTitle

  if (player.value) {
    player.value.src({
      src: section.videoUrl,
      type: section.videoUrl.endsWith('.m3u8') ? 'application/x-mpegURL' : 'video/mp4'
    })
    player.value.play().catch(() => {})
  }
}

// ==================== 初始化 Video.js ====================
const initVideoPlayer = () => {
  if (!videoRef.value) return

  const options = {
    fluid: true,
    responsive: true,
    autoplay: false,
    controls: true,
    preload: 'auto',
    playbackRates: [0.5, 0.75, 1, 1.25, 1.5, 2],
    language: 'zh-CN',
    controlBar: {
      children: [
        'playToggle',
        'volumePanel',
        'currentTimeDisplay',
        'timeDivider',
        'durationDisplay',
        'progressControl',
        'remainingTimeDisplay',
        'playbackRateMenuButton',
        'fullscreenToggle'
      ]
    }
  }

  player.value = videojs(videoRef.value, options)

  player.value.on('play', () => {
    isPlaying = true
    lastPlayTs = Date.now()
    if (!playTimer) {
      playTimer = setInterval(async () => {
        if (!isPlaying) return
        await flushPlayTime()
      }, 15000)
    }
  })

  player.value.on('pause', () => {
    isPlaying = false
    stopPlayTimer()
  })

  player.value.on('ended', () => {
    isPlaying = false
    stopPlayTimer()
  })

  // 加载第一个章节（修复：使用 firstSection 而不是 section）
  if (sections.value.length > 0) {
    const firstSection = sections.value[0]
    currentSectionId.value = firstSection.sectionId
    currentSectionTitle.value = firstSection.sectionTitle

    const videoSrc = firstSection.videoUrl
    console.log('正在初始化播放视频 URL:', videoSrc)   // ← 修正后的日志

    if (videoSrc) {
      player.value.src({
        src: videoSrc,
        type: videoSrc.endsWith('.m3u8') ? 'application/x-mpegURL' : 'video/mp4'
      })
    }
  }

  player.value.on('error', (err) => {
    console.error('Video.js 错误:', err)
    ElMessage.error('视频加载失败，请检查视频地址或后端静态资源配置')
  })
}

// ==================== 加载课程章节数据 ====================
const loadCourseSections = async () => {
  const resourceId = route.query.resourceId
  if (!resourceId) {
    ElMessage.error('课程ID不存在')
    return
  }

  try {
    const res = await request.get(`/api/resource/sections/${resourceId}`)

    if (res.code === 200 && res.data) {
      const data = res.data
      resourceTitle.value = data.resourceTitle || '未知课程'
      sections.value = data.sections || []

      console.log('章节数据加载成功，共', sections.value.length, '节')
    } else {
      ElMessage.error(res.msg || '获取章节列表失败')
    }
  } catch (error) {
    console.error('加载课程章节失败', error)
    ElMessage.error('加载课程章节失败')
  }
}

// ==================== 生命周期 ====================
onMounted(async () => {
  await loadCourseSections()
  await nextTick()
  initVideoPlayer()
})

onUnmounted(async () => {
  await stopPlayTimer()
  if (player.value) {
    player.value.dispose()
    player.value = null
  }
})

</script>

<style lang="scss" scoped>
.video-player-page {
  width: 100%;
  height: 100vh;
  background-color: #0f0f0f;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.player-header {
  height: 60px;
  background-color: #1a1a1a;
  display: flex;
  align-items: center;
  padding: 0 24px;
  gap: 20px;
  border-bottom: 1px solid #333;
  z-index: 10;

  .video-title {
    color: #fff;
    font-size: 18px;
    margin: 0;
    flex: 1;
  }
}

.player-main {
  flex: 1;
  display: flex;
  overflow: hidden;
}

.video-container {
  flex: 3;
  background-color: #000;
  position: relative;
  padding: 20px;
  box-sizing: border-box;
}

.chapter-sidebar {
  flex: 1;
  background-color: #1a1a1a;
  border-left: 1px solid #333;
  display: flex;
  flex-direction: column;
  max-width: 380px;
}

.sidebar-header {
  padding: 18px 20px;
  border-bottom: 1px solid #333;
  color: #fff;
  font-size: 16px;
}

.chapter-list {
  flex: 1;
  overflow-y: auto;
  padding: 10px 0;
}

.chapter-item {
  padding: 14px 20px;
  display: flex;
  align-items: center;
  gap: 12px;
  color: #ddd;
  cursor: pointer;
  transition: all 0.2s;

  &:hover {
    background-color: #252525;
  }

  &.active {
    background-color: #2a2a2a;
    color: #409eff;
  }
}

.chapter-order {
  width: 28px;
  height: 28px;
  background-color: #333;
  color: #aaa;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  flex-shrink: 0;
}

.chapter-content {
  flex: 1;
  min-width: 0;
}

.chapter-title {
  font-size: 15px;
  line-height: 1.4;
}

.chapter-duration {
  font-size: 13px;
  color: #888;
  margin-top: 4px;
}

.playing-icon {
  color: #409eff;
  font-size: 20px;
}

.video-info {
  height: 50px;
  background-color: #1a1a1a;
  color: #aaa;
  display: flex;
  align-items: center;
  padding: 0 30px;
  font-size: 14px;
  gap: 40px;
  border-top: 1px solid #333;
}

</style>