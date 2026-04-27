<template>
  <div class="doctx">
    <!-- 左侧固定工具栏 -->
    <div class="exam-left">
      <div class="exam-tool">
        <h3 class="tool-title">{{ exerciseSet.title }}</h3>

        <div class="bor">
          <span>总分：{{ exerciseSet.totalScore }} 分</span>
          <br />
          <span>时长：{{ exerciseSet.durationMinutes }} 分钟</span>
        </div>

        <!-- 题号导航 -->
        <div class="bor">
          <span
              v-for="item in answer.answerItems"
              :key="item.questionOrder"
              class="do-exam-title-tag-wrapper"
          >
            <el-tag
                :type="getTagType(item.completed)"
                class="do-exam-title-tag"
                @click="goAnchor('#question-' + item.questionOrder)"
            >
              {{ item.questionOrder }}
            </el-tag>
          </span>
        </div>

        <!-- 剩余时间 -->
        <div class="bor center">
          剩余时间
          <p class="date">{{ formatSeconds(remainTime) }}</p>
        </div>

        <div class="center" style="margin-top: 20px">
          <el-button type="primary" size="large" @click="submitExam">
            提交答卷
          </el-button>
        </div>
      </div>
    </div>

    <!-- 右侧答题区域 -->
    <div class="exam-ctx">
      <el-form :model="form" v-loading="loading" label-width="100px">
        <div
            v-for="(exercise, index) in exerciseSet.exercises"
            :key="exercise.exerciseId"
            :id="'question-' + exercise.questionOrder"
        >
          <div class="exam-paper-title">
            （{{ getQuestionTypeName(exercise.exerciseType) }}）{{ exercise.questionOrder }}. {{ exercise.title }}
            <span class="score">（{{ exercise.score }} 分）</span>
          </div>
          <div class="exam-paper-item-box">
            <QuestionEdit
                :q-type="getQType(exercise.exerciseType)"
                :question="exercise"
                :answer="answer.answerItems[index]"
                @update:completed="answer.answerItems[index].completed = true"
            />
          </div>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'   // 你项目中的 request.js
import QuestionEdit from '../../components/QuestionEdit.vue'

// ====================== 数据定义 ======================
const route = useRoute()
const router = useRouter()

const loading = ref(false)
const exerciseSet = ref({
  setId: null,
  title: '',
  totalScore: 0,
  durationMinutes: 0,
  exercises: []
})

const answer = ref({
  setId: null,
  doTime: 0,
  answerItems: []   // 每个元素对应一道题的作答
})

const timer = ref(null)
const remainTime = ref(0)

// ====================== 接口调用 ======================
const loadExerciseSet = async () => {
  // 优先从 params 获取（推荐方式）
  let setId = route.params.setId

  // 兼容 query 参数（方便调试或旧链接）
  if (!setId) {
    setId = route.query.setId
  }

  if (!setId || parseInt(setId) === 0) {
    ElMessage.error('习题集ID不能为空')
    router.push({
      name: 'ExerciseDetail',
      params: { id: item.resourceId }
    })
    return
  }

  loading.value = true

  try {
    const res = await request.get(`/api/exercise-set/${setId}/detail`)

    if (res.code === 200 || res.code === 1) {
      const data = res.data || res.response || res.items || res

      exerciseSet.value = {
        setId: data.setId,
        title: data.title,
        totalScore: data.totalScore || data.total_score,
        durationMinutes: data.durationMinutes || data.duration_minutes,
        exercises: data.exercises || data.questionItems || []   // 根据后端实际字段调整
      }

      initAnswer()
      remainTime.value = (exerciseSet.value.durationMinutes || 30) * 60
      startTimer()
    } else {
      ElMessage.error(res.msg || '加载习题集失败')
    }
  } catch (error) {
    console.error(error)
    ElMessage.error('网络错误，无法加载习题集')
  } finally {
    loading.value = false
  }
}

// 初始化答题结构
const initAnswer = () => {
  answer.value.setId = exerciseSet.value.setId
  answer.value.answerItems = exerciseSet.value.exercises.map((exercise, index) => {
    // 关键：根据题型预设数据结构
    const qType = getQType(exercise.exerciseType)

    return {
      exerciseId: exercise.exerciseId || exercise.id,
      questionOrder: exercise.questionOrder || (index + 1),
      userAnswer: '', // 单选用字符串
      userAnswerArray: [], // 多选和填空用独立的数组实例
      content: '', // 主观题
      completed: false
    }
  })
}

// ====================== 计时器 ======================
const startTimer = () => {
  timer.value = setInterval(() => {
    if (remainTime.value <= 0) {
      clearInterval(timer.value)
      submitExam(true)   // 强制提交
    } else {
      answer.value.doTime++
      remainTime.value--
    }
  }, 1000)
}

// ====================== 格式化时间 ======================
const formatSeconds = (seconds) => {
  const min = Math.floor(seconds / 60)
  const sec = seconds % 60
  return `${min.toString().padStart(2, '0')}:${sec.toString().padStart(2, '0')}`
}

// ====================== 题型转换（数据库枚举 → 组件使用数字） ======================
const getQType = (type) => {
  const map = {
    'single_choice': 1,
    'multiple_choice': 2,
    'indefinite_choice': 2,
    'fill_blank': 4,
    'subjective': 5
  }
  return map[type] || 1
}

const getQuestionTypeName = (type) => {
  const names = {
    'single_choice': '单选',
    'multiple_choice': '多选',
    'indefinite_choice': '不定项',
    'fill_blank': '填空',
    'subjective': '主观题'
  }
  return names[type] || '未知题型'
}

// ====================== 题号标签颜色 ======================
const getTagType = (completed) => {
  return completed ? 'success' : 'info'
}

// ====================== 锚点跳转 ======================
const goAnchor = (selector) => {
  const element = document.querySelector(selector)
  if (element) {
    element.scrollIntoView({
      behavior: 'smooth',
      block: 'center'
    })
  }
}

// ====================== 提交答卷 ======================
const submitExam = async (isTimeout = false) => {
  if (timer.value) {
    clearInterval(timer.value)
  }

  if (!isTimeout) {
    const confirm = await ElMessageBox.confirm(
        '确定要提交答卷吗？提交后将无法修改！',
        '提示',
        { type: 'warning' }
    ).catch(() => false)
    if (!confirm) {
      startTimer()
      return
    }
  }

  loading.value = true
  try {
    const payload = {
      setId: answer.value.setId,
      doTime: answer.value.doTime,
      answerItems: answer.value.answerItems.map(item => ({
        exerciseId: item.exerciseId,
        questionOrder: item.questionOrder,
        userAnswer: item.userAnswer,
        userAnswerArray: item.userAnswerArray,
        content: item.content
      }))
    };

    const res = await request.post('/api/exercise-set/submit', payload);

    if (res.code === 200 || res.code === 1) {
      const score = res.data || 0;

      ElMessageBox.alert(`答题完成！得分：${score} 分`, '提交成功', {
        confirmButtonText: '返回资源详情',
        callback: () => {
          const resourceId = route.query.resourceId
          if (resourceId) {
            router.push({
              name: 'ExerciseDetail',
              params: { id: resourceId }
            })
          } else {
            router.go(-1)
          }
        }
      });
    } else {
      ElMessage.error(res.msg || '提交失败')
    }
  } catch (err) {
    ElMessage.error('提交失败，请检查网络')
  } finally {
    loading.value = false
  }
}

// ====================== 生命周期 ======================
onMounted(() => {
  loadExerciseSet()

  // 防作弊设置
  document.oncontextmenu = () => false
  document.onselectstart = () => false
  document.addEventListener('keydown', (e) => {
    if (e.key === 'F12') e.preventDefault()
  })
})

onBeforeUnmount(() => {
  if (timer.value) clearInterval(timer.value)
})
</script>

<style lang="scss" scoped>
.doctx {
  position: relative;
  padding: 20px 100px;
  display: flex;
  flex-direction: row;
  background: #eff3f7;
  min-height: 100vh;
}

.exam-left {
  width: 280px;
  margin-right: 25px;
}

.exam-tool {
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  overflow: hidden;
  width: 280px;
  position: fixed;
  min-height: 92vh;
  padding: 25px 18px;
  box-sizing: border-box;
  background: #fff;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);

  .tool-title {
    font-size: 22px;
    font-weight: 500;
    margin-bottom: 15px;
    color: #303133;
  }

  .bor {
    padding: 16px 0;
    border-bottom: 1px solid #f0f0f0;
  }

  .center {
    text-align: center;
  }

  .date {
    font-size: 28px;
    font-weight: bold;
    color: #f56c6c;
    margin: 8px 0 0;
  }
}

.do-exam-title-tag {
  margin: 4px 6px 4px 0;
  cursor: pointer;
  min-width: 32px;
  text-align: center;
}

.exam-ctx {
  flex: 1;
  background: #ffffff;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  padding: 20px;
  min-height: 1000px;
}

.exam-paper-title {
  font-size: 18px;
  font-weight: 600;
  padding: 18px 25px;
  background: #fafafa;
  border-bottom: 1px solid #ebeef5;
  margin-bottom: 15px;
}

.score {
  color: #409eff;
  font-size: 15px;
  margin-left: 10px;
}

.exam-paper-item-box {
  padding: 25px 30px;
  font-size: 15px;
  line-height: 1.8;
}
</style>