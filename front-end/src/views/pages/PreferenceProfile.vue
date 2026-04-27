<template>
  <div class="preference-page">
    <el-card class="card">
      <template #header>
        <div class="card-header">
          <span>学习偏好填写</span>
          <span class="tip">首次登录请先完成偏好问卷，系统将据此推荐学习资源</span>
        </div>
      </template>

      <el-form :model="form" :rules="rules" ref="formRef" label-width="140px">
        <el-form-item label="年级" prop="grade">
          <el-select v-model="form.grade" placeholder="请选择年级" @change="onGradeChange">
            <el-option label="高一" value="G1" />
            <el-option label="高二" value="G2" />
            <el-option label="高三" value="G3" />
          </el-select>
        </el-form-item>

        <el-form-item label="选科类型">
          <el-input v-model="subjectSelectionTypeText" disabled />
        </el-form-item>

        <el-form-item label="选科（6选3）" prop="selectedSubjects">
          <el-select
              v-model="form.selectedSubjects"
              multiple
              :multiple-limit="3"
              placeholder="请选择3门"
              style="width: 100%"
          >
            <el-option label="物理" value="PHYSICS" />
            <el-option label="化学" value="CHEMISTRY" />
            <el-option label="生物学" value="BIOLOGY" />
            <el-option label="思想政治" value="POLITICS" />
            <el-option label="历史" value="HISTORY" />
            <el-option label="地理" value="GEOGRAPHY" />
          </el-select>
        </el-form-item>

        <el-form-item label="偏好资源形式" prop="preferredResourceTypes">
          <el-checkbox-group v-model="form.preferredResourceTypes">
            <el-checkbox value="VIDEO">视频课程</el-checkbox>
            <el-checkbox value="EXERCISE">习题练习</el-checkbox>
            <el-checkbox value="DOCUMENT">文档资料</el-checkbox>
          </el-checkbox-group>
        </el-form-item>

        <el-form-item label="基础水平" prop="basicLevel">
          <el-radio-group v-model="form.basicLevel">
            <el-radio value="LOW">薄弱</el-radio>
            <el-radio value="MEDIUM">中等</el-radio>
            <el-radio value="HIGH">良好</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="偏好题型" prop="preferredQuestionTypes">
          <el-checkbox-group v-model="form.preferredQuestionTypes">
            <el-checkbox value="SINGLE_CHOICE">单选</el-checkbox>
            <el-checkbox value="MULTIPLE_CHOICE">多选</el-checkbox>
            <el-checkbox value="UNCERTAIN_CHOICE">不定项</el-checkbox>
            <el-checkbox value="FILL_BLANK">填空</el-checkbox>
            <el-checkbox value="SUBJECTIVE">主观题</el-checkbox>
          </el-checkbox-group>
        </el-form-item>

        <el-form-item label="学习习惯" prop="studyHabit">
          <el-select v-model="form.studyHabit" placeholder="请选择学习习惯" @change="onStudyHabitChange">
            <el-option label="晨间学习型" value="MORNING" />
            <el-option label="下午学习型" value="AFTERNOON" />
            <el-option label="晚间学习型" value="EVENING" />
            <el-option label="周末集中学习型" value="WEEKEND_INTENSIVE" />
            <el-option label="均衡学习型" value="BALANCED" />
          </el-select>
        </el-form-item>

        <el-form-item label="活跃时间段" prop="activeTimeSlot">
          <el-select v-model="form.activeTimeSlot" placeholder="请选择活跃时间段">
            <el-option label="6-8" value="6-8" />
            <el-option label="8-12" value="8-12" />
            <el-option label="14-18" value="14-18" />
            <el-option label="19-23" value="19-23" />
          </el-select>
        </el-form-item>

        <el-form-item label="平均每日学习时长" prop="avgDailyDuration">
          <el-select v-model="form.avgDailyDuration" placeholder="请选择每日时长">
            <el-option label="1小时及以下" value="<=1H" />
            <el-option label="1-2小时" value="1-2H" />
            <el-option label="2-4小时" value="2-4H" />
            <el-option label="4-6小时" value="4-6H" />
            <el-option label="6小时及以上" value=">=6H" />
          </el-select>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="submitPreference">保存学习偏好</el-button>
          <el-button @click="skipNow">暂不填写，进入首页</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import {computed, reactive, ref} from "vue";
import request from "@/utils/request";
import {ElMessage} from "element-plus";
import router from "@/router";

const formRef = ref()
const submitting = ref(false)

const form = reactive({
  grade: null,
  subjectSelectionType: null,
  selectedSubjects: [],
  basicLevel: null,
  preferredResourceTypes: [],
  preferredQuestionTypes: [],
  studyHabit: null,
  activeTimeSlot: null,
  avgDailyDuration: null
})

const subjectSelectionTypeText = computed(() => {
  if (form.subjectSelectionType === 'EXPECTED') return '预期选科（高一）'
  if (form.subjectSelectionType === 'CONFIRMED') return '已确定选科（高二/高三）'
  return '请先选择年级'
})

const rules = {
  grade: [{required: true, message: '请选择年级', trigger: 'change'}],
  selectedSubjects: [{
    validator: (_, value, callback) => {
      if (!value || value.length !== 3) callback(new Error('必须且只能选择3门科目'))
      else callback()
    },
    trigger: 'change'
  }],
  preferredResourceTypes: [{
    validator: (_, value, callback) => {
      if (!value || value.length < 1) callback(new Error('请至少选择一种资源形式'))
      else callback()
    },
    trigger: 'change'
  }],
  basicLevel: [{required: true, message: '请选择基础水平', trigger: 'change'}],
  preferredQuestionTypes: [{
    validator: (_, value, callback) => {
      if (!value || value.length < 1) {
        callback(new Error('请至少选择一种偏好题型'))
      } else {
        callback()
      }
    },
    trigger: 'change'
  }],
  studyHabit: [{required: true, message: '请选择学习习惯', trigger: 'change'}],
  activeTimeSlot: [{required: true, message: '请选择活跃时间段', trigger: 'change'}],
  avgDailyDuration: [{
    required: true,
    message: '请选择平均每日学习时长',
    trigger: 'change'
  }]
}

const onStudyHabitChange = (habit) => {
  if (habit === 'MORNING') {
    form.activeTimeSlot = '6-8'
    form.avgDailyDuration = '1-2H'
  } else if (habit === 'AFTERNOON') {
    form.activeTimeSlot = '14-18'
    form.avgDailyDuration = '2-4H'
  } else if (habit === 'EVENING') {
    form.activeTimeSlot = '19-23'
    form.avgDailyDuration = '2-4H'
  } else if (habit === 'WEEKEND_INTENSIVE') {
    form.activeTimeSlot = '8-12'
    form.avgDailyDuration = '4-6H'
  } else if (habit === 'BALANCED') {
    form.activeTimeSlot = '14-18'
    form.avgDailyDuration = '1-2H'
  }
}

const onGradeChange = (grade) => {
  form.subjectSelectionType = grade === 'G1' ? 'EXPECTED' : 'CONFIRMED'
}

const loadPreferenceDetail = async () => {
  const res = await request.get('/api/student/preference/detail')
  if (res.code !== 200 || !res.data) return
  form.grade = res.data.grade
  form.subjectSelectionType = res.data.subjectSelectionType
  form.selectedSubjects = res.data.selectedSubjects || []
  form.basicLevel = res.data.basicLevel
  form.preferredResourceTypes = res.data.preferredResourceTypes || []
  form.preferredQuestionTypes = res.data.preferredQuestionTypes || []
  form.studyHabit = res.data.studyHabit
  form.activeTimeSlot = res.data.activeTimeSlot
  form.avgDailyDuration = res.data.avgDailyDuration
}

const submitPreference = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      const payload = {
        grade: form.grade,
        subjectSelectionType: form.subjectSelectionType,
        selectedSubjects: form.selectedSubjects,
        basicLevel: form.basicLevel,
        preferredResourceTypes: form.preferredResourceTypes,
        preferredQuestionTypes: form.preferredQuestionTypes,
        studyHabit: form.studyHabit,
        activeTimeSlot: form.activeTimeSlot,
        avgDailyDuration: form.avgDailyDuration
      }
      const res = await request.post('/api/student/preference/submit', payload)
      if (res.code === 200) {
        ElMessage.success('学习偏好保存成功')
        router.push('/student/home')
      } else {
        ElMessage.error(res.msg || '保存失败')
      }
    } finally {
      submitting.value = false
    }
  })
}

const skipNow = () => {
  router.push('/student/home')
}

loadPreferenceDetail().catch(() => {
  ElMessage.warning('偏好档案加载失败，请手动填写后保存')
})
</script>

<style scoped>
.preference-page {
  width: 100%;
  max-width: 1000px;
  margin: 30px auto;
}

.card-header {
  display: flex;
  flex-direction: column;
  gap: 6px;
  font-size: 18px;
  font-weight: 600;
}

.tip {
  font-size: 13px;
  font-weight: 400;
  color: #909399;
}

</style>
