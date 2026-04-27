<template>
  <div class="teacher">
    <div class="center-content">
      <header>
        <!-- 搜索部分 -->
        <div class="header-search">
          <div class="search_left">
            <h2>全部讲师</h2>
          </div>
          <div class="search_right">
            <div class="input_word_search">
              <el-input
                  placeholder="输入讲师姓名或学科搜索"
                  class="input-with-select"
                  size="small"
                  v-model="searchValue"
                  @keyup.enter="handleSearch"
              >
                <el-button
                    slot="append"
                    icon="el-icon-search"
                    @click="handleSearch"
                ></el-button>
              </el-input>
            </div>
          </div>
        </div>
      </header>

      <div class="teacher-list clearfix">
        <None
            v-if="loading || (!teacherList || !teacherList.length)"
            :tips="loading ? '加载中...' : '暂无讲师信息'"
        />

        <div
            v-else
            class="teacher-list-item"
            v-for="item in teacherList"
            :key="item.userId"
            @click="toTeacherDetail(item.userId)"
        >
          <div class="teacher-item-img">
            <img
                :src="getDisplayAvatar(item)"
                alt="讲师头像"
                @error="handleAvatarLoadError(item)"
            />
            <div class="teacher-username">{{ item.realName || item.username || '未知讲师' }}</div>
            <div class="teacher-userinfo">
              {{ item.subject || '未设置学科' }} · {{ item.title || '讲师' }}
            </div>
          </div>
          <div class="teacher-item-text">
            {{ item.description || '该讲师暂未填写个人简介' }}
          </div>
          <div class="teacher-extra-info">
            <span v-if="item.school">🏫 {{ item.school }}</span>
            <span v-if="item.years">教龄 {{ item.years }} 年</span>
          </div>
        </div>
      </div>

      <!-- 分页区域（与 ResourceCenter.vue 完全一致） -->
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
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import request from '@/utils/request'
import None from '@/components/common/no-databox.vue'
import { ElMessage } from 'element-plus'

const router = useRouter()

// 数据定义
const searchValue = ref('')
const current = ref(1)
const size = ref(10)
const total = ref(0)
const teacherList = ref([])
const loading = ref(false)

// 头像处理（保持你之前优化的版本）
const getTeacherAvatar = (item) => {
  if (!item || !item.username) {
    return `/api/user/avatar/default.png?t=${Date.now()}`
  }
  return `/api/user/avatar/${item.username}.png?t=${Date.now()}`
}

const handleAvatarLoadError = (item) => {
  if (item) {
    item._avatarFallback = `/api/user/avatar/default.png?t=${Date.now()}`
  }
}

const getDisplayAvatar = (item) => {
  return item._avatarFallback || getTeacherAvatar(item)
}

// 获取教师列表
const getTeacherList = async () => {
  loading.value = true

  try {
    const res = await request({
      url: '/api/student/teacher/list',
      method: 'get',
      params: {
        keyword: searchValue.value ? searchValue.value.trim() : null,
        page: current.value,
        size: size.value
      }
    })

    if (res.code === 200) {
      teacherList.value = res.data.records || res.data.rows || []
      teacherList.value.forEach(item => { item._avatarFallback = null })
      total.value = res.data.total || 0
    } else {
      ElMessage.error(res.msg || '获取讲师列表失败')
    }
  } catch (err) {
    console.error('获取讲师列表失败', err)
    ElMessage.error('网络错误，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 分页事件处理（与 ResourceCenter.vue 完全一致）
const handleCurrentChange = (val) => {
  current.value = val
  getTeacherList()
}

const handleSizeChange = (val) => {
  size.value = val
  current.value = 1
  getTeacherList()
}

// 搜索处理
const handleSearch = () => {
  current.value = 1
  getTeacherList()
}

const toTeacherDetail = (userId) => {
  if (!userId) return
  router.push({
    name: 'TeacherDetail',
    params: { id: userId }
  })
}

// 初始化
onMounted(() => {
  getTeacherList()
})
</script>

<style lang="scss" scoped>
@import "@/assets/css/common.scss";

.teacher {
  width: 100%;
  background-color: #f7f7f7;
  overflow: hidden;
  padding-bottom: 220px;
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
  margin-bottom: 40px;
  .search_left {
    flex: 1;
    height: 44px;
    line-height: 44px;
  }
}

/* 教师卡片列表 */
.teacher-list {
  margin-bottom: 50px;

  .teacher-list-item {
    cursor: pointer;
    width: 180px;
    height: 300px;
    border: 1px solid #eef3f7;
    background: #f5f7fa;
    box-shadow: 4px 4px 33px 0 #dae8f0;
    transition: all 0.2s;
    padding-top: 40px;
    box-sizing: border-box;
    float: left;
    margin-bottom: 68px;

    &:not(:nth-child(5n)) {
      margin-right: 68px;
    }

    .teacher-username {
      font-size: 20px;
      font-weight: 500;
      margin-top: 10px;
    }
    .teacher-userinfo {
      font-size: 15px;
      margin: 5px 0 27px;
    }
    .teacher-item-img {
      text-align: center;
      img {
        width: 80px;
        height: 80px;
        border-radius: 50%;
        object-fit: cover;
        border: 3px solid #fff;
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
      }
    }
    .teacher-item-text {
      width: 163px;
      padding-top: 20px;
      margin: auto;
      border-top: 1px solid #e3e3e3;
      line-height: 22px;
      font-size: 14px;
      overflow: hidden;
      display: -webkit-box;
      -webkit-box-orient: vertical;
      -webkit-line-clamp: 3;
    }
    &:hover {
      background: #fff;
      transform: translateY(-4px);
    }
  }
}

/* 分页样式 - 与 ResourceCenter.vue 完全一致 */
.pagination-wrapper {
  width: 100%;
  margin-top: 40px;
  display: flex;
  justify-content: center;
  padding-bottom: 40px;

  .el-pagination {
    text-align: center;
    float: none;
  }
}

/* el-pagination 透明背景样式 */
.teacher .el-dialog,
.teacher .el-pager li {
  background: transparent !important;
}
.teacher .el-pagination .btn-next,
.teacher .el-pagination .btn-prev {
  background: transparent !important;
}
</style>