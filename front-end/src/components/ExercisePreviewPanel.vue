<template>
  <div class="preview-panel">
    <div class="panel-header">
      <h3>习题集预览与提交</h3>
      <p class="subtitle">请仔细检查以下信息，确认无误后提交</p>
    </div>

    <!-- 习题集基本信息 -->
    <div class="section">
      <div class="section-title">
        <el-icon><Document /></el-icon>
        习题集基本信息
      </div>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="习题集标题">{{ exerciseSet.title }}</el-descriptions-item>
        <el-descriptions-item label="预计用时">{{ exerciseSet.durationMinutes }} 分钟</el-descriptions-item>
        <el-descriptions-item label="描述" :span="2">
          {{ exerciseSet.description || '暂无描述' }}
        </el-descriptions-item>
      </el-descriptions>
    </div>

    <!-- 习题列表预览 -->
    <div class="section">
      <div class="section-title">
        <el-icon><List /></el-icon>
        习题列表（共 {{ exercises.length }} 道）
      </div>

      <el-table
          :data="exercises"
          border
          style="width: 100%"
          max-height="420px"
      >
        <el-table-column prop="questionOrder" label="题号" width="70" align="center" />

        <el-table-column label="题型" width="130">
          <template #default="{ row }">
            <el-tag :type="getTypeTagType(row.exerciseType)">
              {{ getExerciseTypeLabel(row.exerciseType) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="题目内容" min-width="260" show-overflow-tooltip>
          <template #default="{ row }">
            {{ truncateContent(row.content || row.title || '无题目内容', 95) }}
          </template>
        </el-table-column>

        <el-table-column prop="score" label="分值" width="90" align="center">
          <template #default="{ row }">
            <span style="font-weight: 600; color: #409eff;">{{ row.score }} 分</span>
          </template>
        </el-table-column>

        <el-table-column label="难度" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getDifficultyTagType(row.difficulty)">
              {{ getDifficultyLabel(row.difficulty) }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 操作按钮 -->
    <div class="footer-actions">
      <el-button @click="emitPrev" size="large">上一步：修改习题</el-button>

      <el-button
          type="primary"
          size="large"
          :loading="submitting"
          @click="handleSubmit"
          style="width: 220px; margin-left: 16px;"
      >
        确认创建习题集
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Document, List } from '@element-plus/icons-vue'

const props = defineProps({
  exerciseSet: {
    type: Object,
    required: true
  },
  exercises: {
    type: Array,
    required: true
  },
  submitting: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['submit', 'prev'])

// ==================== 工具方法（与 ExerciseListPanel 保持一致） ====================
const getExerciseTypeLabel = (type) => {
  const map = {
    single_choice: '单选题',
    multiple_choice: '多选题',
    indefinite_choice: '不定项选择题',
    fill_blank: '填空题',
    subjective: '主观题'
  }
  return map[type] || type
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

const truncateContent = (content, length = 95) => {
  if (!content) return ''
  return content.length > length ? content.substring(0, length) + '...' : content
}

// ==================== 操作方法 ====================
const handleSubmit = () => {
  if (props.exercises.length === 0) {
    ElMessage.error('请至少添加一道习题')
    return
  }

  if (scoreMismatch.value) {
    ElMessage.warning('总分与习题实际总分不一致，是否仍要提交？')
  }

  emit('submit')
}

const emitPrev = () => {
  emit('prev')
}
</script>

<style scoped>
.preview-panel {
  padding: 0 10px;
}

.panel-header {
  text-align: center;
  margin-bottom: 32px;
}

.panel-header h3 {
  font-size: 22px;
  margin: 0 0 8px 0;
  color: #303133;
}

.subtitle {
  color: #909399;
  font-size: 15px;
}

.section {
  margin-bottom: 32px;
}

.section-title {
  display: flex;
  align-items: center;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 16px;
  padding-bottom: 8px;
  border-bottom: 2px solid #f0f2f5;
}

.section-title .el-icon {
  margin-right: 8px;
  font-size: 20px;
}

.footer-actions {
  margin-top: 40px;
  text-align: center;
  padding-bottom: 20px;
}

.el-descriptions {
  background-color: #fafafa;
  border-radius: 6px;
}
</style>