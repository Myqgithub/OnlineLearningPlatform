<template>
  <el-dialog
  :model-value="visible"
  :title="isEdit ? '编辑习题' : '添加新习题'"
  width="78%"
  :close-on-click-modal="false"
  @update:model-value="handleVisibleChange"
  :before-close="handleClose"
  >
  <el-form
      ref="exerciseFormRef"
      :model="exerciseForm"
      :rules="rules"
      label-width="110px"
      class="exercise-form"
  >
    <!-- 题型选择 -->
    <el-form-item label="题型" prop="exerciseType">
      <el-select
          v-model="exerciseForm.exerciseType"
          placeholder="请选择题型"
          style="width: 100%"
          @change="handleTypeChange"
      >
        <el-option label="单选" value="single_choice" />
        <el-option label="多选" value="multiple_choice" />
        <el-option label="不定项" value="indefinite_choice" />
        <el-option label="填空" value="fill_blank" />
        <el-option label="主观题" value="subjective" />
      </el-select>
    </el-form-item>

    <!-- 题目标题（可选） -->
    <el-form-item label="题目标题" prop="title">
      <el-input
          v-model="exerciseForm.title"
          placeholder="题目标题（选填，例如：第1小题）"
          clearable
      />
    </el-form-item>

    <!-- 题目内容 -->
    <el-form-item label="题目内容" prop="content" required>
      <el-input
          v-model="exerciseForm.content"
          type="textarea"
          :rows="6"
          placeholder="请输入题目内容（必填）"
      />
    </el-form-item>

    <!-- 动态选项区域（仅选择题显示） -->
    <div v-if="isChoiceType" class="options-section">
      <div class="section-title">选项设置</div>

      <div v-for="(option, index) in exerciseForm.options" :key="index" class="option-item">
        <el-input
            v-model="option.label"
            placeholder="选项内容"
            style="flex: 1;"
        >
          <template #prepend>
            {{ String.fromCharCode(65 + index) }}.
          </template>
        </el-input>

        <el-button
            type="danger"
            icon="Delete"
            circle
            size="small"
            @click="removeOption(index)"
            style="margin-left: 8px;"
        />
      </div>

      <el-button
          type="primary"
          plain
          icon="Plus"
          :disabled="exerciseForm.options.length >= 4"
          @click="addOption"
          style="margin-top: 8px;"
      >
        添加选项
      </el-button>
    </div>

    <!-- 正确答案 -->
    <el-form-item
        :label="isSubjective ? '参考答案' : '正确答案'"
        prop="correctAnswer"
    >
      <!-- 单选题 -->
      <template v-if="exerciseForm.exerciseType === 'single_choice'">
        <el-radio-group v-model="exerciseForm.correctAnswer">
          <el-radio
              v-for="(opt, i) in exerciseForm.options"
              :key="i"
              :label="String.fromCharCode(65 + i)"
          >
            {{ String.fromCharCode(65 + i) }}
          </el-radio>
        </el-radio-group>
      </template>

      <!-- 多选 / 不定项 -->
      <template v-else-if="isMultipleChoice">
        <el-checkbox-group v-model="exerciseForm.correctAnswer">
          <el-checkbox
              v-for="(opt, i) in exerciseForm.options"
              :key="i"
              :label="String.fromCharCode(65 + i)"
          >
            {{ String.fromCharCode(65 + i) }}
          </el-checkbox>
        </el-checkbox-group>
      </template>

      <!-- 填空题 -->
      <template v-else-if="exerciseForm.exerciseType === 'fill_blank'">
        <div v-for="(answer, index) in exerciseForm.correctAnswer" :key="index" style="margin-bottom: 8px; display: flex; align-items: center;">
          <el-input
              v-model="exerciseForm.correctAnswer[index]"
              placeholder="填空答案"
              style="width: 60%;"
          />
          <el-button
              type="danger"
              size="small"
              @click="removeFillAnswer(index)"
              style="margin-left: 8px;"
          >删除</el-button>
        </div>
        <el-button type="primary" plain size="small" @click="addFillAnswer">添加填空答案</el-button>
      </template>

      <!-- 主观题 -->
      <template v-else-if="exerciseForm.exerciseType === 'subjective'">
        <el-input
            v-model="exerciseForm.correctAnswer"
            type="textarea"
            rows="5"
            placeholder="请输入参考答案或评分标准"
        />
      </template>
    </el-form-item>

    <!-- 答案解析 -->
    <el-form-item label="答案解析">
      <el-input
          v-model="exerciseForm.answerAnalysis"
          type="textarea"
          rows="4"
          placeholder="选填：答案解析或解题思路"
      />
    </el-form-item>

    <!-- 分值与难度 -->
    <el-row :gutter="20">
      <el-col :span="12">
        <el-form-item label="分值" prop="score">
          <el-input-number
              v-model="exerciseForm.score"
              :min="1"
              :max="50"
              style="width: 100%;"
          />
        </el-form-item>
      </el-col>
      <el-col :span="12">
        <el-form-item label="难度" prop="difficulty">
          <el-select v-model="exerciseForm.difficulty" style="width: 100%;">
            <el-option label="入门" value="beginner" />
            <el-option label="简单" value="easy" />
            <el-option label="中等" value="medium" />
            <el-option label="较难" value="hard" />
            <el-option label="困难" value="expert" />
          </el-select>
        </el-form-item>
      </el-col>
    </el-row>
  </el-form>

  <template #footer>
    <div class="dialog-footer">
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" :loading="saving" @click="submitForm">
        {{ isEdit ? '保存修改' : '添加习题' }}
      </el-button>
    </div>
  </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, watch, computed } from 'vue'
import { ElMessage } from 'element-plus'

const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  exercise: {
    type: Object,
    default: null
  }
})

const emit = defineEmits(['update:visible', 'save'])

const exerciseFormRef = ref(null)
const saving = ref(false)
const isEdit = ref(false)

const defaultForm = {
  exerciseType: 'single_choice',
  title: '',
  content: '',
  options: [{ label: '' }, { label: '' }],
  correctAnswer: '',
  answerAnalysis: '',
  score: 5,
  difficulty: 'medium'
}

const exerciseForm = reactive({ ...defaultForm })

const rules = {
  exerciseType: [{ required: true, message: '请选择题型', trigger: 'change' }],
  content: [{ required: true, message: '请输入题目内容', trigger: 'blur' }],
  score: [{ required: true, message: '请输入分值', trigger: 'blur' }],
  difficulty: [{ required: true, message: '请选择难度', trigger: 'change' }]
}

const isChoiceType = computed(() =>
    ['single_choice', 'multiple_choice', 'indefinite_choice'].includes(exerciseForm.exerciseType)
)

const isMultipleChoice = computed(() =>
    ['multiple_choice', 'indefinite_choice'].includes(exerciseForm.exerciseType)
)

const isSubjective = computed(() => exerciseForm.exerciseType === 'subjective')

// ==================== 方法 ====================
const resetForm = () => {
  Object.assign(exerciseForm, JSON.parse(JSON.stringify(defaultForm)))
  exerciseForm.options = [{ label: '' }, { label: '' }]
  exerciseForm.correctAnswer = ''
}

const handleVisibleChange = (val) => {
  emit('update:visible', val)
}

const handleClose = () => {
  resetForm()
  emit('update:visible', false)
}

const handleTypeChange = () => {
  if (isChoiceType.value) {
    if (exerciseForm.options.length < 2) {
      exerciseForm.options = [{ label: '' }, { label: '' }]
    }
    exerciseForm.correctAnswer = isMultipleChoice.value ? [] : ''
  } else if (exerciseForm.exerciseType === 'fill_blank') {
    exerciseForm.correctAnswer = ['']
  } else if (exerciseForm.exerciseType === 'subjective') {
    exerciseForm.correctAnswer = ''
  }
}

const addOption = () => {
  // 限制最多 4 个选项
  if (exerciseForm.options.length >= 4) {
    ElMessage.warning('最多只能添加 4 个选项')
    return
  }
  exerciseForm.options.push({ label: '' })
}

const removeOption = (index) => {
  if (exerciseForm.options.length <= 2) {
    ElMessage.warning('至少保留两个选项')
    return
  }
  exerciseForm.options.splice(index, 1)
}

const addFillAnswer = () => {
  if (!Array.isArray(exerciseForm.correctAnswer)) exerciseForm.correctAnswer = []
  exerciseForm.correctAnswer.push('')
}

const removeFillAnswer = (index) => {
  if (exerciseForm.correctAnswer.length <= 1) {
    ElMessage.warning('至少保留一个答案')
    return
  }
  exerciseForm.correctAnswer.splice(index, 1)
}

const submitForm = async () => {
  try {
    await exerciseFormRef.value?.validate()
  } catch (e) {
    return
  }

  // 额外校验
  if (isChoiceType.value) {
    if (exerciseForm.options.some(opt => !opt.label?.trim())) {
      ElMessage.error('选项内容不能为空')
      return
    }
    if (!exerciseForm.correctAnswer ||
        (Array.isArray(exerciseForm.correctAnswer) && exerciseForm.correctAnswer.length === 0)) {
      ElMessage.error('请选择正确答案')
      return
    }
  }

  if (exerciseForm.exerciseType === 'fill_blank' &&
      (!Array.isArray(exerciseForm.correctAnswer) || exerciseForm.correctAnswer.every(a => !a?.trim()))) {
    ElMessage.error('请填写至少一个正确答案')
    return
  }

  saving.value = true   // 开始加载

  const exerciseData = { ...exerciseForm }

  // 处理选项数据（适配后端）
  if (isChoiceType.value) {
    exerciseData.options = exerciseForm.options.map(opt => opt.label)
  }

  // 关键修复：emit 后立即关闭，不依赖 handleClose 里面的 reset
  emit('save', exerciseData)

  // 延迟一点关闭，确保数据已传递
  setTimeout(() => {
    handleClose()
    saving.value = false
  }, 50)
}

// 监听 props.visible 和 exercise
watch(() => props.visible, (val) => {
  if (val) {
    if (props.exercise) {
      isEdit.value = true
      Object.assign(exerciseForm, JSON.parse(JSON.stringify(props.exercise)))
      if (Array.isArray(exerciseForm.options)) {
        exerciseForm.options = exerciseForm.options.map(label => ({ label }))
      }
    } else {
      isEdit.value = false
      resetForm()
    }
  }
}, { immediate: true })
</script>

<style scoped>
.exercise-form {
  max-height: 68vh;
  overflow-y: auto;
  padding-right: 10px;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  margin: 20px 0 12px 0;
  color: #303133;
}

.option-item {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
}

.dialog-footer {
  text-align: right;
}
</style>