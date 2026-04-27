<template>
  <div>
    <div class="header">上传课程（Course 类型资源）</div>

    <div class="body">
      <el-steps :active="currentStep" finish-status="success" align-center style="margin-bottom: 30px;">
        <el-step title="1. 课程基本信息" />
        <el-step title="2. 添加章节" />
        <el-step title="3. 章节附件" />
        <el-step title="4. 章节练习" />
        <el-step title="5. 结课测试" />
      </el-steps>

      <!-- 第1步：课程基本信息（不变） -->
      <div v-if="currentStep === 0">
        <el-form ref="resourceFormRef" :model="resourceForm" :rules="resourceRules" label-width="130px">
          <el-form-item label="课程标题" prop="title" required>
            <el-input v-model="resourceForm.title" placeholder="请输入课程标题" />
          </el-form-item>
          <el-form-item label="课程描述">
            <el-input v-model="resourceForm.description" type="textarea" rows="4" placeholder="请输入课程详细描述（选填）" />
          </el-form-item>
          <el-form-item label="所属学科" prop="subject" required>
            <el-select v-model="resourceForm.subject" placeholder="请选择学科" style="width: 100%">
              <el-option v-for="i in 9" :key="i" :label="['语文','数学','英语','物理','化学','生物学','思想政治','历史','地理'][i-1]" :value="i" />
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
          <el-form-item label="封面图片">
            <el-upload ref="coverUploadRef" action="#" :auto-upload="false" :limit="1"
                       :on-change="handleCoverChange" :on-remove="handleCoverRemove"
                       accept=".jpg,.jpeg,.png" list-type="picture-card">
              <el-icon><Plus /></el-icon>
            </el-upload>
          </el-form-item>
          <el-form-item label="状态">
            <el-radio-group v-model="resourceForm.status">
              <el-radio label="published">立即发布</el-radio>
              <el-radio label="draft">保存为草稿</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-form>

        <div class="step-footer">
          <el-button type="primary" @click="nextStep" size="large">下一步：添加章节</el-button>
        </div>
      </div>

      <!-- 第2步：添加章节（不变，略微精简） -->
      <div v-if="currentStep === 1">
        <div class="section-header">
          <span>课程章节列表（共 {{ sections.length }} 章）</span>
          <el-button type="primary" @click="addSection" icon="Plus">添加章节</el-button>
        </div>
        <el-table :data="sections" border>
          <el-table-column label="序号" width="60" type="index" />
          <el-table-column label="章节标题" min-width="280">
            <template #default="{ row }"><el-input v-model="row.sectionTitle" size="small" /></template>
          </el-table-column>
          <el-table-column label="视频" min-width="260">
            <template #default="{ row, $index }">
              <el-upload :auto-upload="false" :limit="1" accept=".mp4,.avi,.mov"
                         :on-change="(file) => handleVideoChange(file, $index)">
                <el-button type="primary" size="small" icon="Upload">上传视频</el-button>
                <div class="file-name" v-if="row.videoFile">{{ row.videoFile.name }}</div>
              </el-upload>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="160" align="center">
            <template #default="{ $index }">
              <el-button link type="primary" size="small" @click="moveUp($index)" :disabled="$index===0">上移</el-button>
              <el-button link type="primary" size="small" @click="moveDown($index)" :disabled="$index===sections.length-1">下移</el-button>
              <el-button link type="danger" size="small" @click="removeSection($index)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <div class="step-footer">
          <el-button @click="prevStep" size="large">上一步</el-button>
          <el-button type="primary" @click="nextStep" size="large" :disabled="sections.length===0">下一步：章节附件</el-button>
        </div>
      </div>

      <!-- 第3步：章节附件（新增文件大小单位转换） -->
      <div v-if="currentStep === 2">
        <div class="section-header">
          <span>为章节添加附件</span>
          <el-select
              v-model="selectedSectionIndex"
              placeholder="请选择章节"
              style="width: 320px;"
              @change="loadAttachments"
              clearable
          >
            <el-option
                v-for="(s, i) in sections"
                :key="i"
                :label="s.sectionTitle || `第${i+1}章`"
                :value="i"
            />
          </el-select>
        </div>

        <div v-if="selectedSectionIndex !== null" class="attachment-area">
          <el-upload
              action="#"
              :auto-upload="false"
              :multiple="true"
              :limit="10"
              :on-change="handleAttachmentChange"
              accept=".pdf,.doc,.docx,.ppt,.pptx,.zip,.rar"
          >
            <el-button type="primary" icon="Upload">上传附件</el-button>
          </el-upload>

          <el-table :data="currentAttachments" border style="margin-top: 16px;">
            <el-table-column label="文件名" prop="name" />
            <el-table-column label="大小" width="120">
              <template #default="{ row }">
                {{ formatFileSize(row.size) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="100" align="center">
              <template #default="{ $index }">
                <el-button type="danger" link @click="removeCurrentAttachment($index)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <div v-else class="empty-tip">
          请先在上方选择要添加附件的章节
        </div>

        <div class="step-footer">
          <el-button @click="prevStep" size="large">上一步</el-button>
          <el-button type="primary" @click="nextStep" size="large">下一步：章节练习</el-button>
        </div>
      </div>

      <!-- 第4步：章节练习（支持手动 + 文件上传两种方式） -->
      <div v-if="currentStep === 3">
        <div class="section-header">
          <span>章节练习（chapter_practice）</span>
          <el-select v-model="selectedSectionForPractice" placeholder="请选择章节" style="width: 300px;">
            <el-option v-for="(s,i) in sections" :key="i" :label="s.sectionTitle || `第${i+1}章`" :value="i" />
          </el-select>
        </div>

        <div v-if="selectedSectionForPractice !== null" class="exercise-set-area">
          <el-radio-group v-model="chapterCreateMode" style="margin-bottom: 16px;">
            <el-radio label="manual">手动添加习题</el-radio>
            <el-radio label="file">Excel 文件批量导入</el-radio>
          </el-radio-group>

          <el-button type="primary" icon="Plus" @click="createChapterExerciseSet">创建该章节的练习集</el-button>

          <!-- 已创建的章节练习集列表 -->
          <div v-for="(set, idx) in chapterExerciseSets" :key="idx" class="set-card">
            <el-card shadow="never">
              <template #header>
                <div class="set-header">
                  <span>章节练习 {{ idx + 1 }}：{{ set.title || '未命名' }}</span>
                  <el-button type="danger" size="small" @click="removeChapterExerciseSet(idx)">删除练习集</el-button>
                </div>
              </template>

              <!-- 手动模式 -->
              <div v-if="set.createMode === 'manual'">
                <ExerciseListPanel
                    :exercises="set.exercises || []"
                    @update:exercises="(list) => set.exercises = list"
                    @add-exercise="(ex) => openExerciseDialog('chapter', idx, ex)"
                />
              </div>

              <!-- Excel 文件导入模式（新增上传按钮） -->
              <div v-else class="file-upload-mode">
                <el-upload
                    action="#"
                    :auto-upload="false"
                    :limit="1"
                    :on-change="(file) => handleChapterExcelChange(file, idx)"
                    accept=".xlsx,.xls"
                >
                  <el-button type="primary" icon="Upload" size="small">选择 Excel 文件</el-button>
                  <template #tip>
                    <div class="el-upload__tip">支持标准习题导入模板（单文件）</div>
                  </template>
                </el-upload>

                <div class="file-info" v-if="set.excelFile">
                  已选择文件：{{ set.excelFile.name }}
                </div>
                <div class="file-info" v-else>
                  尚未选择 Excel 文件
                </div>
              </div>
            </el-card>
          </div>
        </div>

        <div class="step-footer">
          <el-button @click="prevStep" size="large">上一步</el-button>
          <el-button type="primary" @click="nextStep" size="large">下一步：结课测试</el-button>
        </div>
      </div>

      <!-- 第5步：结课测试（同样支持手动 + 文件上传） -->
      <div v-if="currentStep === 4">
        <div class="panel-header">
          <h3>课程结课测试</h3>
        </div>

        <el-button v-if="!endExerciseSet" type="primary" icon="Plus" size="large" @click="createEndExerciseSet">
          创建结课测试
        </el-button>

        <div v-else class="set-card">
          <el-card>
            <template #header>
              <div class="set-header">
                <span>结课测试：{{ endExerciseSet.title }}</span>
                <el-button type="danger" size="small" @click="removeEndExerciseSet">删除结课测试</el-button>
              </div>
            </template>

            <el-radio-group v-model="endCreateMode" style="margin-bottom: 16px;">
              <el-radio label="manual">手动添加习题</el-radio>
              <el-radio label="file">Excel 文件批量导入</el-radio>
            </el-radio-group>

            <div v-if="endCreateMode === 'manual'">
              <ExerciseListPanel
                  :exercises="endExerciseSet.exercises"
                  @update:exercises="(list) => endExerciseSet.exercises = list"
                  @add-exercise="(ex) => openExerciseDialog('end', -1, ex)"
              />
            </div>
            <div v-else>
              <el-upload action="#" :auto-upload="false" :limit="1" accept=".xlsx,.xls"
                         :on-change="handleEndExcelChange">
                <el-button type="primary" icon="Upload">上传 Excel 文件</el-button>
              </el-upload>
            </div>
          </el-card>
        </div>

        <div class="step-footer">
          <el-button @click="prevStep" size="large">上一步</el-button>
          <el-button type="primary" :loading="submitting" @click="submitCourse" size="large" style="width: 220px;">
            确认提交课程
          </el-button>
        </div>
      </div>
    </div>

    <!-- 复用习题编辑弹窗 -->
    <ExerciseEditDialog
        :visible="showExerciseDialog"
        :exercise="currentEditingExercise"
        @update:visible="showExerciseDialog = $event"
        @save="handleExerciseSave"
    />
  </div>
</template>

<script setup>
import { ref, reactive, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

import ExerciseListPanel from '../../components/ExerciseListPanel.vue'
import ExerciseEditDialog from '../../components/ExerciseEditDialog.vue'

const currentStep = ref(0)
const submitting = ref(false)

// 第1步表单
const resourceFormRef = ref(null)
const coverUploadRef = ref(null)

const resourceForm = reactive({
  title: '',
  description: '',
  subject: null,
  difficulty: 'medium',
  status: 'published',
  coverImage: null
})

const resourceRules = {
  title: [{ required: true, message: '请输入课程标题', trigger: 'blur' }],
  subject: [{ required: true, message: '请选择学科', trigger: 'change' }],
  difficulty: [{ required: true, message: '请选择难度', trigger: 'change' }]
}

// 第2步：章节列表
const sections = ref([])   // 每个元素包含：sectionTitle, videoFile, sectionOrder, tempId

// 第3步：附件相关
const selectedSectionIndex = ref(null)
const allAttachments = ref(new Map())

// 第4步：章节练习（chapter_practice）
const selectedSectionForPractice = ref(null)
const chapterCreateMode = ref('file')
const chapterExerciseSets = ref([])   // [{title, description, durationMinutes, exercises: [], sectionIndex}]

// 第5步：结课测试（course_end）
const endExerciseSet = ref(null)   // {title, description, durationMinutes, exercises: []}
const endCreateMode = ref('file')

const showExerciseDialog = ref(false)
const currentEditingExercise = ref(null)
const currentSetType = ref('')        // 'chapter' 或 'end'
const currentSetIndex = ref(-1)

watch(currentStep, () => {
  if (currentStep.value !== 4 && !endExerciseSet.value) {
    endCreateMode.value = 'file'
  }
})

// ==================== 通用步骤控制 ====================
const nextStep = async () => {
  if (currentStep.value === 0) {
    const valid = await resourceFormRef.value?.validate()
    if (!valid) return
    if (sections.value.length === 0) addSection()
  }
  currentStep.value++
}

const prevStep = () => {
  currentStep.value--
}

// ==================== 第1步：封面处理 ====================
const handleCoverChange = (file) => { resourceForm.coverImage = file.raw }
const handleCoverRemove = () => { resourceForm.coverImage = null }

// ==================== 第2步：章节操作 ====================
const addSection = () => {
  sections.value.push({
    tempId: Date.now(),
    sectionTitle: '',
    videoFile: null,
    sectionOrder: sections.value.length + 1
  })
}

const handleVideoChange = (file, index) => {
  sections.value[index].videoFile = file.raw
}

const handleVideoRemove = (index) => {
  sections.value[index].videoFile = null
}

const removeSection = (index) => {
  sections.value.splice(index, 1)
  // 重新排序
  sections.value.forEach((s, i) => s.sectionOrder = i + 1)
}

const moveUp = (index) => {
  if (index <= 0) return
  const temp = sections.value[index]
  sections.value[index] = sections.value[index - 1]
  sections.value[index - 1] = temp
  sections.value.forEach((s, i) => s.sectionOrder = i + 1)
}

const moveDown = (index) => {
  if (index >= sections.value.length - 1) return
  const temp = sections.value[index]
  sections.value[index] = sections.value[index + 1]
  sections.value[index + 1] = temp
  sections.value.forEach((s, i) => s.sectionOrder = i + 1)
}

// ==================== 第3步：章节附件 ====================
const handleAttachmentChange = (file) => {
  if (selectedSectionIndex.value === null) {
    ElMessage.warning('请先选择章节')
    return
  }
  const currentFiles = allAttachments.value.get(selectedSectionIndex.value) || []
  currentFiles.push(file.raw)
  allAttachments.value.set(selectedSectionIndex.value, [...currentFiles])
}

const formatFileSize = (bytes) => {
  if (!bytes) return '0 KB'
  if (bytes < 1024) return bytes + ' B'
  if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' KB'
  return (bytes / (1024 * 1024)).toFixed(1) + ' MB'
}

const removeCurrentAttachment = (index) => {
  if (selectedSectionIndex.value === null) return
  const files = allAttachments.value.get(selectedSectionIndex.value) || []
  files.splice(index, 1)
  allAttachments.value.set(selectedSectionIndex.value, files)
}

const currentAttachments = computed(() => {
  if (selectedSectionIndex.value === null) return []
  return allAttachments.value.get(selectedSectionIndex.value) || []
})

const loadAttachments = () => {
}

const handleChapterExcelChange = (file, setIndex) => {
  if (chapterExerciseSets.value[setIndex]) {
    chapterExerciseSets.value[setIndex].excelFile = file.raw
    ElMessage.success(`已选择文件：${file.name}`)
  }
}

const createChapterExerciseSet = () => {
  if (selectedSectionForPractice.value === null) {
    ElMessage.warning('请先选择章节')
    return
  }
  chapterExerciseSets.value.push({
    title: `第${selectedSectionForPractice.value + 1}章 练习`,
    createMode: chapterCreateMode.value,
    exercises: chapterCreateMode.value === 'manual' ? [] : null,
    excelFile: null,                    // 重要：初始化
    sectionIndex: selectedSectionForPractice.value
  })
}

const removeChapterExerciseSet = (index) => {
  ElMessageBox.confirm('确定删除该章节练习集吗？', '提示', { type: 'warning' })
      .then(() => chapterExerciseSets.value.splice(index, 1))
}

const createEndExerciseSet = () => {
  endExerciseSet.value = {
    title: '课程结课测试',
    createMode: endCreateMode.value || 'file',
    exercises: endCreateMode.value === 'manual' ? [] : null,
    excelFile: null
  }
}

const removeEndExerciseSet = () => {
  ElMessageBox.confirm('确定删除结课测试吗？', '提示', { type: 'warning' })
      .then(() => { endExerciseSet.value = null })
}

const handleEndExcelChange = (file) => {
  if (endExerciseSet.value) endExerciseSet.value.excelFile = file.raw
}

const openExerciseDialog = (type, setIdx, exercise = null) => {
  currentSetType.value = type
  currentSetIndex.value = setIdx
  currentEditingExercise.value = exercise ? { ...exercise } : null
  showExerciseDialog.value = true
}

const handleExerciseSave = (exerciseData) => {
  if (!exerciseData) return

  // 添加临时ID和题号（保证前端排序正确）
  if (!exerciseData.tempId) {
    exerciseData.tempId = Date.now()
  }
  if (!exerciseData.questionOrder) {
    exerciseData.questionOrder = 1
  }

  if (exerciseData.correctAnswer === undefined || exerciseData.correctAnswer === null) {
    if (exerciseData.correctAnswerStr) {
      exerciseData.correctAnswer = exerciseData.correctAnswerStr
    } else if (Array.isArray(exerciseData.correctAnswer)) {
      exerciseData.correctAnswer = exerciseData.correctAnswer.join(',')
    }
  }

  if (currentSetType.value === 'chapter') {
    const set = chapterExerciseSets.value[currentSetIndex.value]
    if (!set) {
      ElMessage.error('未找到对应的章节练习集')
      return
    }

    // 初始化 exercises 数组（防止未定义）
    if (!set.exercises) set.exercises = []

    if (currentEditingExercise.value?.tempId) {
      // 编辑模式
      const idx = set.exercises.findIndex(ex => ex.tempId === currentEditingExercise.value.tempId)
      if (idx !== -1) {
        set.exercises.splice(idx, 1, { ...exerciseData })
      }
    } else {
      // 新增模式
      exerciseData.questionOrder = set.exercises.length + 1
      set.exercises.push({ ...exerciseData })
    }

    ElMessage.success(currentEditingExercise.value ? '习题修改成功' : '习题添加成功')

  } else if (currentSetType.value === 'end' && endExerciseSet.value) {
    // 处理结课测试
    if (!endExerciseSet.value.exercises) endExerciseSet.value.exercises = []

    if (currentEditingExercise.value?.tempId) {
      const idx = endExerciseSet.value.exercises.findIndex(ex => ex.tempId === currentEditingExercise.value.tempId)
      if (idx !== -1) {
        endExerciseSet.value.exercises.splice(idx, 1, { ...exerciseData })
      }
    } else {
      exerciseData.questionOrder = endExerciseSet.value.exercises.length + 1
      endExerciseSet.value.exercises.push({ ...exerciseData })
    }

    ElMessage.success(currentEditingExercise.value ? '习题修改成功' : '习题添加成功')
  }

  // 关闭弹窗
  showExerciseDialog.value = false
  currentEditingExercise.value = null
}

// ==================== 最终提交 ====================
const submitCourse = async () => {
  // 基础校验
  if (!resourceForm.title || !resourceForm.subject || !resourceForm.difficulty) {
    ElMessage.error('请完善课程基本信息')
    currentStep.value = 0
    return
  }

  if (sections.value.length === 0) {
    ElMessage.error('请至少添加一个章节')
    currentStep.value = 1
    return
  }

  submitting.value = true

  const formData = new FormData()

  // ==================== 1. 课程基本信息 ====================
  formData.append('title', resourceForm.title)
  formData.append('description', resourceForm.description || '')
  formData.append('subject', resourceForm.subject)
  formData.append('difficulty', resourceForm.difficulty)
  formData.append('status', resourceForm.status || 'published')

  if (resourceForm.coverImage) {
    formData.append('coverImage', resourceForm.coverImage)
  }

  // ==================== 2. 章节信息（包含视频文件） ====================
  const sectionList = sections.value.map((section, index) => ({
    sectionTitle: section.sectionTitle || `第${index + 1}章`,
    sectionOrder: section.sectionOrder || index + 1,
    // videoFile 单独上传，下面会 append
  }))

  formData.append('sections', JSON.stringify(sectionList))

  // 追加所有章节视频文件（后端按顺序接收）
  sections.value.forEach((section, index) => {
    if (section.videoFile) {
      formData.append('videoFiles', section.videoFile)   // 后端可通过索引或文件名关联
    }
  })

  // ==================== 3. 章节附件（带 sectionIndex 标记） ====================
  const allAttachmentsList = []

  // 这里假设 currentAttachments 是当前选中章节的，实际开发中建议把所有章节的附件都收集到统一数组
  // 为简化演示，这里仅处理当前选中章节（推荐后续改成全局 allAttachments）
  if (selectedSectionIndex.value !== null && currentAttachments.value.length > 0) {
    currentAttachments.value.forEach((file, fileIndex) => {
      formData.append('attachmentFiles', file)
      allAttachmentsList.push({
        sectionIndex: selectedSectionIndex.value,
        fileIndex: fileIndex,           // 后端根据顺序匹配
        fileName: file.name
      })
    })
  }
  if (allAttachmentsList.length > 0) {
    formData.append('attachmentsInfo', JSON.stringify(allAttachmentsList))
  }

  // ==================== 4. 章节练习（chapter_practice） ====================
  const chapterSetsData = chapterExerciseSets.value.map((set, idx) => ({
    title: set.title || `第${set.sectionIndex + 1}章 练习`,
    description: set.description || '',
    durationMinutes: set.durationMinutes || 45,
    setType: 'chapter_practice',
    sectionIndex: set.sectionIndex,          // 关联到哪个章节
    createMode: set.createMode,
    exercises: set.createMode === 'manual'
        ? set.exercises.map(ex => ({
          exerciseType: ex.exerciseType,
          title: ex.title || '',
          content: ex.content,
          options: ex.options || [],
          correctAnswer: ex.correctAnswer,
          answerAnalysis: ex.answerAnalysis || '',
          score: Number(ex.score) || 5,
          difficulty: ex.difficulty || 'medium'
        }))
        : null   // 文件模式由后端解析Excel
  }))

  formData.append('chapterExerciseSets', JSON.stringify(chapterSetsData))

  // 追加章节练习的 Excel 文件（如果有）
  chapterExerciseSets.value.forEach((set, idx) => {
    if (set.createMode === 'file' && set.excelFile) {
      formData.append('chapterExcelFiles', set.excelFile)
    }
  })

  // ==================== 5. 结课测试（course_end） ====================
  if (endExerciseSet.value) {
    const endData = {
      title: endExerciseSet.value.title || '课程结课测试',
      description: endExerciseSet.value.description || '',
      durationMinutes: endExerciseSet.value.durationMinutes || 60,
      setType: 'course_end',
      createMode: endExerciseSet.value.createMode || 'file',
      exercises: endExerciseSet.value.createMode === 'manual'
          ? endExerciseSet.value.exercises.map(ex => ({
            exerciseType: ex.exerciseType,
            title: ex.title || '',
            content: ex.content,
            options: ex.options || [],
            correctAnswer: ex.correctAnswer,
            answerAnalysis: ex.answerAnalysis || '',
            score: Number(ex.score) || 5,
            difficulty: ex.difficulty || 'medium'
          }))
          : null
    }

    formData.append('endExerciseSet', JSON.stringify(endData))

    // 只有 file 模式才上传 Excel 文件
    if (endExerciseSet.value.createMode === 'file' && endExerciseSet.value.excelFile) {
      formData.append('endExcelFile', endExerciseSet.value.excelFile)
    }
  }

  try {
    const res = await request({
      url: '/api/teacher/course/create',
      method: 'POST',
      data: formData,
      headers: { 'Content-Type': 'multipart/form-data' }
    })

    if (res.code === 200) {
      ElMessage.success(res.msg || '课程创建成功！')
      // 可选择是否重置表单或跳转到课程列表
      // resetAll()
    } else {
      ElMessage.error(res.msg || '创建失败')
    }
  } catch (error) {
    console.error(error)
    ElMessage.error('网络异常，请稍后重试')
  } finally {
    submitting.value = false
  }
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

.file-upload-mode {
  margin-top: 12px;
}

.file-info {
  margin-top: 8px;
  font-size: 13px;
  color: #409eff;
}
</style>