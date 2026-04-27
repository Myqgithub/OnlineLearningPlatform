<template>
  <div class="question-edit">
    <!-- 题干内容 -->
    <div class="question-content" v-html="question.content || ''"></div>

    <div v-if="qType === 1">
      <el-radio-group v-model="answer.userAnswer" @change="markCompleted" class="option-group">
        <el-radio
            v-for="opt in parsedOptions"
            :key="opt.prefix"
            :value="opt.prefix"
            class="option-item-component"
        >
          <span class="prefix">{{ opt.prefix }}.</span>
          <span v-html="opt.content || ''"></span>
        </el-radio>
      </el-radio-group>
    </div>

    <div v-else-if="qType === 2">
      <el-checkbox-group v-model="answer.userAnswerArray" @change="markCompleted" class="option-group">
        <el-checkbox
            v-for="opt in parsedOptions"
            :key="opt.prefix"
            :value="opt.prefix"
            class="option-item-component"
        >
          <span class="prefix">{{ opt.prefix }}.</span>
          <span v-html="opt.content || ''"></span>
        </el-checkbox>
      </el-checkbox-group>
    </div>

    <div v-else-if="qType === 4">
      <div v-for="i in blankCount" :key="i" class="fill-blank-item">
        <el-input
            v-model="answer.userAnswerArray[i - 1]"
            :placeholder="`请输入第 ${i} 空的答案`"
            @input="markCompleted"
            clearable
        >
          <template #prepend>第 {{ i }} 空</template>
        </el-input>
      </div>
    </div>

    <!-- 主观题 -->
    <div v-else-if="qType === 5">
      <el-input
          v-model="answer.content"
          type="textarea"
          rows="6"
          placeholder="请在此输入你的答案..."
          @change="markCompleted"
      />
    </div>
  </div>
</template>

<script setup>
import { defineProps, defineEmits, computed, watch } from 'vue'

const props = defineProps({
  question: { type: Object, required: true },
  answer: {
    type: Object,
    required: true,
    default: () => ({
      exerciseId: null,
      questionOrder: null,
      userAnswer: null,
      userAnswerArray: [],
      content: '',
      completed: false
    })
  },
  qType: { type: Number, required: true }
})

const emit = defineEmits(['update:completed'])

const blankCount = computed(() => {
  if (props.qType !== 4) return 0;

  const answerStr = props.question.correctAnswer;
  if (!answerStr) return 0;

  try {
    // 兼容处理：如果是字符串形式的 "2,3"
    if (typeof answerStr === 'string') {
      // 排除 JSON 字符串的情况，如果是纯字符串则按逗号分割
      if (answerStr.startsWith('[') || answerStr.startsWith('{')) {
        const parsed = JSON.parse(answerStr);
        return Array.isArray(parsed) ? parsed.length : 1;
      }
      return answerStr.split(',').filter(s => s.trim() !== '').length;
    }
    // 如果后端直接返回了数组
    if (Array.isArray(answerStr)) return answerStr.length;
  } catch (e) {
    return 1;
  }
  return 1;
})

const parsedOptions = computed(() => {
  if (!props.question.options) return []
  try {
    const raw = typeof props.question.options === 'string'
        ? JSON.parse(props.question.options)
        : props.question.options

    if (!Array.isArray(raw)) return []

    // 重点：将数据标准化。如果元素是字符串，自动生成 A, B, C 前缀
    return raw.map((item, index) => {
      if (typeof item === 'string') {
        return {
          prefix: String.fromCharCode(65 + index), // 生成 A, B, C...
          content: item
        }
      }
      // 如果已经是对象格式（如填空题的 {"label": ""}），则尝试兼容处理
      if (typeof item === 'object' && item !== null) {
        return {
          prefix: item.prefix || String.fromCharCode(65 + index),
          content: item.content || item.label || ''
        }
      }
      return item
    })
  } catch (e) {
    console.error('选项解析失败:', e)
    return []
  }
})

const markCompleted = () => {
  // 简单的逻辑判断：是否有值输入
  const hasValue = props.answer.userAnswer ||
      (props.answer.userAnswerArray && props.answer.userAnswerArray.some(v => v)) ||
      props.answer.content;

  if (hasValue) {
    props.answer.completed = true
    emit('update:completed', true)
  }
}

watch(() => blankCount.value, (newCount) => {
  if (props.qType === 4 && (!props.answer.userAnswerArray || props.answer.userAnswerArray.length !== newCount)) {
    props.answer.userAnswerArray = new Array(newCount).fill('');
  }
}, { immediate: true })
</script>

<style lang="scss" scoped>
.question-edit {
  .question-title {
    font-size: 17px;
    font-weight: 600;
    color: #303133;
    flex: 1;
  }

  .question-score {
    color: #f56c6c;
    font-size: 16px;
    font-weight: 500;
    white-space: nowrap;
  }

  .question-content {
    font-size: 16px;
    line-height: 1.7;
    margin-bottom: 24px;
    color: #606266;
    padding-bottom: 12px;
    border-bottom: 1px dashed #ebeef5;
  }

  .option-item {
    display: block;
    margin: 14px 0;
    font-size: 15.5px;
  }

  .prefix {
    color: #409eff;
    font-weight: 600;
    margin-right: 12px;
    min-width: 28px;
    display: inline-block;
  }

  .fill-blank-item {
    margin-bottom: 14px;
  }
}
</style>