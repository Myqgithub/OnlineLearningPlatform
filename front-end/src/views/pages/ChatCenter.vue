<template>
  <div class="resource chat-container">
    <div class="center-content">
      <!-- 头部 -->
      <header>
        <div class="chat-header">
          <h1>DeepSeek-V4 学习助手</h1>
          <button @click="clearChat" class="clear-btn">清空对话</button>
        </div>
      </header>

      <!-- 消息列表 -->
      <div class="messages" ref="messagesRef">
        <div
            v-for="(msg, index) in visibleMessages"
            :key="index"
            :class="['message-item', msg.role]"
        >
          <img
              :src="msg.role === 'user' ? avatarUrl || defaultUserAvatar : deepseekAvatar"
              class="avatar"
              :alt="msg.role"
          />
          <div class="message-content">
            <div class="content" v-html="renderMarkdown(msg.content || '')"></div>

            <!-- 打字指示器 -->
            <span
                v-if="isLoading && msg.role === 'assistant' && index === visibleMessages.length - 1"
                class="typing-indicator"
            >▋</span>
          </div>
        </div>
      </div>

      <!-- 输入区域 -->
      <div class="input-area">
        <textarea
            v-model="inputMessage"
            @keydown.enter.exact.prevent="sendMessage"
            placeholder="输入消息，按 Enter 发送（Shift + Enter 换行）..."
            rows="1"
        ></textarea>
        <button
            @click="sendMessage"
            :disabled="isLoading || !inputMessage.trim()"
        >
          发送
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, nextTick, onMounted, computed } from 'vue'
import { Marked } from 'marked'
import markedKatex from 'marked-katex-extension'
import 'katex/dist/katex.min.css'
import systemPrompt from '@/prompts/chat-system-prompt.md?raw'

// ==================== Props ====================
const props = defineProps({
  avatarUrl: String
})

// ==================== 配置 ====================
const DEEPSEEK_API_KEY = 'sk-dd521a2bc5f141b18d2b70a3151eeb67'
// const MODEL = 'deepseek-chat'
const MODEL = 'deepseek-v4-flash'

const deepseekAvatar = new URL('@/assets/img/deepseek.svg', import.meta.url).href
const defaultUserAvatar = new URL('@/assets/img/default-user.svg', import.meta.url).href

// ==================== 数据 ====================
const allMessages = ref([
  {
    role: 'system',
    content: systemPrompt
  },
  {
    role: 'assistant',
    content: '你好！我是 DeepSeek-V4，有什么可以帮你的？'
  }
])

const inputMessage = ref('')
const isLoading = ref(false)
const messagesRef = ref(null)

// ==================== 只显示用户和助手消息 ====================
const visibleMessages = computed(() => {
  return allMessages.value.filter(msg => msg.role !== 'system')
})

// ==================== 配置 marked + KaTeX ====================
const markedInstance = new Marked()

markedInstance.use(
    markedKatex({
      throwOnError: false,
      displayMode: false,
      output: 'html',
      nonStandard: true
    })
)

// 预处理 AI 输出中的常见数学公式边界错误，提升 KaTeX 命中率
const normalizeMathContent = (text) => {
  let normalized = text

  // 把“\sin x$”这类只有结尾 $ 的写法补成 “$\sin x$”
  normalized = normalized.replace(/(^|[\s，。；、：(（])\\(sin|cos|tan|arcsin|arccos|arctan)\s+([^$，。；、\n]+)\$/g, '$1$$\\$2 $3$')

  // 把“$\\tan x”这类只有开头 $ 的写法补上结尾 $
  normalized = normalized.replace(/\$\\(sin|cos|tan|arcsin|arccos|arctan)\s+([^$，。；、\n]+)(?=($|[\s，。；、)）]))/g, '$$\\$1 $2$')

  // 如果整段只有奇数个单美元符号，给末尾补一个，避免整段公式失效
  const singleDollarCount = (normalized.match(/\$/g) || []).length
  if (singleDollarCount % 2 !== 0) {
    normalized += '$'
  }

  return normalized
}

// ==================== 关键修复：极致安全的 renderMarkdown ====================
const renderMarkdown = (content) => {
  // 多次防护：null、undefined、不是字符串、空字符串
  if (content == null || typeof content !== 'string' || content.trim() === '') {
    return ''
  }
  try {
    const normalizedContent = normalizeMathContent(content)
    return markedInstance.parse(normalizedContent)
  } catch (err) {
    console.warn('Markdown 渲染失败:', err)
    return content // 降级：直接显示原始文本，避免崩溃
  }
}

// ==================== 滚动到底部 ====================
const scrollToBottom = () => {
  nextTick(() => {
    if (messagesRef.value) {
      messagesRef.value.scrollTop = messagesRef.value.scrollHeight
    }
  })
}

// ==================== 流式发送消息 ====================
const sendMessage = async () => {
  if (!inputMessage.value.trim() || isLoading.value) return

  const userMsg = inputMessage.value.trim()

  allMessages.value.push({ role: 'user', content: userMsg })
  inputMessage.value = ''
  isLoading.value = true

  await scrollToBottom()

  allMessages.value.push({ role: 'assistant', content: '' })
  const assistantIndex = allMessages.value.length - 1

  try {
    const response = await fetch('https://api.deepseek.com/chat/completions', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${DEEPSEEK_API_KEY}`
      },
      body: JSON.stringify({
        model: MODEL,
        messages: allMessages.value,
        temperature: 0.7,
        max_tokens: 8192,
        stream: true
      })
    })

    if (!response.ok) throw new Error(`HTTP ${response.status}`)

    const reader = response.body.getReader()
    const decoder = new TextDecoder()
    let buffer = ''

    while (true) {
      const { done, value } = await reader.read()
      if (done) break

      buffer += decoder.decode(value, { stream: true })
      const lines = buffer.split('\n')
      buffer = lines.pop() || ''

      for (const line of lines) {
        const trimmed = line.trim()
        if (!trimmed || trimmed === 'data: [DONE]') continue

        if (trimmed.startsWith('data: ')) {
          try {
            const data = JSON.parse(trimmed.slice(6))
            const chunk = data.choices?.[0]?.delta?.content || ''
            if (chunk) {
              allMessages.value[assistantIndex].content += chunk
              await scrollToBottom()
            }
          } catch (e) {}
        }
      }
    }
  } catch (error) {
    console.error(error)
    const errMsg = error.message.includes('401') ? 'API Key 无效' : '请求失败，请稍后重试'
    allMessages.value[assistantIndex].content = `⚠️ ${errMsg}`
  } finally {
    isLoading.value = false
    await scrollToBottom()
  }
}

// 清空对话
const clearChat = () => {
  if (confirm('确定要清空所有对话吗？')) {
    allMessages.value = [
      {
        role: 'system',
        content: systemPrompt
      },
      {
        role: 'assistant',
        content: '对话已清空，有什么可以帮你的？'
      }
    ]
  }
}

onMounted(() => {
  scrollToBottom()
})
</script>

<style lang="scss" scoped>
@import "@/assets/css/common.scss";

.chat-container {
  width: 100%;
  min-height: 100vh;
  background-color: #f7f7f7;
  padding-bottom: 80px;
}

.center-content {
  width: 1200px;
  margin: 0 auto;
  padding-top: 30px;
}

.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 0;
  margin-bottom: 20px;

  h1 {
    font-size: 24px;
    color: #303133;
    margin: 0;
  }
}

.clear-btn {
  padding: 8px 16px;
  background: #f44336;
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;

  &:hover {
    background: #e53935;
  }
}

.messages {
  min-height: 500px;
  max-height: calc(100vh - 280px);
  overflow-y: auto;
  padding: 24px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  margin-bottom: 20px;
  display: flex;
  flex-direction: column;
  gap: 28px;
}

.message-item {
  display: flex;
  gap: 16px;
  max-width: 85%;

  &.user {
    align-self: flex-end;
    flex-direction: row-reverse;
  }

  .avatar {
    width: 46px;
    height: 46px;
    border-radius: 50%;
    object-fit: cover;
    flex-shrink: 0;
    border: 2px solid #f0f0f0;
  }

  .message-content {
    flex: 1;

    .content {
      background: #f8f9fa;
      padding: 14px 18px;
      border-radius: 12px;
      line-height: 1.65;
      font-size: 16px;
      box-shadow: 0 1px 4px rgba(0,0,0,0.06);
    }
  }

  &.user .message-content .content {
    background: #4a90e2;
    color: white;
    border-bottom-right-radius: 4px;
  }
}

/* 输入区域 */
.input-area {
  background: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  display: flex;
  gap: 12px;
}

.input-area textarea {
  flex: 1;
  resize: none;
  min-height: 54px;
  max-height: 160px;
  padding: 14px 18px;
  border: 1px solid #dcdfe6;
  border-radius: 8px;
  font-size: 16px;
  line-height: 1.5;
}

.input-area button {
  padding: 0 36px;
  background: linear-gradient(to right, #4a90e2, #357abd);
  color: white;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-size: 16px;
}

.input-area button:disabled {
  background: #a8a8a8;
  cursor: not-allowed;
}

/* 加载动画 */
.dot-loading {
  display: inline-block;
  animation: dot 1.4s steps(4, end) infinite;
}

@keyframes dot {
  0%   { content: '.'; }
  33%  { content: '..'; }
  66%  { content: '...'; }
}

.typing-indicator {
  color: #4a90e2;
  font-size: 18px;
  animation: blink 1.2s step-end infinite;
  margin-left: 4px;
}

@keyframes blink {
  50% { opacity: 0; }
}
</style>