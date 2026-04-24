<template>
  <div id="chatManagePage">
    <a-form layout="inline" :model="searchParams" @finish="doSearch">
      <a-form-item label="应用 ID">
        <a-input v-model:value="searchParams.appIdStr" placeholder="输入应用 ID" allow-clear />
      </a-form-item>
      <a-form-item label="用户 ID">
        <a-input v-model:value="searchParams.userIdStr" placeholder="输入用户 ID" allow-clear />
      </a-form-item>
      <a-form-item>
        <a-button type="primary" html-type="submit">搜索</a-button>
      </a-form-item>
    </a-form>
    <a-divider />

    <a-table
      :columns="columns"
      :data-source="data"
      :pagination="pagination"
      @change="doTableChange"
      :scroll="{ x: 1200 }"
    >
      <template #bodyCell="{ column, record }">
        <template v-if="column.dataIndex === 'message'">
          <a-tooltip :title="record.message">
            <div class="message-text">{{ record.message }}</div>
          </a-tooltip>
        </template>
        <template v-else-if="column.dataIndex === 'messageType'">
          {{ formatMessageType(record.messageType) }}
        </template>
        <template v-else-if="column.dataIndex === 'createTime'">
          {{ formatTime(record.createTime) }}
        </template>
        <template v-else-if="column.key === 'action'">
          <a-button
            v-if="record.appId"
            type="link"
            size="small"
            @click="openAppChat(record.appId)"
          >
            查看对话
          </a-button>
        </template>
      </template>
    </a-table>
  </div>
</template>

<script lang="ts" setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { listChatPageByAdmin } from '@/api/chatHistoryController'
import { formatTime } from '@/utils/time'
import { longIdToString } from '@/utils/longId'

const router = useRouter()

const columns = [
  {
    title: 'ID',
    dataIndex: 'id',
    width: 80,
    fixed: 'left' as const,
  },
  {
    title: '应用名称',
    dataIndex: 'appName',
    width: 150,
  },
  {
    title: '应用 ID',
    dataIndex: 'appId',
    width: 100,
  },
  {
    title: '用户 ID',
    dataIndex: 'userId',
    width: 100,
  },
  {
    title: '消息类型',
    dataIndex: 'messageType',
    width: 100,
  },
  {
    title: '消息内容',
    dataIndex: 'message',
    width: 280,
  },
  {
    title: '创建时间',
    dataIndex: 'createTime',
    width: 170,
  },
  {
    title: '操作',
    key: 'action',
    width: 120,
    fixed: 'right' as const,
  },
]

const data = ref<API.ChatHistoryAdminVO[]>([])
const total = ref(0)

type SearchForm = API.ChatHistoryAdminQueryRequest & {
  appIdStr?: string
  userIdStr?: string
}

const searchParams = reactive<SearchForm>({
  pageNum: 1,
  pageSize: 10,
  appIdStr: '',
  userIdStr: '',
})

/** 仅允许数字字符串，整串传给后端，避免 Long 用 Number 丢精度 */
const parseOptionalLongIdInput = (s: string | undefined): string | undefined => {
  if (s == null || String(s).trim() === '') return undefined
  const t = String(s).trim()
  if (!/^\d+$/.test(t)) return undefined
  return t
}

const formatMessageType = (t: string | undefined) => {
  if (t === 'user') return '用户'
  if (t === 'ai') return 'AI'
  if (t === 'ai_error') return 'AI 错误'
  return t || '-'
}

const fetchData = async () => {
  try {
    const appId = parseOptionalLongIdInput(searchParams.appIdStr)
    const userId = parseOptionalLongIdInput(searchParams.userIdStr)
    const res = await listChatPageByAdmin({
      pageNum: searchParams.pageNum,
      pageSize: searchParams.pageSize,
      appId: appId as unknown as number,
      userId: userId as unknown as number,
    })
    if (res.data.code === 0 && res.data.data) {
      data.value = res.data.data.records ?? []
      total.value = res.data.data.totalRow ?? 0
    } else {
      message.error('获取数据失败，' + (res.data.message || ''))
    }
  } catch (error) {
    console.error('获取数据失败：', error)
    message.error('获取数据失败')
  }
}

onMounted(() => {
  fetchData()
})

const pagination = computed(() => ({
  current: searchParams.pageNum ?? 1,
  pageSize: searchParams.pageSize ?? 10,
  total: total.value,
  showSizeChanger: true,
  showTotal: (t: number) => `共 ${t} 条`,
}))

const doTableChange = (page: { current: number; pageSize: number }) => {
  searchParams.pageNum = page.current
  searchParams.pageSize = page.pageSize
  fetchData()
}

const doSearch = () => {
  searchParams.pageNum = 1
  fetchData()
}

const openAppChat = (appId: unknown) => {
  const id = longIdToString(appId)
  if (!id) return
  router.push(`/app/chat/${id}`)
}
</script>

<style scoped>
#chatManagePage {
  padding: 24px;
  background: white;
  margin-top: 16px;
}

.message-text {
  max-width: 280px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

:deep(.ant-table-tbody > tr > td) {
  vertical-align: middle;
}
</style>
