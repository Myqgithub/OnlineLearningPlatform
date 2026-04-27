<template>
  <div class="banner">
    <el-carousel height="500px">
      <el-carousel-item v-for="item in banner" :key="item.id">
        <img :alt="item.title" :src="item.imageUrl" style="width: 100%; height: 100%; object-fit: cover;"/>
      </el-carousel-item>
    </el-carousel>
  </div>

  <div class="friendlinks homemok">
    <div class="flink-content center-content">
      <div
          v-for="(item, key) in blogroll"
          :key="item.id"
          :style="{ animationDelay: key * 0.1 + 's' }"
          class="flink-item fadeInUp"
          @click="goLinkClick(item.link)"
      >
        <div class="flink-item-img">
          <img :src="item.cover" alt=""/>
        </div>
        <div class="flink-item-text">
          {{ item.title }}
        </div>
      </div>
    </div>
  </div>

<!--  <div class="recommend homemok">-->
<!--    <div class="recommend-content center-content">-->
<!--      <div class="left-notice recommend-item">-->
<!--        <div class="notice-title">-->
<!--            <span class="title-text">-->
<!--              <i class="el-icon-message-solid"></i> 最新公告-->
<!--            </span>-->
<!--          <a class="title-right" @click="router.push('/news/list')">-->
<!--            查看更多 <i class="el-icon-d-arrow-right"></i>-->
<!--          </a>-->
<!--        </div>-->
<!--        <div class="notice-list">-->
<!--          <div-->
<!--              v-for="item in affiche"-->
<!--              :key="item.id"-->
<!--              class="notice-list-item"-->
<!--              @click="router.push(`/news/detail/${item.id}`)"-->
<!--          >-->
<!--            <a :title="item.title" class="noticeitem-text ellipsis">-->
<!--              <i class="el-icon-caret-right"></i> {{ item.title }}-->
<!--            </a>-->
<!--            <div class="noticeitem-time">-->
<!--              {{ formatDate(item.updateTime) }}-->
<!--            </div>-->
<!--          </div>-->
<!--        </div>-->
<!--      </div>-->

<!--      <div class="right-forum recommend-item">-->
<!--        <div class="notice-title">-->
<!--            <span class="title-text">-->
<!--              <i class="el-icon-question"></i> 热门问答-->
<!--            </span>-->
<!--          <a class="title-right" @click="router.push('/forumCenter')">-->
<!--            查看更多 <i class="el-icon-d-arrow-right"></i>-->
<!--          </a>-->
<!--        </div>-->
<!--        <div class="notice-list">-->
<!--          <div-->
<!--              v-for="item in aclhot"-->
<!--              :key="item.artId"-->
<!--              class="notice-list-item"-->
<!--              @click="router.push(`/forumCenter/detail/${item.artId}`)"-->
<!--          >-->
<!--            <a :title="item.title" class="noticeitem-text">-->
<!--              <i class="el-icon-caret-right"></i> {{ item.title }}-->
<!--            </a>-->
<!--            <div class="noticeitem-time">-->
<!--              {{ formatDate(item.createTime) }}-->
<!--            </div>-->
<!--          </div>-->
<!--        </div>-->
<!--      </div>-->
<!--    </div>-->
<!--  </div>-->

  <div class="hotCourse homemok">
    <div class="hotCourse-content center-content">
      <h3 class="mok-title">热门学习资源</h3>
      <div class="hotCourse-list">
        <div
            v-for="(item, key) in hotResourceList"
            :key="item.resourceId"
            :style="{ animationDelay: key * 0.1 + 's' }"
            class="hotCourse-list-item fadeInUp"
            @click="toDetail(item)"
        >
          <div class="item-img">
            <img :alt="item.title" :src="item.coverUrl" />
          </div>
          <h2 class="item-text ellipsis" @click="toDetail(item)">{{ item.title }}</h2>
        </div>
      </div>
      <div class="mok-more">
        <a @click="router.push('/student/resource')">
          更多 <i class="el-icon-d-arrow-right"></i>
        </a>
      </div>
    </div>
  </div>
</template>

<script setup>
import {onMounted, onUnmounted, ref} from 'vue'
import {useRouter} from 'vue-router'
import request from "@/utils/request"
import {ElMessage} from "element-plus";

const router = useRouter()

// 1. 定义响应式数据
const affiche = ref([])
const banner = ref([
  {
    id: 1,
    title: 'Banner 1',
    // 使用 @ 指向 src 目录，注意路径分隔符改用正斜杠 /
    imageUrl: new URL('@/assets/img/banner1.jpg', import.meta.url).href
  },
  {
    id: 2,
    title: 'Banner 2',
    imageUrl: new URL('@/assets/img/banner2.jpg', import.meta.url).href
  }
])
const blogroll = [
  {
    id: 1,
    title: '学习资源',
    link: '/student/resource',
    cover: new URL('@/assets/iconfont/blogroll1.png', import.meta.url).href
  },
  {
    id: 2,
    title: '学习中心',
    link: '/student/learnCenter',
    cover: new URL('@/assets/iconfont/blogroll2.png', import.meta.url).href
  },
  {
    id: 3,
    title: '讲师',
    link: '/student/teachers',
    cover: new URL('@/assets/iconfont/blogroll3.png', import.meta.url).href
  },
  {
    id: 4,
    title: 'AI问答',
    link: '/student/chat',
    cover: new URL('@/assets/iconfont/blogroll4.png', import.meta.url).href
  }
]
const course = ref([])
const aclhot = ref([])

// 2. 日期格式化工具函数 (修复 .format() 报错问题)
const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}

// 定义文件类型与图标的映射表
const fileIconMap = {
  'pdf': new URL('@/assets/img/pdf.svg', import.meta.url).href,
  'doc': new URL('@/assets/img/doc.svg', import.meta.url).href,
  'docx': new URL('@/assets/img/doc.svg', import.meta.url).href,
  'ppt': new URL('@/assets/img/ppt.svg', import.meta.url).href,
  'pptx': new URL('@/assets/img/ppt.svg', import.meta.url).href,
  'default': new URL('@/assets/img/default.svg', import.meta.url).href
}

const hotResourceList = ref([])

const genRequestId = () => {
  return `hc_${Date.now()}_${Math.random().toString(36).slice(2, 10)}`
}

const recordHotImpressions = async (list) => {
  if (!Array.isArray(list) || list.length === 0) return
  const requestId = genRequestId()
  try {
    await request.post('/api/user-behavior/impression', {
      scene: 'HomeHotResources',
      page: 'HomeCenter',
      requestId: requestId,
      items: list.map((it, idx) => ({
        resourceId: it.resourceId,
        resourceType: it.resourceType || 'resource',
        position: idx + 1
      }))
    })
  } catch (e) {
    console.error('热门资源曝光上报失败', e)
  }
}

const getHotResources = async () => {
  try {
    const res = await request({
      url: '/api/resource/hot',
      method: 'GET'
    })

    if (res.code === 200) {
      const list = res.data || []

      // 关键修改：为每个资源预加载封面 URL
      for (const item of list) {
        item.coverUrl = await loadResourceCover(item)   // ← 新增
      }

      hotResourceList.value = list
      await recordHotImpressions(hotResourceList.value)
    }
  } catch (error) {
    console.error('获取热门资源失败', error)
    hotResourceList.value = []
  }
}

// 新增：专门用于加载封面的函数（保持你原来的从后端取图片逻辑）
const loadResourceCover = async (item) => {
  if (!item.coverImage) {
    return getResourceCoverFromAssets(item)   // 使用本地图标
  }

  const timestamp = new Date().getTime()
  const url = `${item.coverImage}?t=${timestamp}`

  try {
    const response = await request.get(url, {
      responseType: 'blob',
    })

    // 如果后端返回了 JSON（通常表示文件不存在或错误）
    if (response.type && response.type.includes('json')) {
      throw new Error('封面不存在')
    }

    const blobUrl = URL.createObjectURL(response)

    // 可选：组件销毁时清理 blob URL（防止内存泄漏）
    // 但这里先简单处理，实际项目中建议在 onUnmounted 中统一 revoke

    return blobUrl
  } catch (err) {
    console.warn('从磁盘加载封面失败，使用默认图标', item.resourceId, err)
    return getResourceCoverFromAssets(item)
  }
}

const getResourceCoverFromAssets = (item) => {
  const type = item.fileType ? item.fileType.toLowerCase() : ''
  return fileIconMap[type] || fileIconMap['default']
}

const toDetail = (item) => {
  switch(item.resourceType){
    case 'course':
      router.push({
        name: 'CourseDetail',
        params: { id: item.resourceId }
      })
      break
    case 'exercise':
      router.push({
        name: 'ExerciseDetail',
        params: { id: item.resourceId }
      })
      break
    case 'file':
      router.push({
        name: 'FileDetail',
        params: { id: item.resourceId }
      })
      break
    default:
      break
  }
}

// 4. 方法
const goLinkClick = (link) => {
  // 站内路由：/student/...；外链：http(s)://...
  if (typeof link === 'string' && /^https?:\/\//i.test(link)) {
    window.open(link, '_blank')
    return
  }
  router.push(link)
}

onMounted(() => {
  getHotResources()
//  fetchHomeData()
})
onUnmounted(() => {
  hotResourceList.value.forEach(item => {
    if (item.coverUrl && item.coverUrl.startsWith('blob:')) {
      URL.revokeObjectURL(item.coverUrl)
    }
  })
})
</script>

<style lang="scss" scoped>
@import "@/assets/css/common.scss";

.homemok {
  padding: 78px 0;
}

.mok-more {
  clear: both;
  width: 100%;
  text-align: center;
  padding-top: 20px;

  a {
    cursor: pointer;
    font-size: 22px;
    letter-spacing: 2px;
    font-weight: 600;

    .el-icon {
      display: inline-block;
      -webkit-transform: rotate(90deg);
      transform: rotate(90deg);
      font-weight: 400;
    }
  }
}

.mok-title {
  text-align: center;
  line-height: 37px;
  letter-spacing: 3px;
  font-weight: 600;
  font-size: 26px;
  padding-bottom: 52px;
}

.center-content {
  width: 1200px;
  margin: auto;
}

.banner {
  padding-top: 5px;

  img {
    width: 100%;
    height: 100%;
  }
}

.fadeInUp {
  animation-name: fadeInUp;
  animation-duration: 0.5s;
  animation-delay: 0.3s;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    -webkit-transform: translate3d(0, 100%, 0);
    transform: translate3d(0, 100%, 0);
  }
  to {
    opacity: 1;
    -webkit-transform: translateZ(0);
    transform: translateZ(0);
  }
}

.friendlinks {
  .flink-content {
    width: 1230px;
    display: flex;

    .flink-item {
      cursor: pointer;
      width: 254px;
      height: 310px;
      border: 1px solid #eef3f7;
      background: #f5f7fa;
      -webkit-box-shadow: 4px 4px 33px 0 #dae8f0;
      box-shadow: 4px 4px 33px 0 #dae8f0;
      -webkit-transition: all 0.2s;
      transition: all 0.2s;
      padding-top: 40px;
      -webkit-box-sizing: border-box;
      box-sizing: border-box;
      // animation-delay: 0.3s;
      // animation-duration: 1s;
      .flink-item-img {
        text-align: center;

        img {
          width: 60%;
        }
      }

      .flink-item-text {
        width: 163px;
        padding-top: 27px;
        margin: auto;
        font-size: 16px;
        font-weight: 500;
        line-height: 22px;
        letter-spacing: 2px;
        text-align: center;
      }

      &:hover {
        background: #fff;
      }

      &:not(:first-child) {
        margin-left: 68px;
      }
    }
  }
}

.recommend {
  background: #f5f7fa;

  .recommend-content {
    margin: auto;
    display: flex;
    justify-content: space-around;

    .recommend-item {
      overflow: hidden;
      width: 567px;
      height: 360px;
      border-radius: 6px;
      background-color: #fff;
      padding: 24px 30px 30px 20px;
      -webkit-box-sizing: border-box;
      box-sizing: border-box;
      -webkit-transition: all 0.2s;
      transition: all 0.2s;

      &:hover {
        box-shadow: 4px 4px 5px 4px #e4e8eb;
      }
    }

    .left-notice,
    .right-forum {
      .notice-title {
        border-bottom: 1px solid #ebeef5;
        padding-bottom: 26px;

        .title-text {
          color: #303133;
          font-weight: 600;
          line-height: 22px;
          letter-spacing: 2px;
          font-size: 16px;
        }

        .title-right {
          color: #606266;
          font-size: 14px;
          letter-spacing: 1px;
          float: right;
        }
      }

      .notice-list {
        padding-top: 27px;

        .notice-list-item {
          display: flex;
          font-size: 14px;
          color: #606266;

          .noticeitem-text {
            text-align: left;
            line-height: 20px;
            letter-spacing: 1px;
            -webkit-box-flex: 1;
            -ms-flex: 1;
            flex: 1;
            -webkit-transition: all 0.2s;
            transition: all 0.2s;
            color: inherit;

            &:hover {
              color: $theme-color-font;
            }
          }

          .noticeitem-time {
            width: 110px;
            text-align: right;
          }

          &:not(:first-child) {
            margin-top: 14px;
          }
        }
      }
    }
  }
}

.hotCourse {
  .hotCourse-content {
    .hotCourse-list {
      display: flex;
      flex-wrap: wrap;
      justify-content: flex-start;
      margin-bottom: 20px;

      .hotCourse-list-item {
        border-radius: 6px;
        overflow: hidden;
        box-shadow: rgba(215, 219, 221, 0.5) 8px 8px 18px 0;
        width: 226px;
        height: 224px;
        margin-bottom: 36px;
        -webkit-transition: all 0.2s;
        transition: all 0.2s;
        cursor: pointer;

        &:not(:nth-child(5n)) {
          margin-right: 17.5px;
        }

        .item-img {
          width: 100%;
          height: 166px;
          border-radius: 0 0 6px 6px;
          overflow: hidden;

          img {
            width: 100%;
            height: 100%;
          }
        }

        .item-text {
          line-height: 58px;
          text-align: center;
          color: #303133;
          font-size: 14px;
          padding: 0 10px;
        }

        &:hover {
          transform: translateY(-5px);
          box-shadow: 10px 10px 16px 0 #b6cdd8;
        }

        &:not(:nth-child(5n)) {
          margin-right: 17px;
        }
      }
    }
  }
}
</style>