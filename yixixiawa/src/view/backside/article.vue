<template>
  <el-container class="article-container">
    <el-header class="header">
      <h2>文章管理</h2>
      <el-button type="primary" @click="openAddDialog">新增文章</el-button>
    </el-header>
    <el-main>
      <ArticleList :articles="articles" :loading="loading" @edit="openEditDialog" @add="openAddDialog"
        @refresh="fetchArticles" />
    </el-main>

    <!-- 文章编辑器 -->
    <ArticleEditor v-model:visible="dialogVisible" :article-data="currentArticle" :available-tags="availableTags"
      @success="handleArticleSuccess" @open-tag-manager="tagDialogVisible = true" />

    <!-- 标签管理器 -->
    <TagManager v-model:visible="tagDialogVisible" :tags="availableTags" @tags-updated="fetchTags" />
  </el-container>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import axios from 'axios'
import content from '@/script/content'
import TagService from '@/script/Tag'

// 导入组件
import ArticleList from './components/ArticleList.vue'
import ArticleEditor from './components/ArticleEditor.vue'
import TagManager from './components/TagManager.vue'

const router = useRouter()

// 状态管理
const articles = ref<any[]>([])
const availableTags = ref<any[]>([])
const loading = ref(false)
const dialogVisible = ref(false)
const tagDialogVisible = ref(false)
const currentArticle = ref<any>(null)

// 检查认证状态
const checkAuth = () => {
  const token = localStorage.getItem('auth_token')
  if (!token) {
    ElMessage.error('您尚未登录或登录已过期，请重新登录')
    router.push('/login')
    return false
  }

  axios.defaults.headers.common['Authorization'] = `Bearer ${token}`
  return true
}

// 获取文章列表
const fetchArticles = async () => {
  try {
    if (!checkAuth()) return

    loading.value = true
    const response = await content.getArticles()
    console.log('API response:', response)

    if (response && response.data) {
      if (response.data.code === 200 && response.data.data) {
        articles.value = Array.isArray(response.data.data) ? response.data.data : [response.data.data]
      } else if (Array.isArray(response.data)) {
        articles.value = response.data
      } else if (response.data.code === 0 && Array.isArray(response.data.data)) {
        articles.value = response.data.data
      } else {
        console.warn('Unexpected data format:', response.data)
        const possibleArticles = findArticlesInResponse(response.data)
        if (possibleArticles.length > 0) {
          articles.value = possibleArticles
          ElMessage.info('已尝试处理非标准响应格式')
        } else {
          ElMessage.warning('获取文章列表成功，但数据格式不符合预期')
          articles.value = []
        }
      }
    } else {
      ElMessage.error('服务器返回数据为空')
    }
  } catch (error: any) {
    console.error('获取文章列表失败', error)

    if (error.response && error.response.status === 403) {
      ElMessage.error('权限不足，请重新登录')
      localStorage.removeItem('auth_token')
      localStorage.removeItem('user_info')
      router.push('/login')
    } else {
      ElMessage.error('获取文章列表失败，请检查网络连接或API配置')
    }
  } finally {
    loading.value = false
  }
}

// 帮助函数：在复杂的响应结构中寻找文章数组
const findArticlesInResponse = (data: any): any[] => {
  if (!data) return []
  if (Array.isArray(data)) return data

  for (const key in data) {
    if (Array.isArray(data[key])) {
      return data[key]
    } else if (typeof data[key] === 'object' && data[key] !== null) {
      const nestedResult = findArticlesInResponse(data[key])
      if (nestedResult.length > 0) {
        return nestedResult
      }
    }
  }
  return []
}

// 获取标签列表
const fetchTags = async () => {
  try {
    if (!checkAuth()) return

    const tagList = await TagService.getAllTags()
    availableTags.value = tagList
    console.log('Available tags loaded:', availableTags.value)
  } catch (error) {
    console.error('Error fetching tags:', error)
    ElMessage.error('获取标签列表失败')
  }
}

// 打开新增文章对话框
const openAddDialog = () => {
  currentArticle.value = null
  dialogVisible.value = true
}

// 打开编辑文章对话框
const openEditDialog = (article: any) => {
  currentArticle.value = article
  dialogVisible.value = true
}

// 处理文章保存成功
const handleArticleSuccess = () => {
  fetchArticles()
}

// 初始化
onMounted(() => {
  if (checkAuth()) {
    fetchArticles()
    fetchTags()
  }
})
</script>

<style lang="sass">
@use '@/sass/article.sass'
</style>