<template>
  <el-row :gutter="16">
    <el-col :xs="24" :sm="8" :md="6" :lg="5">
      <el-card shadow="never">
        <template #header>当前会话</template>

        <el-empty v-if="!users.length" description="暂无会话" />

        <PersonCard
          v-for="user in users"
          :key="user.userId"
          :person-info="{ ...user, messageTime: user.recentTime }"
          :pc-current="activeUser?.userId"
          @click="openSession(user)"
        />
      </el-card>
    </el-col>

    <el-col  :xs="24" :sm="14" :md="16" :lg="18">
      <el-card shadow="never">
        <MessageList
          v-if="activeUser"
          :key="activeUser.userId"
          :friend-info="{ name: activeUser.userName }"
          :chat-list="messages"
          @send-text="sendText"
          @close-session="closeSession"
        />

        <el-empty v-else description="请选择会话" />
      </el-card>
    </el-col>
  </el-row>
</template>

<script setup>
import PersonCard from '@/components/Chat/PersonCard.vue'
import MessageList from '@/components/Chat/MessageList.vue'
import { getHistory } from '@/api/chat/history'
import useUserStore from '@/store/modules/user'
import { parseTime } from '@/utils/ruoyi'

const agent = useUserStore()
const users = ref([])
const activeUser = ref(null)
const messages = ref([])

const socket = new WebSocket('ws://localhost:9090/websocket')

socket.onopen = () => {
  send({
    event: 'AUTHENTICATION',
    identity: 'ADMIN',
    id: agent.id,
    sendName: agent.name,
    senderAvatar: agent.avatar
  })
}

socket.onmessage = ({ data }) => {
  const message = JSON.parse(data)

  if (message.event === 'ADDUSER') {
    users.value = JSON.parse(message.content)
  } else if (message.event === 'TALK' && message.id === activeUser.value?.userId) {
    messages.value.push(message)
  }
}

function openSession(user) {
  activeUser.value = user
  messages.value = []

  getHistory(user.userId).then(({ rows }) => {
    messages.value = rows.map(row => ({
      ...row,
      sendName: row.sendname,
      senderAvatar: row.senderavatar
    }))
  })
}

function sendText(content) {
  const userId = activeUser.value.userId
  const message = {
    event: 'TALK',
    identity: 'ADMIN',
    id: userId,
    recipient: String(userId),
    content,
    sendName: agent.name,
    senderAvatar: agent.avatar,
    messageTime: parseTime(new Date())
  }

  send(message)
  messages.value.push(message)
}

function closeSession() {
  const userId = activeUser.value.userId
  const message = {
    event: 'END_SESSION',
    identity: 'ADMIN',
    recipient: String(activeUser.value.userId)
  }

  send(message)
}

function send(message) {
  socket.send(JSON.stringify(message))
}
</script>