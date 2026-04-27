<template>
  <div>
    <div class="header">
      创建独立习题集资源
    </div>

    <div class="body">
      <!-- 步骤指示器 -->
      <el-steps :active="currentStep" finish-status="success" align-center style="margin-bottom: 30px;">
        <el-step title="资源基本信息" />
        <el-step title="习题集与习题" />
        <el-step title="预览与提交" />
      </el-steps>

      <!-- 步骤1：资源基本信息 -->
      <div v-if="currentStep === 0">
        <el-form ref="resourceFormRef" :model="resourceForm" :rules="resourceRules" label-width="130px">
          <el-form-item label="资源标题" prop="title" required>
            <el-input v-model="resourceForm.title" placeholder="请输入资源标题" />
          </el-form-item>

          <el-form-item label="资源描述">
            <el-input v-model="resourceForm.description" type="textarea" rows="3" placeholder="选填" />
          </el-form-item>

          <el-form-item label="学科" prop="subject" required>
            <el-select v-model="resourceForm.subject" placeholder="请选择学科" style="width: 100%">
              <el-option label="语文" :value="1" />
              <el-option label="数学" :value="2" />
              <el-option label="英语" :value="3" />
              <el-option label="物理" :value="4" />
              <el-option label="化学" :value="5" />
              <el-option label="生物学" :value="6" />
              <el-option label="思想政治" :value="7" />
              <el-option label="历史" :value="8" />
              <el-option label="地理" :value="9" />
            </el-select>
          </el-form-item>

          <el-form-item label="难度" prop="difficulty" required>
            <el-select v-model="resourceForm.difficulty" placeholder="请选择难度" style="width: 100%">
              <el-option label="入门" value="beginner" />
              <el-option label="简单" value="easy" />
              <el-option label="中等" value="medium" />
              <el-option label="较难" value="hard" />
              <el-option label="困难" value="expert" />
            </el-select>
          </el-form-item>

          <el-form-item label="创建方式" required>
            <el-radio-group v-model="createMode">
              <el-radio label="file">文件上传（Excel批量导入）</el-radio>
              <el-radio label="manual">手动添加习题</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-form>

        <div class="step-footer">
          <el-button type="primary" @click="nextStep" size="large">下一步：设置习题集</el-button>
        </div>
      </div>

      <!-- 步骤2：习题集与习题 -->
      <div v-if="currentStep === 1">
        <!-- 文件上传模式 -->
        <div v-if="createMode === 'file'" class="exercise-sets-section">
          <div class="section-header">
            <span>习题集列表（共 {{ exerciseSetList.length }} 个）</span>
            <div>
              <el-button type="primary" @click="downloadTemplate" :loading="downloading" icon="Download">
                下载标准导入模板
              </el-button>
              <el-button type="primary" @click="addExerciseSetRow" icon="Plus">添加习题集</el-button>
            </div>
          </div>

          <el-table :data="exerciseSetList" border style="width: 100%">
            <el-table-column label="序号" width="60" align="center" type="index" />
            <el-table-column label="习题集标题" min-width="220">
              <template #default="{ row }">
                <el-input v-model="row.title" placeholder="请输入习题集标题" size="small" />
              </template>
            </el-table-column>
            <el-table-column label="描述" width="180">
              <template #default="{ row }">
                <el-input v-model="row.description" placeholder="选填" size="small" />
              </template>
            </el-table-column>
            <el-table-column label="预计时长（分钟）" width="140">
              <template #default="{ row }">
                <el-input-number v-model="row.durationMinutes" :min="5" size="small" style="width: 100%" />
              </template>
            </el-table-column>
            <el-table-column label="习题集文件" min-width="260">
              <template #default="{ row, $index }">
                <el-upload
                    :ref="`uploadRef_${$index}`"
                    action="#"
                    :auto-upload="false"
                    :limit="1"
                    :on-change="(file) => handleFileChange(file, $index)"
                    :on-remove="() => handleFileRemove($index)"
                    accept=".xlsx,.xls"
                >
                  <el-button type="primary" size="small" icon="Upload">上传 Excel</el-button>
                  <template #tip>
                    <div class="file-name" v-if="row.excelFile">已选择：{{ row.excelFile.name }}</div>
                  </template>
                </el-upload>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="100" align="center">
              <template #default="{ $index }">
                <el-button type="danger" link size="small" @click="removeRow($index)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <!-- 手动添加模式 -->
        <div v-else class="manual-section">
          <div class="section-header">
            <span>习题集列表（共 {{ manualExerciseSets.length }} 个）</span>
            <el-button type="primary" @click="addManualExerciseSet" icon="Plus">添加习题集</el-button>
          </div>

          <div v-for="(set, setIndex) in manualExerciseSets" :key="setIndex" class="manual-set-card">
            <el-card shadow="never">
              <template #header>
                <div class="set-header">
                  <span>习题集 {{ setIndex + 1 }}：{{ set.title || '未命名' }}</span>
                  <div>
                    <el-button type="primary" size="small" @click="openAddExerciseDialog(setIndex)" icon="Plus">
                      添加习题
                    </el-button>
                    <el-button type="danger" size="small" @click="removeManualSet(setIndex)">删除习题集</el-button>
                  </div>
                </div>
              </template>

              <el-row :gutter="20" class="set-info">
                <el-col :span="14">
                  <el-input v-model="set.title" placeholder="习题集标题" clearable />
                </el-col>
                <el-col :span="5">
                  <el-input-number v-model="set.durationMinutes" :min="5" style="width: 100%" />
                </el-col>
                <el-col :span="5">
                  <el-input v-model="set.description" placeholder="描述（选填）" />
                </el-col>
              </el-row>

              <ExerciseListPanel
                  :exercises="set.exercises"
                  @update:exercises="(newList) => { set.exercises = newList }"
                  @add-exercise="(exercise) => openAddExerciseDialog(setIndex, exercise)"
              />
            </el-card>
          </div>
        </div>

        <div class="step-footer">
          <el-button @click="prevStep" size="large">上一步</el-button>
          <el-button type="primary" @click="nextStep" size="large" :disabled="isStep2Invalid">
            下一步：预览提交
          </el-button>
        </div>
      </div>

      <!-- 步骤3：预览与提交 -->
      <div v-if="currentStep === 2">
        <!-- 手动模式预览（支持多个习题集） -->
        <div v-if="createMode === 'manual'" class="preview-multi">
          <div class="panel-header">
            <h3>习题资源预览与提交</h3>
            <p class="subtitle">
              共 {{ manualExerciseSets.length }} 个习题集，总预计用时
              {{ manualExerciseSets.reduce((sum, s) => sum + (Number(s.durationMinutes) || 0), 0) }} 分钟
            </p>
          </div>

          <div v-for="(set, setIndex) in manualExerciseSets" :key="setIndex" class="preview-set-card">
            <el-card shadow="never">
              <template #header>
                <div class="set-header">
                  <span>习题集 {{ setIndex + 1 }}：{{ set.title || '未命名习题集' }}</span>
                  <el-tag type="info">预计 {{ set.durationMinutes }} 分钟</el-tag>
                </div>
              </template>

              <el-descriptions :column="2" border>
                <el-descriptions-item label="习题集标题">{{ set.title || '未命名' }}</el-descriptions-item>
                <el-descriptions-item label="预计用时">{{ set.durationMinutes }} 分钟</el-descriptions-item>
                <el-descriptions-item label="描述" :span="2">{{ set.description || '暂无描述' }}</el-descriptions-item>
              </el-descriptions>

              <div class="exercise-list-preview">
                <div class="section-title">习题列表（共 {{ set.exercises.length }} 道）</div>
                <el-table :data="set.exercises" border style="width: 100%" size="small" max-height="300">
                  <el-table-column prop="questionOrder" label="题号" width="70" align="center" />
                  <el-table-column label="题型" width="110">
                    <template #default="{ row }">
                      <el-tag :type="getTypeTagType(row.exerciseType)">
                        {{ getExerciseTypeLabel(row.exerciseType) }}
                      </el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column label="题目内容" min-width="280" show-overflow-tooltip>
                    <template #default="{ row }">
                      {{ truncateContent(row.content || row.title || '无内容', 85) }}
                    </template>
                  </el-table-column>
                  <el-table-column prop="score" label="分值" width="80" align="center" />
                </el-table>
              </div>
            </el-card>
          </div>

          <div class="step-footer">
            <el-button @click="prevStep" size="large">上一步：修改内容</el-button>
            <el-button
                type="primary"
                size="large"
                :loading="submitting"
                @click="submitManualResource"
                style="width: 220px; margin-left: 16px;"
            >
              确认提交资源
            </el-button>
          </div>
        </div>

        <!-- 文件上传模式预览 -->
        <div v-else class="preview-simple">
          <h3>文件上传模式预览</h3>
          <p>共 {{ exerciseSetList.length }} 个习题集，将通过 Excel 解析导入</p>
          <div class="step-footer">
            <el-button @click="prevStep" size="large">上一步</el-button>
            <el-button type="primary" :loading="submitting" @click="submitFileResource" size="large">
              确认提交
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- 添加/编辑习题弹窗 -->
    <ExerciseEditDialog
        :visible="showExerciseDialog"
        :exercise="currentEditingExercise"
        @update:visible="showExerciseDialog = $event"
        @save="handleExerciseSave"
    />
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

import ExerciseListPanel from '../../components/ExerciseListPanel.vue'
import ExerciseEditDialog from '../../components/ExerciseEditDialog.vue'

const currentStep = ref(0)
const createMode = ref('manual')
const submitting = ref(false)
const downloading = ref(false)

const resourceFormRef = ref(null)
const resourceForm = reactive({
  title: '',
  description: '',
  subject: null,
  difficulty: 'medium'
})

const resourceRules = {
  title: [{ required: true, message: '请输入资源标题', trigger: 'blur' }],
  subject: [{ required: true, message: '请选择学科', trigger: 'change' }],
  difficulty: [{ required: true, message: '请选择难度', trigger: 'change' }]
}

// 文件上传模式数据
const exerciseSetList = ref([])

// 手动添加模式数据
const manualExerciseSets = ref([])
const showExerciseDialog = ref(false)
const currentEditingExercise = ref(null)
const currentSetIndex = ref(-1)

const isStep2Invalid = computed(() => {
  return createMode.value === 'file'
      ? exerciseSetList.value.length === 0
      : manualExerciseSets.value.length === 0
})

// ==================== 步骤控制 ====================
const nextStep = async () => {
  if (currentStep.value === 0) {
    const valid = await resourceFormRef.value?.validate()
    if (!valid) return
    if (createMode.value === 'manual' && manualExerciseSets.value.length === 0) {
      addManualExerciseSet()
    }
  }
  currentStep.value++
}

const prevStep = () => {
  currentStep.value--
}

// ==================== 文件上传模式方法 ====================
const downloadTemplate = async () => {
  // 请在此处粘贴你原来的 downloadTemplate 完整代码
  downloading.value = true
  try {
    const response = await request({
      url: '/api/teacher/exercise-resource/template',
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
    const blob = new Blob([response], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', '习题集导入模板.xlsx')
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    ElMessage.success('模板下载成功')
  } catch (error) {
    ElMessage.error('下载模板失败')
  } finally {
    downloading.value = false
  }
}

const addExerciseSetRow = () => {
  exerciseSetList.value.push({
    title: '',
    description: '',
    durationMinutes: 60,
    excelFile: null
  })
}

const handleFileChange = (file, index) => {
  exerciseSetList.value[index].excelFile = file.raw
}

const handleFileRemove = (index) => {
  exerciseSetList.value[index].excelFile = null
}

const removeRow = (index) => {
  exerciseSetList.value.splice(index, 1)
}

// ==================== 手动模式方法 ====================
const addManualExerciseSet = () => {
  manualExerciseSets.value.push({
    title: '',
    description: '',
    durationMinutes: 60,
    exercises: []
  })
}

const removeManualSet = (index) => {
  manualExerciseSets.value.splice(index, 1)
}

const openAddExerciseDialog = (setIndex, exercise = null) => {
  currentSetIndex.value = setIndex
  currentEditingExercise.value = exercise ? { ...exercise } : null
  showExerciseDialog.value = true
}

const handleExerciseSave = (exerciseData) => {
  const set = manualExerciseSets.value[currentSetIndex.value]
  if (!set) return

  if (currentEditingExercise.value?.tempId) {
    const idx = set.exercises.findIndex(ex => ex.tempId === currentEditingExercise.value.tempId)
    if (idx !== -1) {
      set.exercises.splice(idx, 1, { ...exerciseData, tempId: currentEditingExercise.value.tempId })
    }
  } else {
    exerciseData.tempId = Date.now()
    exerciseData.questionOrder = set.exercises.length + 1
    set.exercises.push(exerciseData)
  }
  ElMessage.success(currentEditingExercise.value ? '习题修改成功' : '习题添加成功')
}

// ==================== 提交方法 ====================
const submitManualResource = async () => {
  submitting.value = true
  const formData = new FormData()
  formData.append('title', resourceForm.title)
  formData.append('description', resourceForm.description || '')
  formData.append('subject', resourceForm.subject)
  formData.append('difficulty', resourceForm.difficulty)
  formData.append('createMode', 'manual')

  const setData = manualExerciseSets.value.map(set => ({
    title: set.title || '未命名习题集',
    description: set.description || '',
    durationMinutes: set.durationMinutes,
    exercises: set.exercises.map(ex => ({
      exerciseType: ex.exerciseType,
      title: ex.title || '',
      content: ex.content,
      options: ex.options || [],
      correctAnswerStr: Array.isArray(ex.correctAnswer) ? ex.correctAnswer.join(',') : (ex.correctAnswer || ''),
      score: Number(ex.score) || 5,
      difficulty: ex.difficulty,
      answerAnalysis: ex.answerAnalysis || ''
    }))
  }))

  formData.append('exerciseSetData', JSON.stringify(setData))

  try {
    const res = await request({
      url: '/api/teacher/exercise-resource/create',
      method: 'POST',
      data: formData,
      headers: { 'Content-Type': 'multipart/form-data' }
    })
    if (res.code === 200) {
      ElMessage.success(res.msg || '创建成功！')
      resetAll()
    }
  } catch (error) {
    ElMessage.error('提交失败')
  } finally {
    submitting.value = false
  }
}

// ==================== 提交方法 ====================
const submitFileResource = async () => {
  if (exerciseSetList.value.length === 0) {
    ElMessage.error('请至少添加一个习题集')
    return
  }

  submitting.value = true

  const formData = new FormData()
  formData.append('title', resourceForm.title)
  formData.append('description', resourceForm.description || '')
  formData.append('subject', resourceForm.subject)
  formData.append('difficulty', resourceForm.difficulty)

  // 1. 把习题集基本信息转为 JSON 字符串
  const setData = exerciseSetList.value.map(set => ({
    title: set.title,
    description: set.description || '',
    durationMinutes: set.durationMinutes
  }))

  formData.append('exerciseSetData', JSON.stringify(setData))

  // 2. 依次添加所有 Excel 文件
  exerciseSetList.value.forEach((set, index) => {
    if (set.excelFile) {
      formData.append('excelFiles', set.excelFile)
    }
  })

  try {
    const res = await request({
      url: '/api/teacher/exercise-resource/create',
      method: 'POST',
      data: formData,
      headers: { 'Content-Type': 'multipart/form-data' }
    })

    if (res.code === 200) {
      ElMessage.success(res.msg || '创建成功！')
      resetAll()
    }
  } catch (error) {
    ElMessage.error('提交失败')
  } finally {
    submitting.value = false
  }
}

const resetAll = () => {
  resourceForm.title = ''
  resourceForm.description = ''
  resourceForm.subject = null
  resourceForm.difficulty = 'medium'
  exerciseSetList.value = []
  manualExerciseSets.value = []
  currentStep.value = 0
}

// 工具方法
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

const truncateContent = (content, length = 85) => {
  if (!content) return '无内容'
  return content.length > length ? content.substring(0, length) + '...' : content
}
</script>

<style scoped>
.header {
  width: 100%;
  height: 64px;
  text-align: center;
  line-height: 64px;
  font-size: 22px;
  font-weight: 800;
  border-bottom: 1px solid #e3e3e3;
  background-color: #f8f9fa;
}

.body {
  width: 58%;                    /* 比普通资源上传稍宽，容纳预览 */
  margin: 40px auto;
  padding: 30px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.step-footer {
  text-align: center;
  margin-top: 40px;
}
.manual-set-card { margin-bottom: 24px; }
.set-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: bold;
}
.set-info { margin-bottom: 16px; }
.preview-simple { text-align: center; padding: 60px 20px; }

.exercise-sets-section {
  margin-top: 30px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.file-name {
  font-size: 13px;
  color: #409eff;
  margin-top: 4px;
}

.submit-area {
  text-align: center;
  margin-top: 40px;
}
</style>