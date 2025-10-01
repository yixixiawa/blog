<template>
  <div :class="theme" class="detail-container">
    <el-container class="detail-main-container">
      <!-- Header -->
      <BlogHeader v-model:theme="theme" :title="detailData ? detailData.title : loading ? '加载中...' : '内容详情'"
        :show-back-button="true" :back-button-text="'返回'" @back="goBack" />

      <el-main class="main-content">
        <!-- Article Meta Info -->
        <div v-if="detailData && !loading" class="article-meta">
          <div class="meta-item">
            <el-icon>
              <Calendar />
            </el-icon>
            <span>{{ formatDate(detailData.updateTime) }}</span>
          </div>
          <div class="meta-item" v-if="detailData.viewCount">
            <el-icon>
              <View />
            </el-icon>
            <span>{{ detailData.viewCount }} 次浏览</span>
          </div>
          <div class="meta-item" v-if="detailData.tags && detailData.tags.length">
            <el-icon>
              <Collection />
            </el-icon>
            <div class="tags-container">
              <el-tag v-for="tag in detailData.tags" :key="tag.tagId" size="small" class="article-tag">
                {{ tag.tagName }}
              </el-tag>
            </div>
          </div>
        </div>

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

        <!-- Content -->
        <div v-if="detailData" class="content-wrapper">
          <el-card class="content-card" shadow="never">
            <div v-html="detailData.content" class="rendered-content"></div>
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
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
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
const loading = ref<boolean>(true)  // 默认设置为加载中
const error = ref<string>('')
const theme = ref<string>('light')  // Add theme to match the structure in Home.vue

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

    // 使用新的根据ID获取文章的接口
    const response = await ContentItem.getArticleByIdWithoutToken(articleId)
    console.log('Detail API Response:', response)

    if (response && response.code === 200 && response.data) {
      detailData.value = response.data
      console.log('Detail data loaded:', detailData.value)
    } else if (response && response.data) {
      detailData.value = response.data
      console.log('Detail data loaded:', detailData.value)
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
@use "@/sass/variables" as *
@use "@/sass/Detail.sass"
</style>