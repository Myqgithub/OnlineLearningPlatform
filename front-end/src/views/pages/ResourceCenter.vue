<template>
  <div class="resource">
    <div class="center-content">
      <header>
        <!-- 搜索部分 -->
        <div class="header-search">
          <div class="search_left">
            <h2>全部学习资源</h2>
          </div>
          <div class="search_right">
            <div class="input_word_search">
              <el-input
                  placeholder="输入你想学习的资源"
                  class="input-with-select"
                  size="small"
                  v-model="searchValue"
              >
                <el-button slot="append" icon="el-icon-search" @click="searchClick"></el-button>
              </el-input>
            </div>
            <div class="hot_word_box">
              <span class="word_label">热门搜索：</span>
              <span
                  class="word_item"
                  v-for="(item, index) in hotList"
                  :key="index"
                  @click="hotClick(item)"
              >{{ item }}</span>
            </div>
          </div>
        </div>

        <!-- 学科分类 -->
        <div class="header-type">
          <div class="type-item clearfix">
            <span class="type-title">学科：</span>
            <ul>
              <li :class="{ active: !searchParams.subject }" @click="allClick">全部</li>
              <li
                  :class="{ active: searchParams.subject === item.value }"
                  v-for="item in subjectList"
                  :key="item.value"
                  @click="subjectClick(item)"
              >
                {{ item.label }}
              </li>
            </ul>
          </div>
        </div>

        <!-- 排序 -->
        <div class="header-sort">
          <div class="type-item clearfix">
            <span class="type-title">排序：</span>
            <ul>
              <li
                  v-for="item in orderList"
                  :key="item.id"
                  :class="searchParams.order === item.id ? 'active' : ''"
                  @click="orderClick(item)"
              >
                {{ item.txt }}
              </li>
            </ul>
          </div>
        </div>

        <!-- 当前搜索条件 -->
        <div class="search-type clearfix" v-if="searchParams.subject || searchValue">
          <span>当前搜索：</span>
          <ul>
            <li v-if="searchParams.subject">
              {{ subjectList.find(s => s.value === searchParams.subject)?.label }}
            </li>
            <li v-if="searchValue">关键词：{{ searchValue }}</li>
          </ul>
        </div>
      </header>

      <!-- 个性化推荐 -->
      <div class="recommend-box" v-if="recommendList.length">
        <div class="recommend-header">
          <h3>为你推荐</h3>
          <span class="sub">基于用户画像与协同过滤</span>
        </div>
        <div class="recommend-list clearfix">
          <div
              class="recommend-item"
              v-for="item in recommendList"
              :key="item.resourceId"
          >
            <div class="item-img-box" @click="toDetail(item)">
              <img :alt="item.title" :src="item.coverUrl" />
            </div>
            <div class="item-text-box">
              <p :title="item.title">{{ item.title }}</p>
              <el-popover
                  v-if="item._reasons && item._reasons.length"
                  placement="top"
                  :width="360"
                  trigger="hover"
              >
                <template #reference>
                  <div class="reason" :title="item.reason">{{ item.reason }}</div>
                </template>
                <div style="font-size: 12px; color: #606266; line-height: 18px;">
                  <div v-for="(r, idx) in item._reasons" :key="idx" style="margin-bottom: 6px;">
                    <b style="margin-right: 6px;">{{ r.type }}</b>
                    <span>{{ r.text }}</span>
                    <span v-if="r.weight != null" style="margin-left: 6px; color: #909399;">({{ r.weight }})</span>
                  </div>
                </div>
              </el-popover>
              <div v-else class="reason" :title="item.reason">{{ item.reason }}</div>
              <div class="fb-row">
                <el-button size="small" text type="danger" @click.stop="sendFeedback(item, 'DISLIKE')">不感兴趣</el-button>
                <el-button size="small" text type="success" @click.stop="sendFeedback(item, 'LIKE')">感兴趣</el-button>
                <el-button size="small" text type="primary" @click.stop="sendFeedback(item, 'LEARNED')">已学习</el-button>
              </div>
              <div class="study clearfix">
                <div class="stuCount">
                  <i class="el-icon el-icon-user-solid"></i>
                  <span>
                    {{ item.resourceType === 'course' ? '课程' : (item.resourceType === 'file' ? '文件' : '练习') }}
                    • {{ item.durationMinutes || 0 }}分钟
                  </span>
                </div>
                <div class="startStudy" @click="toDetail(item)">
                  查看详情
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 资源列表 -->
      <div class="resource-list clearfix">
        <div
            class="resource-list-item"
            v-for="item in resourceList"
            :key="item.resourceId"
        >
          <div class="item-img-box" @click="toDetail(item)">
            <img :alt="item.title" :src="item.coverUrl" />
          </div>
          <div class="item-text-box">
            <p :title="item.title">{{ item.title }}</p>
            <div class="study clearfix">
              <div class="stuCount">
                <i class="el-icon el-icon-user-solid"></i>
                <span>
                  {{ item.resourceType === 'course' ? '课程' : (item.resourceType === 'file' ? '文件' : '练习') }}
                  • {{ item.durationMinutes || 0 }}分钟
                </span>
              </div>
              <div class="startStudy" @click="toDetail(item)">
                查看详情
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
            v-model:current-page="current"
            v-model:page-size="size"
            :page-sizes="[10, 20, 50, 100]"
            layout="total, sizes, prev, pager, next, jumper"
            :total="total"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
            class="pagination"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

const router = useRouter()

// 数据定义（保持不变）
const resourceList = ref([])
const recommendList = ref([])
const subjectList = ref([
  { label: '语文', value: 1 },
  { label: '数学', value: 2 },
  { label: '英语', value: 3 },
  { label: '物理', value: 4 },
  { label: '化学', value: 5 },
  { label: '生物学', value: 6 },
  { label: '思想政治', value: 7 },
  { label: '历史', value: 8 },
  { label: '地理', value: 9 }
])

const hotList = ref(['函数', '高中数学', '英语作文', '物理力学', '化学实验'])
const orderList = ref([
  { id: 0, txt: '全部' },
  { id: 1, txt: '最新' },
  { id: 2, txt: '最热' }
])

const current = ref(1)
const size = ref(10)
const total = ref(0)
const searchValue = ref('')

const searchParams = ref({
  subject: null,
  title: '',
  order: 0
})

// ==================== 搜索行为采集（SEARCH）====================
let lastSearchSignature = ''
let lastSearchSentAt = 0

const buildSearchSignature = () => {
  const keyword = (searchValue.value || '').trim()
  const subject = searchParams.value.subject || ''
  const order = searchParams.value.order ?? 0
  return `${keyword}__${subject}__${order}`
}

const recordSearchIfNeeded = async (resultCount) => {
  const keyword = (searchValue.value || '').trim()
  const subject = searchParams.value.subject
  const order = searchParams.value.order

  // 完全默认条件时不记录（避免首页初始化刷一条空搜索）
  const isDefault = (!keyword) && (subject == null) && ((order ?? 0) === 0)
  if (isDefault) return

  const signature = buildSearchSignature()
  const now = Date.now()

  // 防止 watch + click 多次触发导致重复上报
  if (signature === lastSearchSignature && now - lastSearchSentAt < 2000) return

  lastSearchSignature = signature
  lastSearchSentAt = now

  try {
    await request.post('/api/user-behavior/search', {
      keyword: keyword,
      subject: subject,
      order: order,
      page: current.value,
      size: size.value,
      resultCount: Number(resultCount || 0)
    })
  } catch (e) {
    console.error('搜索行为上报失败', e)
  }
}

// ==================== 曝光日志（IMPRESSION）====================
let lastImpressionSignature = ''
let lastImpressionSentAt = 0

const genRequestId = () => {
  return `rc_${Date.now()}_${Math.random().toString(36).slice(2, 10)}`
}

const recordImpressionIfNeeded = async (list) => {
  if (!Array.isArray(list) || list.length === 0) return

  const ids = list.map(it => it?.resourceId).filter(Boolean)
  if (ids.length === 0) return

  // 当前页 + 当前筛选条件 + 当前资源集合 作为去重签名
  const signature = `${current.value}_${size.value}_${buildSearchSignature()}__${ids.join(',')}`
  const now = Date.now()
  if (signature === lastImpressionSignature && now - lastImpressionSentAt < 5000) return

  lastImpressionSignature = signature
  lastImpressionSentAt = now

  const requestId = genRequestId()
  try {
    await request.post('/api/user-behavior/impression', {
      scene: 'ResourceCenterList',
      page: 'ResourceCenter',
      requestId: requestId,
      items: list.map((it, idx) => ({
        resourceId: it.resourceId,
        resourceType: it.resourceType || 'resource',
        position: idx + 1
      }))
    })
  } catch (e) {
    console.error('曝光日志上报失败', e)
  }
}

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

  const timestamp = new Date().getTime()
  const url = `${item.coverImage}?t=${timestamp}`

  try {
    const response = await request.get(url, {
      responseType: 'blob',
    })

    // 如果返回的是 json，说明封面不存在或出错
    if (response.type && response.type.includes('json')) {
      throw new Error('封面不存在')
    }

    const blobUrl = URL.createObjectURL(response)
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

// 获取资源列表（保持不变）
const getResourceList = async () => {
  try {
    const res = await request({
      url: '/api/resource/list',
      method: 'GET',
      params: {
        subject: searchParams.value.subject,
        title: searchValue.value || searchParams.value.title,
        order: searchParams.value.order,
        page: current.value,
        size: size.value
      }
    })

    if (res.code === 200) {
      const list = res.data.records || res.data.rows || []

      // 关键：为每条数据预加载封面
      for (const item of list) {
        item.coverUrl = await loadResourceCover(item)
      }

      resourceList.value = list
      total.value = res.data.total || 0

      // 搜索行为采集：仅当（关键词/学科/排序）变化时上报一次
      await recordSearchIfNeeded(total.value)

      // 曝光日志：列表渲染后批量上报一次
      await nextTick()
      await recordImpressionIfNeeded(resourceList.value)
    }
  } catch (error) {
    console.error('获取资源列表失败', error)
    resourceList.value = []
  }
}

// 获取个性化推荐
const getRecommendList = async () => {
  try {
    const res = await request({
      url: '/api/recommend/resource/v2',
      method: 'GET',
      params: { size: 8 }
    })

    if (res.code === 200) {
      const requestId = res.data?.requestId || genRequestId()
      const list = Array.isArray(res.data?.items) ? res.data.items : []
      const out = []
      for (const it of list) {
        const r = it?.resource
        if (!r) continue
        r.reason = it?.reason || '为你推荐'
        r._reasons = Array.isArray(it?.reasons) ? it.reasons : []
        r.coverUrl = await loadResourceCover(r)
        out.push(r)
      }
      recommendList.value = out

      // 推荐区曝光上报（用后端 requestId 串联一次推荐请求）
      try {
        await request.post('/api/user-behavior/impression', {
          scene: 'RecommendResource',
          page: 'ResourceCenter',
          requestId: requestId,
          items: recommendList.value.map((it, idx) => ({
            resourceId: it.resourceId,
            resourceType: it.resourceType || 'resource',
            position: idx + 1
          }))
        })
      } catch (e) {
        console.error('推荐曝光上报失败', e)
      }
    }
  } catch (e) {
    console.error('获取个性化推荐失败', e)
    recommendList.value = []
  }
}

const sendFeedback = async (item, action) => {
  if (!item || !item.resourceId) return
  try {
    const res = await request.post('/api/recommend/feedback', {
      resourceId: item.resourceId,
      action: action,
      scene: 'ResourceCenterRecommend',
      requestId: item._requestId || null
    })
    if (res.code === 200) {
      if (action === 'DISLIKE') {
        recommendList.value = recommendList.value.filter(x => x.resourceId !== item.resourceId)
      }
      ElMessage.success('反馈成功')
    } else {
      ElMessage.error(res.msg || '反馈失败')
    }
  } catch (e) {
    console.error('反馈失败', e)
    ElMessage.error('反馈失败')
  }
}

// 事件处理（保持不变）
const allClick = () => {
  searchParams.value.subject = null
  current.value = 1
  getResourceList()
}

const subjectClick = (item) => {
  searchParams.value.subject = item.value
  current.value = 1
  getResourceList()
}

const orderClick = (item) => {
  searchParams.value.order = item.id
  current.value = 1
  getResourceList()
}

const searchClick = () => {
  current.value = 1
  getResourceList()
}

const hotClick = (item) => {
  searchValue.value = item
  searchClick()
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

const handleCurrentChange = (val) => {
  current.value = val
  getResourceList() // 重新加载数据
}

const handleSizeChange = (val) => {
  size.value = val
  current.value = 1 // 切换条数时通常重置回第一页
  getResourceList()
}

// 监听与初始化
watch([searchParams, searchValue], () => {
  current.value = 1
  getResourceList()
}, { deep: true })

onMounted(() => {
  getResourceList()
  getRecommendList()
})
onUnmounted(() => {
  resourceList.value.forEach(item => {
    if (item.coverUrl && item.coverUrl.startsWith('blob:')) {
      URL.revokeObjectURL(item.coverUrl)
    }
  })
})
</script>

<style lang="scss" >
@import "@/assets/css/common.scss";

.resource .el-dialog,
.resource .el-pager li {
  background: transparent !important;
  -webkit-box-sizing: border-box;
}
.resource .el-pagination .btn-next,
.resource .el-pagination .btn-prev {
  background: transparent !important;
}

.resource {
  width: 100%;
  background-color: #f7f7f7;
  overflow: hidden;
  padding-bottom: 80px;
}

.center-content {
  width: 1200px;
  margin: 0 auto;
  padding-top: 30px;
}

header {
  margin-top: 20px;
  .header-search {
    display: flex;
    justify-content: space-between;
    -webkit-box-align: center;
    margin-bottom: 20px;
    -webkit-box-pack: justify;
    align-items: center;
    .search_left {
      flex: 1;
      height: 44px;
      line-height: 44px;
      overflow: visible;
    }
    .search_right {
      .input_word_search {
      }
      .hot_word_box {
        margin-top: 8px;
        .word_label {
          color: #909399;
        }
        .word_item {
          color: #303133;
          margin-right: 20px;
          cursor: pointer;
        }
      }
    }
  }
  .header-type,
  .header-sort {
    width: 100%;
    line-height: 20px;
    background-color: #fff;
    font-size: 18px;
    padding-left: 20px;
    -webkit-box-sizing: border-box;
    box-sizing: border-box;
    border-radius: 6px;
    margin-bottom: 10px;
    .type-item {
      display: flex;
      align-items: center;

      &:not(:first-child) {
        margin-top: 15px;
      }
      span {
        font-weight: 600;
        color: #303133;
        float: left;
        margin-right: 20px;
      }
      ul {
        float: left;
        width: 1030px;
        li {
          float: left;
          font-size: 18px;
          color: #909399;
          line-height: 26px;
          margin-right: 30px;
          cursor: pointer;
          &.active {
            color: $theme-color-font;
            font-weight: 550;
          }
        }
      }
    }
  }
  .search-type {
    line-height: 30px;
    padding-left: 10px;
    margin-bottom: 10px;
    span {
      color: #999;
      float: left;
      margin-right: 20px;
    }
    ul {
      float: left;
      width: 1060px;
      li {
        float: left;
        line-height: 30px;
        padding-right: 10px;
        margin-right: 15px;
        position: relative;
      }
    }
  }
}

.recommend-box {
  margin-top: 20px;
  padding: 16px 20px;
  background: #fff;
  border-radius: 6px;

  .recommend-header {
    display: flex;
    align-items: baseline;
    justify-content: space-between;
    margin-bottom: 12px;

    h3 {
      font-size: 18px;
      font-weight: 650;
      color: #303133;
      margin: 0;
    }

    .sub {
      font-size: 12px;
      color: #909399;
    }
  }

  .recommend-list {
    .recommend-item {
      float: left;
      margin-bottom: 20px;
      width: 220px;
      min-height: 290px;

      &:not(:nth-child(5n)) {
        margin-right: 25px;
      }

      .item-img-box {
        cursor: pointer;
        position: relative;
        background-color: #eff0f2;
        width: 220px;
        height: 180px;
        overflow: hidden;
        border-top-left-radius: 6px;
        border-top-right-radius: 6px;
        &:hover {
          img {
            transform: scale(1.3);
          }
        }
        img {
          width: 100%;
          height: 100%;
          -webkit-transition: 0.2s;
          transition: 0.2s;
        }
      }

      .item-text-box {
        padding: 5px 10px 18px 10px;
        background-color: #fff;
        border-bottom-left-radius: 6px;
        border-bottom-right-radius: 6px;
        p {
          width: 220px;
          overflow: hidden;
          white-space: nowrap;
          text-overflow: ellipsis;
          font-size: 16px;
        }
        .reason {
          margin-top: 6px;
          font-size: 12px;
          color: #909399;
          overflow: hidden;
          white-space: nowrap;
          text-overflow: ellipsis;
        }
        .fb-row {
          margin-top: 6px;
          display: flex;
          gap: 6px;
          flex-wrap: wrap;
        }
        .study {
          margin-top: 14px;
        }
      }
    }
  }
}

.resource-list {
  margin-top: 20px;
  width: 1200px;
  .resource-list-item {
    border-style: none;
    font-size: inherit;
    list-style-type: none;
    text-decoration: none;
    float: left;
    margin-bottom: 30px;
    width: 220px;
    min-height: 280px;
    -webkit-transition: 0.2s;
    transition: 0.2s;
    &:not(:nth-child(5n)) {
      margin-right: 25px;
    }
    .item-img-box {
      cursor: pointer;
      position: relative;
      background-color: #eff0f2;
      width: 220px;
      height: 180px;
      overflow: hidden;
      border-top-left-radius: 6px;
      border-top-right-radius: 6px;
      &:hover {
        img {
          transform: scale(1.3);
        }
      }
      img {
        width: 100%;
        height: 100%;
        -webkit-transition: 0.2s;
        transition: 0.2s;
      }
    }
    .item-text-box {
      padding: 5px 10px 30px 10px;
      background-color: #fff;
      border-bottom-left-radius: 6px;
      border-bottom-right-radius: 6px;
      p {
        width: 220px;
        overflow: hidden;
        white-space: nowrap;
        text-overflow: ellipsis;
        font-size: 16px;
      }
      .study {
        margin-top: 20px;
        .stuCount {
          float: left;
          font-size: 14px;
          color: #999;
        }
        .startStudy {
          float: right;
          width: 78px;
          height: 24px;
          border: 1px solid $theme-color-font;
          color: $theme-color-font;
          text-align: center;
          line-height: 24px;
          cursor: pointer;
          &:hover {
            color: #fff;
            background: linear-gradient(
                    to right,
                    rgb(251, 146, 60),
                    rgb(251, 113, 133)
            );
          }
        }
      }
    }
  }
}

.pagination-wrapper {
  width: 100%;
  margin-top: 40px;
  display: flex;
  justify-content: center;

  .el-pagination {
    text-align: center;
    float: none;
  }
}
</style>