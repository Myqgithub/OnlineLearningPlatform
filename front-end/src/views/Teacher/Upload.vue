<template>
  <div>
    <div class="header">
      上传学习资源（文件型 - 支持多个文件）
    </div>

    <div class="body">
      <el-form
          ref="resourceFormRef"
          :model="resourceForm"
          :rules="rules"
          label-width="130px"
          class="infoForm"
      >
        <!-- 资源标题 -->
        <el-form-item label="资源标题" prop="title">
          <el-input v-model="resourceForm.title" placeholder="请输入资源标题" clearable />
        </el-form-item>

        <!-- 资源描述 -->
        <el-form-item label="资源描述" prop="description">
          <el-input
              v-model="resourceForm.description"
              type="textarea"
              rows="4"
              placeholder="请输入资源描述（选填）"
          />
        </el-form-item>

        <!-- 学科 -->
        <el-form-item label="学科" prop="subject">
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

        <!-- 难度 -->
        <el-form-item label="难度" prop="difficulty">
          <el-select v-model="resourceForm.difficulty" placeholder="请选择难度" style="width: 100%">
            <el-option label="入门" value="beginner" />
            <el-option label="简单" value="easy" />
            <el-option label="中等" value="medium" />
            <el-option label="较难" value="hard" />
            <el-option label="困难" value="expert" />
          </el-select>
        </el-form-item>

        <!-- 文件类型 -->
        <el-form-item label="文件类型" prop="fileType">
          <el-select v-model="resourceForm.fileType" placeholder="请选择文件类型" style="width: 100%">
            <el-option label="PDF文档" value="pdf" />
            <el-option label="Word文档" value="docx" />
            <el-option label="PowerPoint" value="pptx" />
            <el-option label="视频文件" value="video" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>

        <!-- 预计学习时长 -->
        <el-form-item label="预计时长（分钟）" prop="durationMinutes">
          <el-input-number
              v-model="resourceForm.durationMinutes"
              :min="1"
              :max="9999"
              style="width: 100%"
              placeholder="请输入预计学习时长"
          />
        </el-form-item>

        <el-form-item label="封面图片" prop="coverImage">
          <el-upload
              ref="coverUploadRef"
              class="upload-demo"
              action="#"
              :auto-upload="false"
              :limit="1"
              :on-change="handleCoverChange"
              :on-remove="handleCoverRemove"
              accept=".jpg,.jpeg,.png"
              list-type="picture-card"
          >
            <el-icon><Plus /></el-icon>
            <template #tip>
              <div class="el-upload__tip">建议尺寸 800×450，推荐上传封面图片（可选）</div>
            </template>
          </el-upload>
        </el-form-item>

        <!-- 主文件（必选） -->
        <el-form-item label="主文件" prop="mainFile">
          <el-upload
              ref="mainUploadRef"
              class="upload-demo"
              action="#"
              :auto-upload="false"
              :limit="1"
              :on-change="handleMainFileChange"
              :on-remove="handleMainFileRemove"
              accept=".pdf,.doc,.docx,.ppt,.pptx"
          >
            <el-button type="primary" icon="Upload">选择主文件</el-button>
            <template #tip>
              <div class="el-upload__tip">主文件为学生主要学习的内容（必选）</div>
            </template>
          </el-upload>
        </el-form-item>

        <!-- 附加文件（可选，多选） -->
        <el-form-item label="附加文件">
          <el-upload
              ref="attachUploadRef"
              class="upload-demo"
              action="#"
              :auto-upload="false"
              :multiple="true"
              :limit="10"
              :on-change="handleAttachFilesChange"
              :on-remove="handleAttachFileRemove"
              accept=".pdf,.doc,.docx,.ppt,.pptx,.zip,.rar"
          >
            <el-button type="primary" icon="Upload">选择附加文件（可选）</el-button>
            <template #tip>
              <div class="el-upload__tip">可上传补充资料、习题、答案等（最多10个）</div>
            </template>
          </el-upload>
        </el-form-item>

        <!-- 提交按钮 -->
        <el-form-item>
          <el-button
              type="primary"
              :loading="submitting"
              @click="submitForm"
              style="width: 220px"
          >
            提交上传
          </el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const resourceFormRef = ref(null)
const coverUploadRef = ref(null)
const mainUploadRef = ref(null)
const attachUploadRef = ref(null)

const resourceForm = reactive({
  title: '',
  description: '',
  subject: null,
  difficulty: 'medium',
  fileType: '',
  durationMinutes: null,
  coverImage: null,
  mainFile: null,
  attachmentFiles: []   // 附加文件数组
})

const rules = {
  title: [{ required: true, message: '请输入资源标题', trigger: 'blur' }],
  subject: [{ required: true, message: '请选择学科', trigger: 'change' }],
  difficulty: [{ required: true, message: '请选择难度', trigger: 'change' }],
  fileType: [{ required: true, message: '请选择文件类型', trigger: 'change' }],
  durationMinutes: [{ required: true, message: '请输入预计学习时长', trigger: 'blur' }],
  mainFile: [{ required: true, message: '请选择主文件', trigger: 'change' }]
}

const submitting = ref(false)

// ==================== 文件处理 ====================
const handleCoverChange = (file) => {
  resourceForm.coverImage = file.raw
}

const handleCoverRemove = () => {
  resourceForm.coverImage = null
}

const handleMainFileChange = (file) => {
  resourceForm.mainFile = file.raw
}

const handleMainFileRemove = () => {
  resourceForm.mainFile = null
}

const handleAttachFilesChange = (file) => {
  resourceForm.attachmentFiles.push(file.raw)
}

const handleAttachFileRemove = (file) => {
  const index = resourceForm.attachmentFiles.findIndex(f => f.name === file.name)
  if (index > -1) {
    resourceForm.attachmentFiles.splice(index, 1)
  }
}

// ==================== 提交上传 ====================
const submitForm = async () => {
  await resourceFormRef.value.validate(async (valid) => {
    if (!valid) return
    if (!resourceForm.mainFile) {
      ElMessage.error('请选择主文件')
      return
    }

    submitting.value = true

    const formData = new FormData()
    formData.append('title', resourceForm.title)
    formData.append('description', resourceForm.description || '')
    formData.append('subject', resourceForm.subject)
    formData.append('difficulty', resourceForm.difficulty)
    formData.append('fileType', resourceForm.fileType)
    formData.append('durationMinutes', resourceForm.durationMinutes)
    formData.append('mainFile', resourceForm.mainFile)

    if (resourceForm.coverImage) {
      formData.append('coverImage', resourceForm.coverImage)
    }
    // 添加附加文件（如果有）
    if (resourceForm.attachmentFiles && resourceForm.attachmentFiles.length > 0) {
      resourceForm.attachmentFiles.forEach((file, index) => {
        formData.append('attachmentFiles', file)
      })
    }

    try {
      const res = await request({
        url: '/api/resource/uploadFileWithAttachments',
        method: 'POST',
        data: formData,
        headers: { 'Content-Type': 'multipart/form-data' }
      })

      if (res.code === 200) {
        ElMessage.success(res.msg || '资源上传成功！')
        resetForm()
      } else {
        ElMessage.error(res.msg || '上传失败')
      }
    } catch (error) {
      console.error(error)
      ElMessage.error('上传失败，请稍后重试')
    } finally {
      submitting.value = false
    }
  })
}

// 重置表单
const resetForm = () => {
  resourceFormRef.value?.resetFields()
  resourceForm.mainFile = null
  resourceForm.attachmentFiles = []
  coverUploadRef.value?.clearFiles()
  mainUploadRef.value?.clearFiles()
  attachUploadRef.value?.clearFiles()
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
  width: 48%;
  margin: 40px auto;
  padding: 30px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.el-upload__tip {
  font-size: 14px;
  color: #666;
  margin-top: 8px;
}
</style>