<template>
  <el-container class="backside-container">
    <!-- 头部部分 -->
    <el-header class="header">
      <div class="header-left">
        <h1>后台管理系统</h1>
        <div class="nav-buttons">
          <el-button type="text" @click="router.push('/backside/articlemanager')" class="nav-button"
            :class="{ active: isActive('articlemanager') }">
            文章管理
          </el-button>
          <el-button type="text" @click="router.push('/backside/tagsmanager')" class="nav-button"
            :class="{ active: isActive('tagsmanager') }">
            标签管理
          </el-button>
        </div>
      </div>
      <div class="header-right">
        <el-dropdown>
          <span class="user-info">
            <el-avatar :size="32" :src="avatarUrl" />
            <span>{{ username }}</span>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item @click="handleLogout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </el-header>

    <el-main class="main-content">
      <router-view />
    </el-main>
  </el-container>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import content from '@/script/content'
import user from '@/script/user'
import { removePrivateRoutes } from '@/script/router'
import { useUserStore } from '@/script/store'

const router = useRouter()
const userStore = useUserStore()
const username = ref('')
const avatarUrl = ref('https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png')

// 获取用户信息
onMounted(() => {
  const userData = userStore.userInfo;
  if (userData) {
    username.value = userData.username
  } else {
    router.push('/login')
  }
})

// 判断当前路由是否激活
const isActive = (routeName: string) => {
  return router.currentRoute.value.path.includes(routeName)
}

// 文章相关数据
const articles = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const form = ref({
  id: null,
  title: '',
  content: '',
  briefIntroduction: '',
})
const formRef = ref()


// 获取文章列表
const fetchArticles = async () => {
  try {
    const response = await content.getArticles()
    if (response.code === 200) {
      articles.value = response.data
    } else {
      ElMessage.error(response.data.message || '获取文章列表失败')
    }
  } catch (error: any) {
    ElMessage.error(error.message || '获取文章列表失败')
  }
}

// 删除文章
const handleDelete = async (row: any) => {
  try {
    await ElMessageBox.confirm('确定要删除这篇文章吗？', '提示', {
      type: 'warning'
    })
    const response = await content.deleteArticle(row.id)
    // 直接访问响应数据，无需 .data 嵌套
    if (response.code === 200) {
      ElMessage.success(response.data.message || '删除成功')
      await fetchArticles()
    } else {
      ElMessage.error(response.data.message || '删除失败')
    }
  } catch (error: any) {
    ElMessage.error(error.message || '删除失败')
  }
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid: boolean) => {
    if (valid) {
      try {
        const response = form.value.id
          ? await content.updateArticle(form.value.id, form.value)
          : await content.addArticle(form.value)

        if (response.code === 200) {
          ElMessage.success(response.data.message || (form.value.id ? '更新成功' : '新增成功'))
          dialogVisible.value = false
          await fetchArticles()
        } else {
          ElMessage.error(response.data.message || (form.value.id ? '更新失败' : '新增失败'))
        }
      } catch (error: any) {
        ElMessage.error(error.message || (form.value.id ? '更新失败' : '新增失败'))
      }
    }
  })
}

// 退出登录
const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    try {
      // 先在本地清除用户会话
      userStore.clearUserSession()
      // 清除动态路由
      removePrivateRoutes()

      try {
        // 尝试调用后端登出接口，但不依赖其成功
        await user.logout()
      } catch (error) {
        console.error('登出API调用失败，但已在前端完成登出', error)
      }

      // 显示成功消息
      ElMessage.success('退出登录成功')

      // 跳转到登录页
      router.push('/login')
    } catch (error) {
      // 即使出现错误，也确保用户被登出
      console.error('退出过程中出现问题', error)
      ElMessage.warning('退出过程中出现问题，但已完成登出')
      router.push('/login')
    }
  } catch {
    // 用户取消操作
  }
}
</script>

<style lang="sass">
@use '@/sass/backsidepage.sass'

// 添加激活状态样式
.nav-button
  &.active
    color: #409EFF
    font-weight: bold
    border-bottom: 2px solid #409EFF
</style>