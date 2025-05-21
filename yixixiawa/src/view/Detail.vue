<template>
  <div :class="theme" class="detail-container">
    <el-container class="detail-main-container">
      <app-header :title="detailData ? detailData.title : loading ? '加载中...' : '内容详情'" v-model:theme="theme">
        <template #actions>
          <el-button @click="goBack" type="primary" size="small">返回</el-button>
        </template>
      </app-header>

      <el-main>
        <el-header class="container-header">
          {{ detailData ? detailData.title : '加载中...' }}
        </el-header>
        <div v-if="loading" class="loading-indicator">
          <el-icon class="is-loading">
            <Loading />
          </el-icon>
          <span style="margin-left: 10px">正在加载内容...</span>
        </div>
        <div v-if="error" class="error">{{ error }}</div>
        <div v-if="detailData" class="content">
          <div v-html="detailData.content" class="rendered-content"></div>
        </div>
        <div v-else-if="!loading && !error" class="error">未找到内容</div>
      </el-main>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import ContentItem from '@/script/content'
import { Loading } from '@element-plus/icons-vue'
import AppHeader from '@/components/AppHeader.vue'
import { processContent } from '@/script/markdown'


const route = useRoute()
const router = useRouter()
const detailData = ref(null)
const loading = ref(true)  // 默认设置为加载中
const error = ref('')
const theme = ref('light')  // Add theme to match the structure in Home.vue

// 获取详情数据
const getDetailData = async () => {
  const id = route.query.id
  if (!id) {
    error.value = '未找到内容ID'
    loading.value = false
    return
  }

  try {
    // 假设ContentItem有一个getContentDetail方法，如果没有，可以使用getContentItem后过滤
    const response = await ContentItem.getArticlesWithoutToken()
    console.log('Detail API Response:', response)
    if (response && response.data) {
      let items = []
      // 处理可能的不同响应格式
      if (Array.isArray(response.data)) {
        items = response.data
      } else if (response.data.data && Array.isArray(response.data.data)) {
        items = response.data.data
      } else if (typeof response.data === 'object') {
        items = [response.data]
      }

      // 根据ID查找对应内容
      const found = items.find(item => item.id == id)
      if (found) {
        // 处理 Markdown 内容
        if (found.content) {
          found.content = processContent(found.content)
        }
        detailData.value = found
        console.log('Detail data loaded:', detailData.value)
      } else {
        error.value = '未找到对应内容'
      }
    } else {
      error.value = '获取数据格式不正确'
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
  router.back()
}

onMounted(() => {
  getDetailData()
})
</script>

<style lang="sass" scoped>
@use '@/sass/Detail.sass'

/* Additional styles to ensure HTML content renders correctly */
.rendered-content
  width: 100%
  
  /* Allow direct HTML styling in content */
  :deep(img)
    max-width: 100%
    height: auto
    
  :deep(pre.code-block)
    background: #282c34
    border-radius: 6px
    padding: 16px
    margin: 15px 0
    overflow-x: auto
    
    code
      color: #abb2bf !important
      
  :deep(a)
    color: #409eff
    text-decoration: underline
    
    &:hover
      color: #66b1ff
</style>