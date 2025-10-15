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
      breaks: true,        // 启用 GFM 换行
      gfm: true           // 启用 GitHub Flavored Markdown
    })
    
    const rendered = marked(content)
    console.log('Rendered markdown:', rendered)
    return rendered as string
    
  } catch (error) {
    console.error('Markdown渲染错误:', error)
    // 如果 markdown 渲染失败，至少保证换行正常显示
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

<!-- 非scoped样式用于导入模块化SASS -->
<style lang="sass">
@use "@/sass/Detail.sass"
</style>

<!-- scoped样式用于组件特定的样式，防止污染 -->
<style lang="sass" scoped>
// 组件容器样式 - 确保只作用于当前组件
.detail-container
    min-height: 100vh
    position: relative
    z-index: 1

// 防止样式污染的保护性样式
.detail-main-container
    min-height: 100vh
    display: flex
    flex-direction: column
    position: relative
    z-index: 2
    
    // 确保内容区域独立
    .main-content
        position: relative
        z-index: 3

// 文章元信息样式 - scoped 防止污染其他页面
.content-meta
    margin-bottom: 2rem
    display: flex
    flex-wrap: wrap
    gap: 1.5rem
    align-items: center
    padding: 1.5rem
    background: rgba(255, 255, 255, 0.1)
    border-radius: 12px
    backdrop-filter: blur(10px)

    .meta-item
        display: flex
        align-items: center
        gap: 0.5rem
        font-size: 0.9rem
        color: inherit
        opacity: 0.85

        :deep(.el-icon)
            font-size: 1.1rem

// 组件特定的覆盖样式
.content-wrapper
    .content-card
        // 确保卡片样式正确应用
        position: relative
        z-index: 1
        
        .rendered-content
            // 确保内容样式独立
            position: relative
            
// Element Plus 组件样式保护
:deep(.el-card)
    overflow: visible
    
:deep(.el-card__body)
    position: relative
</style>