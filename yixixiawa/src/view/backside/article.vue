<template>
  <el-container class="article-container">
    <el-header class="header">
      <h2>文章管理</h2>
      <el-button type="primary" @click="openDialog">新增文章</el-button>
    </el-header>
    <el-main>
      <el-table :data="articles" style="width: 100%">
        <el-table-column prop="title" label="标题" width="180"></el-table-column>
        <el-table-column prop="briefIntroduction" label="简介" width="180"></el-table-column>
        <el-table-column prop="content" label="内容"></el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180"></el-table-column>
        <el-table-column prop="updateTime" label="更新时间" width="180"></el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="scope">
            <el-button @click="editArticle(scope.row)" type="primary" size="small">编辑</el-button>
            <el-button @click="handleDelete(scope.row)" type="danger" size="small">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-main>

    <el-dialog 
      v-model="dialogVisible" 
      :title="dialogTitle"
      width="80%"
      destroy-on-close
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px" class="article-form">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入文章标题"></el-input>
        </el-form-item>
        
        <el-form-item label="简介" prop="briefIntroduction">
          <el-input 
            type="textarea" 
            v-model="form.briefIntroduction" 
            rows="3"
            placeholder="请输入文章简介，会显示在文章列表中"
            maxlength="200"
            show-word-limit
          ></el-input>
        </el-form-item>
        
        <el-form-item label="内容" prop="content" class="content-item">
          <el-tabs type="border-card" class="editor-tabs">
            <el-tab-pane label="编辑">
              <el-input 
                type="textarea" 
                v-model="form.content" 
                :rows="15"
                placeholder="请输入文章内容，支持Markdown格式"
                resize="none"
                class="content-editor"
              ></el-input>
            </el-tab-pane>
            <el-tab-pane label="预览">
              <div class="markdown-preview" v-html="previewContent"></div>
            </el-tab-pane>
          </el-tabs>
        </el-form-item>
        
        <el-form-item class="form-actions">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit" :loading="submitting">保存</el-button>
        </el-form-item>
      </el-form>
    </el-dialog>
  </el-container>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import content from '@/script/content'
import { processContent } from '@/script/markdown'
import axios from 'axios'
import { useRouter } from 'vue-router'

const router = useRouter()

const articles = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const form = ref({
  id: null,
  title: '',
  content: '',
  briefIntroduction: '',
  tags: ''
})
const formRef = ref()

const rules = {
  title: [
    { required: true, message: '请输入标题', trigger: 'blur' },
    { min: 1, max: 50, message: '长度在 1 到 50 个字符', trigger: 'blur' }
  ],
  briefIntroduction: [
    { required: true, message: '请输入简介', trigger: 'blur' },
    { min: 1, max: 200, message: '长度在 1 到 200 个字符', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入内容', trigger: 'blur' },
    { min: 1, max: 10000, message: '长度在 1 到 10000 个字符', trigger: 'blur' }
  ]
}

const submitting = ref(false)

// 预览功能
const previewContent = computed(() => {
  return form.value.content ? processContent(form.value.content) : ''
})

// 检查认证状态
const checkAuth = () => {
  const token = localStorage.getItem('auth_token')
  if (!token) {
    ElMessage.error('您尚未登录或登录已过期，请重新登录')
    router.push('/login')
    return false
  }
  
  // 确保设置了全局Authorization头
  axios.defaults.headers.common['Authorization'] = `Bearer ${token}`
  return true
}

const fetchArticles = async () => {
  try {
    if (!checkAuth()) return
    
    const response = await content.getArticles()
    console.log('API response:', response)
    
    // 统一处理不同的响应格式
    if (response && response.data) {
      // 情况1: 标准格式 { code: 200, message: '操作成功', data: [...文章列表...] }
      if (response.data.code === 200 && response.data.data) {
        articles.value = Array.isArray(response.data.data) ? response.data.data : [response.data.data];
      }
      // 情况2: 直接返回数组 [...文章列表...]
      else if (Array.isArray(response.data)) {
        articles.value = response.data;
      }
      // 情况3: 直接返回对象，但包含code和data属性
      else if (response.data.code === 0 && Array.isArray(response.data.data)) {
        articles.value = response.data.data;
      }
      // 情况4: 其他格式
      else {
        console.warn('Unexpected data format:', response.data);
        
        // 尝试在返回的对象中找文章数据
        const possibleArticles = findArticlesInResponse(response.data);
        if (possibleArticles.length > 0) {
          articles.value = possibleArticles;
          ElMessage.info('已尝试处理非标准响应格式');
        } else {
          ElMessage.warning('获取文章列表成功，但数据格式不符合预期');
          articles.value = [];
        }
      }
    } else {
      ElMessage.error('服务器返回数据为空');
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
  }
}

// 帮助函数：在复杂的响应结构中寻找文章数组
const findArticlesInResponse = (data: any): any[] => {
  // 检查每个属性，找到数组类型的属性
  if (!data) return [];
  
  // 直接返回数组情况
  if (Array.isArray(data)) return data;
  
  // 如果是对象，遍历其属性寻找数组
  for (const key in data) {
    if (Array.isArray(data[key])) {
      return data[key];
    } else if (typeof data[key] === 'object' && data[key] !== null) {
      const nestedResult = findArticlesInResponse(data[key]);
      if (nestedResult.length > 0) {
        return nestedResult;
      }
    }
  }
  
  return [];
}

const openDialog = async () => {
  dialogTitle.value = '新增文章'
  form.value = {
    id: null,
    title: '',
    content: '',
    briefIntroduction: '',
    tags: ''
  }
  dialogVisible.value = true
}

const editArticle = (row) => {
  dialogTitle.value = '编辑文章'
  form.value = { ...row }
  dialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    if (!checkAuth()) return
    
    await ElMessageBox.confirm('确定要删除这篇文章吗？', '提示', {
      type: 'warning'
    })
    const response = await content.deleteArticle(row.id)
    if (response && response.data && response.data.code === 200) {
      ElMessage.success('删除成功')
      await fetchArticles()
    } else {
      ElMessage.error(response?.data?.msg || '删除失败')
    }
  } catch (error: any) {
    if (error.response && error.response.status === 403) {
      ElMessage.error('权限不足，无法删除文章')
      router.push('/login')
    } else {
      ElMessage.error('删除失败')
    }
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  if (!checkAuth()) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        submitting.value = true
        
        if (!form.value.tags) {
          form.value.tags = ''
        }
        
        console.log('Submitting form data:', form.value)
        
        let response
        if (form.value.id) {
          response = await content.updateArticle(form.value.id, form.value)
        } else {
          const submitData = {
            ...form.value,
            createTime: new Date().toISOString()
          }
          response = await content.addArticle(submitData)
        }
        
        console.log('API response:', response)
        
        if (response && response.data) {
          if (response.data.code === 200) {
            ElMessage.success(form.value.id ? '更新成功' : '新增成功')
            dialogVisible.value = false
            await fetchArticles()
          } else {
            ElMessage.error(`操作失败: ${response.data.msg || '未知错误'}`)
          }
        } else {
          ElMessage.error('服务器响应异常')
        }
      } catch (error: any) {
        console.error('提交失败', error)
        
        if (error.response && error.response.status === 403) {
          ElMessage.error('权限不足，请重新登录')
          router.push('/login')
        } else {
          ElMessage.error(form.value.id ? '更新失败: 请检查API连接' : '新增失败: 请检查API连接')
        }
      } finally {
        submitting.value = false
      }
    }
  })
}

// 确保在组件挂载时检查权限并设置请求头
onMounted(() => {
  if (checkAuth()) {
    fetchArticles()
  }
})
</script>

<style scoped>
.article-container {
  padding: 20px;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.el-table {
  margin-top: 20px;
}

.article-form {
  margin: 0 auto;
}

.content-item {
  width: 100%;
}

.editor-tabs {
  width: 100%;
  min-height: 400px;
}

.content-editor {
  width: 100%;
  font-family: monospace;
}

.markdown-preview {
  min-height: 400px;
  max-height: 600px;
  overflow-y: auto;
  padding: 16px;
  border: 1px solid #ebeef5;
  background-color: #fff;
}

.form-actions {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

/* Add some basic markdown styling for the preview */
.markdown-preview :deep(h1) {
  font-size: 2em;
  margin-top: 0.67em;
  margin-bottom: 0.67em;
}

.markdown-preview :deep(h2) {
  font-size: 1.5em;
  margin-top: 0.83em;
  margin-bottom: 0.83em;
}

.markdown-preview :deep(p) {
  margin: 1em 0;
}

.markdown-preview :deep(code) {
  background-color: #f5f5f5;
  padding: 0.2em 0.4em;
  border-radius: 3px;
  font-family: monospace;
}

.markdown-preview :deep(pre) {
  background-color: #f5f5f5;
  padding: 1em;
  border-radius: 5px;
  overflow-x: auto;
}

.markdown-preview :deep(blockquote) {
  border-left: 4px solid #ddd;
  padding-left: 1em;
  margin-left: 0;
  color: #666;
}

.markdown-preview :deep(img) {
  max-width: 100%;
}
</style>