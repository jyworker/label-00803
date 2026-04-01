<template>
  <div class="ai-chat">
    <!-- 侧边栏 - 对话列表 -->
    <aside class="chat-sidebar">
      <div class="sidebar-header">
        <el-button type="primary" class="new-chat-btn" @click="handleNewChat">
          <el-icon><Plus /></el-icon>新建对话
        </el-button>
      </div>
      
      <div class="conversation-list">
        <div
          v-for="conv in conversations"
          :key="conv.id"
          class="conversation-item"
          :class="{ active: currentConversationId === conv.id }"
          @click="selectConversation(conv)"
        >
          <el-icon><ChatLineRound /></el-icon>
          <span class="conv-title">{{ conv.title || '新对话' }}</span>
          <el-icon class="delete-btn" @click.stop="deleteConversation(conv)"><Delete /></el-icon>
        </div>
      </div>
    </aside>
    
    <!-- 主聊天区域 -->
    <main class="chat-main">
      <!-- 消息列表 -->
      <div class="message-list" ref="messageListRef">
        <template v-if="messages.length === 0">
          <div class="empty-state">
            <div class="empty-icon">
              <el-icon :size="64"><ChatDotRound /></el-icon>
            </div>
            <h2>Link AI 助手</h2>
            <p>有什么我可以帮助你的吗？</p>
            <div class="quick-prompts">
              <div class="prompt-item" v-for="prompt in quickPrompts" :key="prompt" @click="sendQuickPrompt(prompt)">
                {{ prompt }}
              </div>
            </div>
          </div>
        </template>
        
        <template v-else>
          <div
            v-for="msg in messages"
            :key="msg.id"
            class="message-item"
            :class="msg.role"
          >
            <div class="message-avatar">
              <el-icon v-if="msg.role === 'assistant'" :size="24"><Cpu /></el-icon>
              <el-avatar v-else :size="32">{{ userStore.userInfo?.nickname?.charAt(0) || 'U' }}</el-avatar>
            </div>
            <div class="message-content">
              <div class="message-text" v-html="formatMessage(msg.content)"></div>
              <div class="message-time">{{ formatTime(msg.createTime) }}</div>
            </div>
          </div>
        </template>
        
        <!-- 加载中 -->
        <div v-if="loading" class="message-item assistant">
          <div class="message-avatar">
            <el-icon :size="24"><Cpu /></el-icon>
          </div>
          <div class="message-content">
            <div class="typing-indicator">
              <span></span>
              <span></span>
              <span></span>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 输入区域 -->
      <div class="input-area">
        <div class="input-wrapper">
          <el-input
            v-model="inputMessage"
            type="textarea"
            :rows="1"
            :autosize="{ minRows: 1, maxRows: 4 }"
            placeholder="输入消息，按 Enter 发送..."
            @keydown.enter.exact.prevent="handleSend"
          />
          <el-button
            type="primary"
            class="send-btn"
            :disabled="!inputMessage.trim() || loading"
            @click="handleSend"
          >
            <el-icon><Promotion /></el-icon>
          </el-button>
        </div>
        <div class="input-tips">
          <span>按 Enter 发送，Shift + Enter 换行</span>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, nextTick } from 'vue'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { chat, getConversations, getConversationMessages, deleteConversation as deleteConv, Conversation, Message } from '@/api/ai'

const userStore = useUserStore()

const conversations = ref<Conversation[]>([])
const messages = ref<Message[]>([])
const currentConversationId = ref<number | undefined>()
const inputMessage = ref('')
const loading = ref(false)
const messageListRef = ref<HTMLElement>()

const quickPrompts = [
  '帮我写一段 Vue 3 组件代码',
  '解释一下 Spring Boot 的自动配置原理',
  '如何优化 MySQL 查询性能？',
  '给我推荐一些前端开发的最佳实践'
]

const fetchConversations = async () => {
  try {
    conversations.value = await getConversations()
  } catch (error) {
    console.error('获取对话列表失败', error)
  }
}

const selectConversation = async (conv: Conversation) => {
  currentConversationId.value = conv.id
  try {
    messages.value = await getConversationMessages(conv.id)
    scrollToBottom()
  } catch (error) {
    console.error('获取对话消息失败', error)
  }
}

const handleNewChat = () => {
  currentConversationId.value = undefined
  messages.value = []
}

const deleteConversation = async (conv: Conversation) => {
  try {
    await ElMessageBox.confirm('确定要删除这个对话吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteConv(conv.id)
    ElMessage.success('删除成功')
    
    if (currentConversationId.value === conv.id) {
      handleNewChat()
    }
    fetchConversations()
  } catch {
    // 取消
  }
}

const handleSend = async () => {
  const message = inputMessage.value.trim()
  if (!message || loading.value) return
  
  // 添加用户消息到列表
  const userMessage: Message = {
    id: Date.now(),
    conversationId: currentConversationId.value || 0,
    role: 'user',
    content: message,
    createTime: new Date().toISOString()
  }
  messages.value.push(userMessage)
  inputMessage.value = ''
  scrollToBottom()
  
  loading.value = true
  try {
    const response = await chat({
      conversationId: currentConversationId.value,
      message
    })
    
    // 添加 AI 回复
    const assistantMessage: Message = {
      id: Date.now() + 1,
      conversationId: currentConversationId.value || 0,
      role: 'assistant',
      content: response,
      createTime: new Date().toISOString()
    }
    messages.value.push(assistantMessage)
    
    // 刷新对话列表
    fetchConversations()
  } catch (error) {
    // 错误已在拦截器处理
    messages.value.pop() // 移除用户消息
  } finally {
    loading.value = false
    scrollToBottom()
  }
}

const sendQuickPrompt = (prompt: string) => {
  inputMessage.value = prompt
  handleSend()
}

const scrollToBottom = () => {
  nextTick(() => {
    if (messageListRef.value) {
      messageListRef.value.scrollTop = messageListRef.value.scrollHeight
    }
  })
}

const formatMessage = (content: string) => {
  // 简单的 Markdown 转换
  return content
    .replace(/```(\w*)\n([\s\S]*?)```/g, '<pre><code class="language-$1">$2</code></pre>')
    .replace(/`([^`]+)`/g, '<code>$1</code>')
    .replace(/\*\*([^*]+)\*\*/g, '<strong>$1</strong>')
    .replace(/\n/g, '<br>')
}

const formatTime = (time: string) => {
  return new Date(time).toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
}

onMounted(() => {
  fetchConversations()
})
</script>

<style lang="scss" scoped>
.ai-chat {
  display: flex;
  height: calc(100vh - #{$header-height} - #{$spacing-lg * 2});
  background: $bg-card;
  border: 1px solid $border-color;
  border-radius: $radius-xl;
  overflow: hidden;
}

// 侧边栏
.chat-sidebar {
  width: 260px;
  background: $bg-darker;
  border-right: 1px solid $border-color;
  display: flex;
  flex-direction: column;
  
  .sidebar-header {
    padding: $spacing-md;
    border-bottom: 1px solid $border-color;
    
    .new-chat-btn {
      width: 100%;
    }
  }
  
  .conversation-list {
    flex: 1;
    overflow-y: auto;
    padding: $spacing-sm;
  }
  
  .conversation-item {
    display: flex;
    align-items: center;
    gap: $spacing-sm;
    padding: $spacing-sm $spacing-md;
    border-radius: $radius-md;
    cursor: pointer;
    transition: all $transition-fast;
    color: $text-secondary;
    
    &:hover {
      background: $bg-card-hover;
      color: $text-primary;
      
      .delete-btn {
        opacity: 1;
      }
    }
    
    &.active {
      background: $primary-light;
      color: $primary-color;
    }
    
    .conv-title {
      flex: 1;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
      font-size: $font-size-sm;
    }
    
    .delete-btn {
      opacity: 0;
      transition: opacity $transition-fast;
      
      &:hover {
        color: $danger-color;
      }
    }
  }
}

// 主聊天区域
.chat-main {
  flex: 1;
  display: flex;
  flex-direction: column;
}

// 消息列表
.message-list {
  flex: 1;
  overflow-y: auto;
  padding: $spacing-lg;
}

// 空状态
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  text-align: center;
  
  .empty-icon {
    width: 120px;
    height: 120px;
    display: flex;
    align-items: center;
    justify-content: center;
    background: $primary-light;
    border-radius: 50%;
    color: $primary-color;
    margin-bottom: $spacing-lg;
    box-shadow: $shadow-glow;
  }
  
  h2 {
    font-size: $font-size-xxl;
    margin-bottom: $spacing-sm;
    background: linear-gradient(90deg, $primary-color, $accent-color);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
  }
  
  p {
    color: $text-muted;
    margin-bottom: $spacing-xl;
  }
  
  .quick-prompts {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: $spacing-md;
    max-width: 600px;
    
    .prompt-item {
      padding: $spacing-md;
      background: $bg-input;
      border: 1px solid $border-color;
      border-radius: $radius-md;
      cursor: pointer;
      transition: all $transition-normal;
      font-size: $font-size-sm;
      color: $text-secondary;
      
      &:hover {
        border-color: $primary-color;
        color: $primary-color;
        box-shadow: $shadow-glow;
      }
    }
  }
}

// 消息项
.message-item {
  display: flex;
  gap: $spacing-md;
  margin-bottom: $spacing-lg;
  
  &.user {
    flex-direction: row-reverse;
    
    .message-content {
      align-items: flex-end;
    }
    
    .message-text {
      background: $primary-color;
      color: $bg-dark;
    }
  }
  
  &.assistant {
    .message-avatar {
      background: $accent-light;
      color: $accent-color;
    }
    
    .message-text {
      background: $bg-input;
    }
  }
  
  .message-avatar {
    width: 40px;
    height: 40px;
    display: flex;
    align-items: center;
    justify-content: center;
    background: $primary-light;
    border-radius: $radius-md;
    flex-shrink: 0;
  }
  
  .message-content {
    display: flex;
    flex-direction: column;
    max-width: 70%;
  }
  
  .message-text {
    padding: $spacing-md;
    border-radius: $radius-lg;
    line-height: 1.6;
    
    :deep(code) {
      background: rgba(0, 0, 0, 0.3);
      padding: 2px 6px;
      border-radius: $radius-sm;
      font-family: 'Fira Code', monospace;
    }
    
    :deep(pre) {
      background: $bg-darker;
      padding: $spacing-md;
      border-radius: $radius-md;
      overflow-x: auto;
      margin: $spacing-sm 0;
      
      code {
        background: none;
        padding: 0;
      }
    }
  }
  
  .message-time {
    font-size: $font-size-xs;
    color: $text-muted;
    margin-top: $spacing-xs;
  }
}

// 打字指示器
.typing-indicator {
  display: flex;
  gap: 4px;
  padding: $spacing-md;
  
  span {
    width: 8px;
    height: 8px;
    background: $text-muted;
    border-radius: 50%;
    animation: typing 1.4s infinite ease-in-out;
    
    &:nth-child(2) {
      animation-delay: 0.2s;
    }
    
    &:nth-child(3) {
      animation-delay: 0.4s;
    }
  }
}

@keyframes typing {
  0%, 60%, 100% {
    transform: translateY(0);
    opacity: 0.4;
  }
  30% {
    transform: translateY(-8px);
    opacity: 1;
  }
}

// 输入区域
.input-area {
  padding: $spacing-md $spacing-lg;
  border-top: 1px solid $border-color;
  background: $bg-darker;
  
  .input-wrapper {
    display: flex;
    gap: $spacing-sm;
    
    :deep(.el-textarea__inner) {
      background: $bg-input;
      border-color: $border-color;
      color: $text-primary;
      resize: none;
      
      &:focus {
        border-color: $primary-color;
        box-shadow: $shadow-glow;
      }
    }
    
    .send-btn {
      height: auto;
      padding: $spacing-sm $spacing-md;
    }
  }
  
  .input-tips {
    margin-top: $spacing-xs;
    font-size: $font-size-xs;
    color: $text-muted;
    text-align: center;
  }
}
</style>
