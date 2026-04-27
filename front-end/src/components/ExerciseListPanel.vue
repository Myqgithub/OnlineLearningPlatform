<template>
  <div class="exercise-list-panel">
    <div class="panel-header">
      <span class="title">已添加习题列表（共 {{ exercises.length }} 道）</span>

      <el-button type="primary" @click="emitAddExercise" icon="Plus">
        添加习题
      </el-button>
    </div>

    <!-- 习题表格 -->
    <el-table
        :data="exercises"
        border
        style="width: 100%"
        max-height="460"
        row-key="questionOrder"
    >
      <el-table-column prop="questionOrder" label="题号" width="80" align="center" />

      <el-table-column label="题型" width="130">
        <template #default="{ row }">
          <el-tag :type="getTypeTagType(row.exerciseType)">
            {{ getExerciseTypeLabel(row.exerciseType) }}
          </el-tag>
        </template>
      </el-table-column>

      <el-table-column label="题目内容" min-width="280" show-overflow-tooltip>
        <template #default="{ row }">
          <div class="question-content">
            {{ truncateContent(row.content || row.title || '无题目内容', 85) }}
          </div>
        </template>
      </el-table-column>

      <el-table-column prop="score" label="分值" width="90" align="center">
        <template #default="{ row }">
          <span class="score-text">{{ row.score }} 分</span>
        </template>
      </el-table-column>

      <el-table-column label="难度" width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="getDifficultyTagType(row.difficulty)">
            {{ getDifficultyLabel(row.difficulty) }}
          </el-tag>
        </template>
      </el-table-column>

      <el-table-column label="操作" width="180" align="center" fixed="right">
        <template #default="{ row, $index }">
          <el-button
              type="primary"
              link
              size="small"
              @click="editExercise(row)"
          >
            编辑
          </el-button>
          <el-button
              type="danger"
              link
              size="small"
              @click="removeExercise($index)"
          >
            删除
          </el-button>

          <!-- 排序按钮 -->
          <el-button
              v-if="$index > 0"
              link
              size="small"
              icon="ArrowUp"
              @click="moveUp($index)"
          />
          <el-button
              v-if="$index < exercises.length - 1"
              link
              size="small"
              icon="ArrowDown"
              @click="moveDown($index)"
          />
        </template>
      </el-table-column>
    </el-table>

    <div v-if="exercises.length === 0" class="empty-state">
      <el-empty description="暂无习题，请点击上方按钮添加习题" />
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// props
const props = defineProps({
  exercises: {
    type: Array,
    default: () => []
  }
})

// emits
const emit = defineEmits(['update:exercises', 'add-exercise'])

// 计算当前习题总分
const totalScore = computed(() => {
  return props.exercises.reduce((sum, item) => sum + (Number(item.score) || 0), 0)
})

// ==================== 工具方法 ====================
const getExerciseTypeLabel = (type) => {
  const map = {
    single_choice: '单选题',
    multiple_choice: '多选题',
    indefinite_choice: '不定项选择题',
    fill_blank: '填空题',
    subjective: '主观题'
  }
  return map[type] || '未知题型'
}

const getDifficultyLabel = (difficulty) => {
  const map = {
    beginner: '入门',
    easy: '简单',
    medium: '中等',
    hard: '较难',
    expert: '困难'
  }
  return map[difficulty] || difficulty
}

const getTypeTagType = (type) => {
  const map = {
    single_choice: 'success',
    multiple_choice: 'warning',
    indefinite_choice: 'info',
    fill_blank: 'primary',
    subjective: 'danger'
  }
  return map[type] || 'info'
}

const getDifficultyTagType = (difficulty) => {
  const map = {
    beginner: 'success',
    easy: 'success',
    medium: 'warning',
    hard: 'danger',
    expert: 'danger'
  }
  return map[difficulty] || 'info'
}

const truncateContent = (content, length = 80) => {
  if (!content) return ''
  return content.length > length ? content.substring(0, length) + '...' : content
}

// ==================== 操作方法 ====================
const emitAddExercise = () => {
  emit('add-exercise')
}

const editExercise = (exercise) => {
  emit('add-exercise', exercise)   // 传入已有习题，触发编辑模式
}

const removeExercise = async (index) => {
  await ElMessageBox.confirm('确定要删除这道习题吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })

  const newExercises = [...props.exercises]
  newExercises.splice(index, 1)

  // 重新排序题号
  newExercises.forEach((item, i) => {
    item.questionOrder = i + 1
  })

  emit('update:exercises', newExercises)
  ElMessage.success('习题已删除')
}

const moveUp = (index) => {
  if (index <= 0) return
  const newExercises = [...props.exercises]
  const temp = newExercises[index]
  newExercises[index] = newExercises[index - 1]
  newExercises[index - 1] = temp

  // 重新编号
  newExercises.forEach((item, i) => {
    item.questionOrder = i + 1
  })

  emit('update:exercises', newExercises)
}

const moveDown = (index) => {
  if (index >= props.exercises.length - 1) return
  const newExercises = [...props.exercises]
  const temp = newExercises[index]
  newExercises[index] = newExercises[index + 1]
  newExercises[index + 1] = temp

  newExercises.forEach((item, i) => {
    item.questionOrder = i + 1
  })

  emit('update:exercises', newExercises)
}
</script>

<style scoped>
.exercise-list-panel {
  margin-bottom: 20px;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.target-score {
  color: #909399;
}

.question-content {
  line-height: 1.5;
  color: #606266;
}

.score-text {
  font-weight: 600;
  color: #409eff;
}

.empty-state {
  padding: 60px 0;
}
</style>