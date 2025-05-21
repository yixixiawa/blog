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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="80%" destroy-on-close>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px" class="article-form">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入文章标题"></el-input>
        </el-form-item>

        <el-form-item label="简介" prop="briefIntroduction">
          <el-input type="textarea" v-model="form.briefIntroduction" rows="8" placeholder="请输入文章简介，会显示在文章列表中"
            maxlength="200" show-word-limit></el-input>
        </el-form-item>

        <el-form-item label="标签">
          <el-select v-model="form.tagIds" multiple placeholder="请选择标签" style="width: 100%"
            :popper-class="theme === 'dark' ? 'tag-select-dropdown-dark' : ''">
            <el-option v-for="tag in availableTags" :key="tag.tagId" :label="tag.tagName" :value="tag.tagId">
              <div class="tag-option">
                <span :style="{ color: tag.color || '#409EFF' }">{{ tag.tagName }}</span>
                <span class="tag-alias" v-if="tag.tagAlias">({{ tag.tagAlias }})</span>
              </div>
            </el-option>
          </el-select>
          <div class="tag-note">
            <el-icon>
              <InfoFilled />
            </el-icon>
            <span>可以选择多个标签，或者为文章创建新标签</span>
            <el-button type="text" size="small" @click="openTagManager" style="margin-left: 10px;">
              管理标签
            </el-button>
          </div>
        </el-form-item>
        <el-form-item label="内容" prop="content" class="content-item">
          <el-tabs type="border-card" class="editor-tabs">
            <el-tab-pane label="编辑">
              <div class="editor-toolbar">
                <el-upload action="/api/upload" :show-file-list="false" :before-upload="beforeImageUpload"
                  :on-success="handleImageSuccess" :on-error="handleImageError" accept="image/*">
                  <el-button size="small" type="primary" :loading="imageUploading">
                    <el-icon>
                      <Picture />
                    </el-icon> 插入图片
                  </el-button>
                </el-upload>
                <el-tooltip content="支持Markdown格式" placement="top">
                  <el-icon>
                    <InfoFilled />
                  </el-icon>
                </el-tooltip>
              </div>
              <el-input type="textarea" v-model="form.content" :rows="15" placeholder="请输入文章内容，支持Markdown格式"
                resize="none" class="content-editor" @keydown.tab.prevent="handleTabKey"></el-input>
            </el-tab-pane>
            <el-tab-pane label="预览">
              <div class="markdown-preview" v-html="safePreviewContent"></div>
            </el-tab-pane>
          </el-tabs>
        </el-form-item>
        <el-form-item class="form-actions">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit" :loading="submitting">保存</el-button>
        </el-form-item>
      </el-form>
    </el-dialog>

    <!-- 标签管理对话框 -->
    <el-dialog v-model="tagDialogVisible" title="标签管理" width="50%" append-to-body>
      <div class="tag-manager">
        <div class="tag-list">
          <el-table :data="availableTags" stripe>
            <el-table-column prop="tagName" label="标签名"></el-table-column>
            <el-table-column prop="tagAlias" label="别名"></el-table-column>
            <el-table-column label="颜色" width="100">
              <template #default="scope">
                <div class="color-preview" :style="{ backgroundColor: scope.row.color || '#409EFF' }"></div>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150">
              <template #default="scope">
                <el-button type="primary" size="small" @click="editTag(scope.row)">编辑</el-button>
                <el-button type="danger" size="small" @click="deleteTag(scope.row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
        <div class="tag-form">
          <el-button type="primary" @click="openTagForm">新增标签</el-button>
        </div>
      </div>
    </el-dialog>

    <!-- 标签编辑对话框 -->
    <el-dialog v-model="tagFormVisible" :title="tagForm.id ? '编辑标签' : '新增标签'" width="40%" append-to-body>
      <el-form :model="tagForm" ref="tagFormRef" label-width="80px">
        <el-form-item label="标签名" prop="tagName" :rules="[{ required: true, message: '请输入标签名', trigger: 'blur' }]">
          <el-input v-model="tagForm.tagName" placeholder="请输入标签名"></el-input>
        </el-form-item>
        <el-form-item label="别名" prop="tagAlias">
          <el-input v-model="tagForm.tagAlias" placeholder="请输入标签别名"></el-input>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="tagForm.description" placeholder="请输入标签描述"></el-input>
        </el-form-item>
        <el-form-item label="颜色" prop="color">
          <el-color-picker v-model="tagForm.color"></el-color-picker>
        </el-form-item>
        <el-form-item>
          <el-button @click="tagFormVisible = false">取消</el-button>
          <el-button type="primary" @click="saveTag">保存</el-button>
        </el-form-item>
      </el-form>
    </el-dialog>
  </el-container>
</template>

<script setup lang="ts">
import { ref, onMounted, computed, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import content from '@/script/content'
import { processContent } from '@/script/markdown'
import axios from 'axios'
import { useRouter } from 'vue-router'
import { Picture, InfoFilled } from '@element-plus/icons-vue'

const router = useRouter()
const theme = ref('light')

const articles = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const form = ref({
  id: null,
  title: '',
  content: '',
  briefIntroduction: '',
  tagIds: [] // 存储选中的标签ID数组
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

// 改进预览功能
const safePreviewContent = computed(() => {
  try {
    return form.value.content ? processContent(form.value.content) : '';
  } catch (error) {
    console.error('Markdown processing error:', error);
    return `<div class="error-message">Markdown渲染错误: ${error.message || '未知错误'}</div>`;
  }
})

// 仍然保留原来的预览计算属性以保持兼容性
const previewContent = computed(() => {
  return form.value.content ? processContent(form.value.content) : ''
})

// 处理Tab键，插入制表符而不是切换焦点
const handleTabKey = (e) => {
  e.preventDefault() // 阻止默认行为（焦点切换）

  const textarea = e.target
  const start = textarea.selectionStart
  const end = textarea.selectionEnd

  // 插入制表符（4个空格）
  const newText = form.value.content.substring(0, start) +
    '    ' +
    form.value.content.substring(end)

  form.value.content = newText

  // 设置新的光标位置
  nextTick(() => {
    textarea.selectionStart = textarea.selectionEnd = start + 4
  })
}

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

// 标签相关
const availableTags = ref([])
const tagDialogVisible = ref(false)
const tagFormVisible = ref(false)
const tagForm = ref({
  id: null,
  tagName: '',
  tagAlias: '',
  description: '',
  color: '#409EFF'
})
const tagFormRef = ref()

// 获取所有标签
const fetchTags = async () => {
  try {
    if (!checkAuth()) return

    const response = await axios.get('/api/tag')
    if (response.data && response.data.code === 200 && response.data.data) {
      availableTags.value = response.data.data
    } else {
      console.warn('Failed to fetch tags:', response.data)
    }
  } catch (error) {
    console.error('Error fetching tags:', error)
    ElMessage.error('获取标签列表失败')
  }
}

// 打开标签管理对话框
const openTagManager = () => {
  tagDialogVisible.value = true
  fetchTags()
}

// 打开标签表单
const openTagForm = () => {
  tagForm.value = {
    id: null,
    tagName: '',
    tagAlias: '',
    description: '',
    color: '#409EFF'
  }
  tagFormVisible.value = true
}

// 编辑标签
const editTag = (tag) => {
  tagForm.value = {
    id: tag.tagId,
    tagName: tag.tagName,
    tagAlias: tag.tagAlias,
    description: tag.description,
    color: tag.color || '#409EFF'
  }
  tagFormVisible.value = true
}

// 删除标签
const deleteTag = async (tag) => {
  try {
    await ElMessageBox.confirm(`确定要删除标签 "${tag.tagName}" 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    const response = await axios.delete(`/api/tag/${tag.tagId}`)
    if (response.data && response.data.code === 200) {
      ElMessage.success('删除标签成功')
      fetchTags()
    } else {
      ElMessage.error(response.data?.message || '删除标签失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Delete tag error:', error)
      ElMessage.error('删除标签失败')
    }
  }
}

// 保存标签
const saveTag = async () => {
  try {
    if (!tagFormRef.value) return

    await tagFormRef.value.validate(async (valid) => {
      if (!valid) return

      const isUpdate = tagForm.value.id !== null
      const url = isUpdate ? `/api/tag/${tagForm.value.id}` : '/api/tag'
      const method = isUpdate ? 'put' : 'post'

      const requestData = {
        tagName: tagForm.value.tagName,
        tagAlias: tagForm.value.tagAlias,
        description: tagForm.value.description,
        color: tagForm.value.color,
        isActive: true
      }

      if (isUpdate) {
        requestData.tagId = tagForm.value.id
      }

      const response = await axios[method](url, requestData)

      if (response.data && response.code === 200) {
        ElMessage.success(isUpdate ? '更新标签成功' : '创建标签成功')
        tagFormVisible.value = false
        fetchTags()
      } else {
        ElMessage.error(response.data?.message || (isUpdate ? '更新标签失败' : '创建标签失败'))
      }
    })
  } catch (error) {
    console.error('Save tag error:', error)
    ElMessage.error('保存标签失败')
  }
}

// 获取文章标签
const fetchArticleTags = async (articleId) => {
  if (!articleId) return

  try {
    const response = await axios.get(`/api/tag/article/${articleId}`)
    if (response.data && response.data.code === 200) {
      // 提取标签ID列表
      form.value.tagIds = response.data.data.map(tag => tag.tagId)
    }
  } catch (error) {
    console.error('Error fetching article tags:', error)
  }
}

// 修改文章编辑方法
const editArticle = async (row) => {
  dialogTitle.value = '编辑文章'
  form.value = {
    ...row,
    tagIds: [] // 初始化标签ID数组
  }

  // 获取文章标签
  await fetchArticleTags(row.id)

  dialogVisible.value = true
}

// 修改打开新增文章对话框方法
const openDialog = async () => {
  dialogTitle.value = '新增文章'
  form.value = {
    id: null,
    title: '',
    content: '',
    briefIntroduction: '',
    tagIds: [] // 初始化空标签数组
  }
  dialogVisible.value = true
  // 确保有可用标签
  await fetchTags()
}

// 修改提交方法，包含标签处理
const handleSubmit = async () => {
  if (!formRef.value) return
  if (!checkAuth()) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        submitting.value = true

        // 构建提交数据，包含标签
        const submitData = {
          ...form.value,
          tagIds: form.value.tagIds || [], // 确保有标签ID数组
          createTime: form.value.id ? undefined : new Date().toISOString()
        }

        console.log('Submitting form data:', submitData)

        let response
        if (form.value.id) {
          response = await content.updateArticle(form.value.id, submitData)
        } else {
          response = await content.addArticle(submitData)
        }

        console.log('API response:', response)

        if (response && response.data) {
          if (response.code === 200) {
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

// 删除文章
const handleDelete = async (row) => {
  try {
    // 删除前确认对话框
    await ElMessageBox.confirm(
      `确定要删除文章 "${row.title}" 吗？此操作不可恢复！`,
      '警告',
      {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning',
        distinguishCancelAndClose: true
      }
    )

    // 用户确认后执行删除
    const response = await content.deleteArticle(row.id)

    if (response && response.code === 200) {
      ElMessage.success('文章删除成功')
      // 刷新文章列表
      await fetchArticles()
    } else {
      ElMessage.error(response?.message || '删除失败，请稍后重试')
    }
  } catch (error) {
    // 用户取消不显示错误
    if (error !== 'cancel' && error !== 'close') {
      console.error('删除文章失败:', error)
      ElMessage.error('删除文章失败，请检查网络连接')
    }
  }
}

// 图片上传相关逻辑
const imageUploading = ref(false)
const imageUploadUrl = `${import.meta.env.VITE_API_URL || ''}/upload` // 图片上传API地址

// 图片上传前的验证
const beforeImageUpload = (file: File) => {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB!')
    return false
  }

  imageUploading.value = true
  return true
}

// 图片上传成功的处理
const handleImageSuccess = (response: any, file: File) => {
  imageUploading.value = false

  if (response.code === 200 && response.data) {
    // 插入图片Markdown语法到编辑器光标位置或末尾
    const imageUrl = response.data.url
    const imageMarkdown = `![图片描述](${imageUrl})\n`

    if (form.value.content) {
      form.value.content += imageMarkdown
    } else {
      form.value.content = imageMarkdown
    }

    ElMessage.success('图片上传成功')
  } else {
    ElMessage.error(response.message || '图片上传失败')
  }
}

// 图片上传失败的处理
const handleImageError = (error: any) => {
  imageUploading.value = false
  console.error('图片上传失败:', error)
  ElMessage.error('图片上传失败，请检查网络连接')
}

// 确保在组件挂载时检查权限并设置请求头
onMounted(() => {
  if (checkAuth()) {
    fetchArticles()
    fetchTags()
  }
})
</script>

<style lang="sass">
@use '@/sass/article.sass'

.tag-option
  display: flex
  align-items: center
  justify-content: space-between
  
  .tag-alias
    color: #909399
    font-size: 12px
    margin-left: 5px

.tag-note
  display: flex
  align-items: center
  font-size: 12px
  color: #909399
  margin-top: 5px
  
  .el-icon
    margin-right: 5px
    
.tag-manager
  .tag-list
    margin-bottom: 20px
    
  .tag-form
    display: flex
    justify-content: flex-end
    
.color-preview
  width: 20px
  height: 20px
  border-radius: 4px
  display: inline-block
  
.tag-select-dropdown-dark
  background-color: #303133
  
  .el-select-dropdown__item
    color: #fff
    
    &.selected
      color: #409eff
      
    &:hover
      background-color: #363738

.markdown-preview
  padding: 15px
  overflow-y: auto
  min-height: 300px
  max-height: 500px
  line-height: 1.6
  
  // 确保Markdown内容正确显示
  .markdown-content
    h1, h2, h3, h4, h5, h6
      margin-top: 1em
      margin-bottom: 0.5em
    
    p
      margin-bottom: 1em
    
    pre
      margin-bottom: 1em
      border-radius: 6px
      overflow-x: auto
      
      code
        font-family: monospace
    
    blockquote
      padding-left: 16px
      border-left: 4px solid #dfe2e5
      color: #6a737d
      margin: 1em 0
    
    img
      max-width: 100%
      height: auto
    
    table
      border-collapse: collapse
      width: 100%
      margin-bottom: 16px
      
      th, td
        border: 1px solid #dfe2e5
        padding: 8px
        
      th
        background-color: #f6f8fa
        font-weight: 600
    
    ul, ol
      padding-left: 24px
      margin-bottom: 1em
    
    li
      margin-bottom: 0.5em

  .error-message
    color: #f56c6c
    padding: 8px
    border: 1px solid #f56c6c
    border-radius: 4px
    background-color: #fef0f0

// 深色模式下的预览样式
html.dark .markdown-preview
  code, pre
    background-color: #2d2d2d
    
  blockquote
    border-left-color: #4a4a4a
    color: #b3b3b3
    
  table
    th, td
      border-color: #4a4a4a
      
    th
      background-color: #2d2d2d
</style>