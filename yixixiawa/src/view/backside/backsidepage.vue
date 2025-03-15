<template>
  <el-container class="backside-container">
    <!-- 头部部分保持不变 -->
    <el-header class="header">
      <div class="header-left">
        <h1>后台管理系统</h1>
        <div class="nav-buttons">
          <el-button type="text" @click="router.push('/backside/article')" class="nav-button">
            文章管理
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
import { removePrivateRoutes } from '@/script/router'

const router = useRouter()
const username = ref('')
const avatarUrl = ref('https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png')

// 获取用户信息
onMounted(() => {
  const userStr = localStorage.getItem('user')
  if (userStr) {
    const user = JSON.parse(userStr)
    username.value = user.username
  }
})

// 文章相关数据
const articles = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const form = ref({
  id: null,
  title: '',
  content: '',
})
const formRef = ref()

const rules = {
  title: [
    { required: true, message: '请输入标题', trigger: 'blur' },
    { min: 1, max: 50, message: '长度在 1 到 50 个字符', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入内容', trigger: 'blur' },
    { min: 1, max: 10000, message: '长度在 1 到 10000 个字符', trigger: 'blur' }
  ]
}

// 获取文章列表
const fetchArticles = async () => {
  try {
    const response = await content.getArticles()
    if (response.data.code === 200) {
      articles.value = response.data.data
    }
  } catch (error) {
    ElMessage.error('获取文章列表失败')
  }
}

// 删除文章
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除这篇文章吗？', '提示', {
      type: 'warning'
    })
    const response = await content.deleteArticle(row.id)
    if (response.data.code === 200) {
      ElMessage.success('删除成功')
      await fetchArticles()
    }
  } catch (error) {
    ElMessage.error('删除失败')
  }
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const response = form.value.id
          ? await content.updateArticle(form.value.id, form.value)
          : await content.addArticle(form.value)

        if (response.data.code === 200) {
          ElMessage.success(form.value.id ? '更新成功' : '新增成功')
          dialogVisible.value = false
          await fetchArticles()
        }
      } catch (error) {
        ElMessage.error(form.value.id ? '更新失败' : '新增失败')
      }
    }
  })
}

const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    removePrivateRoutes(); // 清除动态路由
    router.push('/');
  });
};
</script>

<style lang="sass">
@use '@/sass/backsidepage.sass'
</style>