<template>
  <div :class="theme" class="detail-container">
    <el-container class="detail-main-container">
      <!-- Header -->
      <BlogHeader v-model:theme="theme" :title="detailData ? detailData.title : loading ? '加载中...' : '内容详情'"
        :show-back-button="true" :back-button-text="'返回'" @back="goBack" />

      <el-main class="main-content">
        <!-- Loading State -->
        <div v-if="loading" class="loading-indicator">
          <el-icon class="is-loading">
            <Loading />
          </el-icon>
          <span style="margin-left: 10px">正在加载内容...</span>
        </div>

        <!-- Error State -->
        <div v-if="error" class="error">
          <el-alert :title="error" type="error" show-icon />
        </div>

        <!-- Content with Markdown Rendering -->
        <div v-if="detailData" class="content-wrapper">
          <el-card class="content-card" shadow="never">
            <div v-html="renderedContent" class="rendered-content"></div>
            <div class="content-meta" style="text-align: right;">
            <div style="margin-bottom: 8px;">
              <el-tag v-for="tag in detailData.tags" :key="tag.tagId" :style="{ backgroundColor: tag.color || '#409EFF', color: '#fff', marginRight: '8px' }">
                {{ tag.tagName }}
              </el-tag>
            </div>
            <div class="meta-item" style="display: block; margin-bottom: 4px;">
              <el-icon><View /></el-icon>
              阅读数: {{ detailData.viewCount }}
            </div>
            <div class="meta-item" style="display: block;">
              <el-icon><Calendar /></el-icon>
              最后更新: {{ formatDate(detailData.updateTime) }}
            </div>
            </div>
          </el-card>
        </div>

        <div v-else-if="!loading && !error" class="error">
          <el-alert title="未找到内容" type="warning" show-icon />
        </div>
        


      </el-main>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { marked } from 'marked'
import ContentItem from '@/script/content'
import { Loading } from '@element-plus/icons-vue'
import { Calendar, View, Collection } from '@element-plus/icons-vue'
import BlogHeader from '@/view/backside/components/BlogHeader.vue'

// 定义类型接口
interface Tag {
  tagId: number
  tagName: string
  color?: string
}

interface DetailData {
  id: number
  title: string
  content: string
  viewCount: number
  updateTime: string
  tags: Tag[]
}

const route = useRoute()
const router = useRouter()
const detailData = ref<DetailData | null>(null)
const loading = ref<boolean>(true)
const error = ref<string>('')
const theme = ref<string>('light')

// 计算属性：渲染后的内容
const renderedContent = computed(() => {
  if (!detailData.value?.content) return ''
  
  const content = detailData.value.content
  console.log('Processing content:', content)
  
  // 强制使用 Markdown 渲染（先测试）
  try {
    // 配置 marked 选项
    marked.setOptions({
      breaks: true,
      gfm: true,
    })
    
    const rendered = marked(content)
    console.log('Rendered markdown:', rendered)
    return rendered as string
    
  } catch (error) {
    console.error('Markdown渲染错误:', error)
    return content.replace(/\n/g, '<br>')
  }
})

// 获取详情数据
const getDetailData = async () => {
  const id = route.query.id
  if (!id) {
    error.value = '未找到内容ID'
    loading.value = false
    return
  }

  try {
    const articleId = parseInt(id as string)
    if (isNaN(articleId)) {
      error.value = '无效的内容ID'
      loading.value = false
      return
    }

    const response = await ContentItem.getArticleByIdWithoutToken(articleId)
    console.log('Detail API Response:', response)

    if (response && response.code === 200 && response.data) {
      detailData.value = response.data
      console.log('Detail data loaded:', detailData.value)
    } else if (response && response.data) {
      detailData.value = response.data
    } else {
      error.value = '未找到对应内容'
    }
  } catch (err) {
    console.error('获取详情失败:', err)
    error.value = '获取详情失败，请稍后再试'
  } finally {
    loading.value = false
  }
}
// 返回上一页
const goBack = () => {
  router.push({ name: 'Home' })
}

// 格式化日期
const formatDate = (dateString: string): string => {
  if (!dateString) return ''
  return new Date(dateString).toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric'
  })
}

onMounted(() => {
  getDetailData()
})
</script>

<style lang="sass" scoped>
@use "@/sass/Detail.sass"

// 使用 :deep() 来穿透 scoped 样式，应用到动态内容
.rendered-content
    :deep(code)
        background: rgba(94, 114, 228, 0.15) !important
        color: #5e72e4 !important
        padding: 0.4rem 0.8rem !important
        border: 3px solid #8b949e !important
        border-radius: 15px !important
        font-family: 'Fira Code', 'Consolas', 'Monaco', monospace !important
        font-size: 0.9rem !important
        display: inline-block !important
        margin: 0.2rem 0 !important
        font-weight: 500 !important
        box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1) !important
        transition: all 0.3s ease !important

    :deep(pre)
        background: rgba(255, 255, 255, 0.05) !important
        -webkit-backdrop-filter: blur(10px) !important
        backdrop-filter: blur(10px) !important
        border: 3px solid #8b949e !important
        border-radius: 15px !important
        padding: 1rem !important
        margin: 1rem 0 !important
        overflow-x: auto !important
        position: relative !important
        box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1) !important
        transition: all 0.3s ease !important

    :deep(pre code)
        background: none !important
        color: inherit !important
        padding: 0 !important
        border: none !important
        border-radius: 0 !important
        display: block !important
        margin: 0 !important
        font-weight: normal !important
        box-shadow: none !important

        &:hover
            transform: none !important
            box-shadow: none !important
            border-color: transparent !important

    :deep(blockquote)
        border-left: 4px solid #5e72e4 !important
        background: rgba(255, 255, 255, 0.05) !important
        -webkit-backdrop-filter: blur(10px) !important
        backdrop-filter: blur(10px) !important
        padding: 1.5rem !important
        margin: 1.5rem 0 !important
        border-radius: 0 12px 12px 0 !important
        font-style: italic !important
</style>