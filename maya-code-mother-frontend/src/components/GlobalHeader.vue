<template>
  <a-layout-header class="header">
    <div class="header-content">
      <!-- 左侧：Logo + 标题 -->
      <div class="logo-section">
        <img src="/CrayonShin-chan.png" alt="Logo" class="logo" />
        <span class="title">
          <router-link to="/">
            AI个人博客代码生成平台
          </router-link>
        </span>
      </div>

      <!-- 中间：菜单 -->
      <a-menu v-model:selectedKeys="selectedKeys" :mode="mode" :theme="theme" class="menu">
        <a-menu-item key="home">
          <router-link to="/">首页</router-link>
        </a-menu-item>
        <!-- 管理员菜单：仅管理员可见（基于 access.ts 中的权限逻辑） -->
        <a-menu-item v-if="isAdmin" key="userManager">
          <router-link to="/admin/userManage">用户管理</router-link>
        </a-menu-item>
        <a-menu-item v-if="isAdmin" key="appManager">
          <router-link to="/admin/appManage">应用管理</router-link>
        </a-menu-item>
        <a-menu-item v-if="isAdmin" key="chatManager">
          <router-link to="/admin/chatManage">对话管理</router-link>
        </a-menu-item>
        <a-menu-item key="about">
          <router-link to="/about">关于</router-link>
        </a-menu-item>
        <!-- 可通过 props 配置更多菜单项 -->
      </a-menu>

      <!-- 右侧：用户区域 -->
      <div class="user-section">
        <div v-if="loginUserStore.loginUser.id">
          <a-dropdown>
            <a-space>
              <a-avatar :src="loginUserStore.loginUser.userAvatar" />
              {{ loginUserStore.loginUser.userName ?? '无名' }}
            </a-space>
            <template #overlay>
              <a-menu>
                <a-menu-item @click="doLogout">
                  <LogoutOutlined />
                  退出登录
                </a-menu-item>
              </a-menu>
            </template>
          </a-dropdown>
        </div>
        <div v-else>
          <a-button type="primary" href="/user/login">登录</a-button>
        </div>
        <!-- 后续可替换为用户头像和昵称 -->
      </div>
    </div>
  </a-layout-header>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { useRoute } from 'vue-router'
import { useLoginUserStore } from '@/stores/loginUser.ts'
import { LogoutOutlined } from '@ant-design/icons-vue'
import { userLogout } from '@/api/userController.ts'
import { message } from 'ant-design-vue'
import router from '@/router'

// 获取登录状态
const loginUserStore = useLoginUserStore()

const route = useRoute()

// a-menu 的 v-model 会写入 selectedKeys，不能绑定只读 computed，否则运行时报错导致整页白屏
const selectedKeys = ref<string[]>(['home'])

const syncMenuSelectedKeys = (path: string) => {
  if (path === '/') selectedKeys.value = ['home']
  else if (path === '/about') selectedKeys.value = ['about']
  else if (path === '/admin/userManage') selectedKeys.value = ['userManager']
  else if (path === '/admin/appManage') selectedKeys.value = ['appManager']
  else if (path === '/admin/chatManage') selectedKeys.value = ['chatManager']
  else selectedKeys.value = ['home']
}

watch(
  () => route.path,
  (path) => syncMenuSelectedKeys(path),
  { immediate: true },
)

const mode = ref<'horizontal' | 'vertical'>('horizontal')
const theme = ref<'light' | 'dark'>('light')

// 权限控制：仅管理员可见（与 access.ts 中的全局校验逻辑保持一致：userRole === 'admin'）
const isAdmin = computed(() => {
  const user = loginUserStore.loginUser
  return user && user.userRole === 'admin'
})

// 退出登录
const doLogout = async () => {
  const res = await userLogout()
  if (res.data.code === 0) {
    loginUserStore.setLoginUser({
      userName: '未登录',
    })
    message.success('退出登录成功')
    await router.push('/user/login')
  } else {
    message.error('退出登录失败' + res.data.message)
  }
}
</script>

<style scoped>
.header {
  background: #fff;
  padding: 0 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  position: sticky;
  top: 0;
  z-index: 1000;
  height: 64px;
  line-height: 64px;
}

.header-content {
  max-width: 1280px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  height: 100%;
  gap: 48px;
}

.logo-section {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-shrink: 0;
}

.logo {
  height: 32px;
  width: auto;
}

.title {
  font-size: 18px;
  font-weight: 600;
  color: #1890ff;
}

.menu {
  flex: 1;
  border-bottom: none;
}

.user-section {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  gap: 12px;
}

/* 响应式 */
@media (max-width: 768px) {
  .header-content {
    gap: 16px;
  }

  .menu {
    display: none;
  }
}
</style>
