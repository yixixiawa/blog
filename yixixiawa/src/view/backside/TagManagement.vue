<template>
  <div class="header">
    <h2>标签管理</h2>
    <el-button type="primary" @click="openAddTagDialog">新增标签</el-button>
  </div>

  <el-table v-loading="loading" :data="tags" border stripe highlight-current-row>
    <el-table-column prop="tagId" label="ID" width="80"></el-table-column>
    <el-table-column prop="tagName" label="标签名称" width="180"></el-table-column>
    <el-table-column prop="tagAlias" label="别名" width="180"></el-table-column>
    <el-table-column prop="description" label="描述"></el-table-column>
    <el-table-column label="颜色" width="120">
      <template #default="scope">
        <div class="color-preview" :style="{ backgroundColor: scope.row.color || '#409EFF' }"></div>
        <span>{{ scope.row.color || '#409EFF' }}</span>
      </template>
    </el-table-column>
    <el-table-column label="状态" width="100">
      <template #default="scope">
        <el-tag type="success" v-if="scope.row.isActive">启用</el-tag>
        <el-tag type="info" v-else>禁用</el-tag>
      </template>
    </el-table-column>
    <el-table-column label="操作" width="200">
      <template #default="scope">
        <el-button size="small" type="primary" @click="handleEdit(scope.row)">编辑</el-button>
        <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
      </template>
    </el-table-column>
  </el-table>

  <div class="pagination-container" v-if="tags.length > 0">
    <el-pagination layout="total, prev, pager, next" :total="total" :page-size="pageSize" :current-page="currentPage"
      @current-change="handlePageChange" />
  </div>

  <el-empty v-if="!loading && tags.length === 0" description="暂无标签数据" class="empty-block" />
  <!-- 标签表单对话框 -->
  <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑标签' : '新增标签'" width="50%" destroy-on-close
    custom-class="tag-dialog">
    <el-form ref="tagFormRef" :model="tagForm" :rules="rules" label-width="100px" status-icon class="tag-form">
      <el-form-item label="标签名称" prop="tagName">
        <el-input v-model="tagForm.tagName" placeholder="请输入标签名称" />
      </el-form-item>
      <el-form-item label="别名" prop="tagAlias">
        <el-input v-model="tagForm.tagAlias" placeholder="请输入标签别名" />
      </el-form-item>
      <el-form-item label="描述" prop="description">
        <el-input type="textarea" v-model="tagForm.description" :rows="3" placeholder="请输入标签描述" />
      </el-form-item>
      <el-form-item label="颜色" prop="color">
        <div class="color-picker-container">
          <el-color-picker v-model="tagForm.color" show-alpha />
          <span class="color-text">{{ tagForm.color }}</span>
          <div class="color-preview" :style="{ backgroundColor: tagForm.color }"></div>
        </div>
      </el-form-item>
      <el-form-item label="状态" prop="isActive">
        <el-switch v-model="tagForm.isActive" active-text="启用" inactive-text="禁用" />
      </el-form-item>
      <el-form-item label="显示顺序" prop="displayOrder">
        <el-input-number v-model="tagForm.displayOrder" :min="0" :max="999" />
      </el-form-item>
      <el-form-item label="图标" prop="icon">
        <el-input v-model="tagForm.icon" placeholder="请输入图标名称或代码" />
      </el-form-item>
    </el-form>
    <template #footer>
      <span class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitting">
          确认
        </el-button>
      </span>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, onMounted, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import TagService from '@/script/Tag'
import { useRouter } from 'vue-router'

const router = useRouter()

// 页面状态
const loading = ref(false)
const submitting = ref(false)
const tags = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 对话框状态
const dialogVisible = ref(false)
const isEdit = ref(false)
const tagFormRef = ref()

// 表单数据
const tagForm = reactive({
  tagId: null as number | null,
  tagName: '',
  tagAlias: '',
  description: '',
  color: '#409EFF',
  isActive: true,
  displayOrder: 0,
  icon: ''
})

// 表单验证规则
const rules = {
  tagName: [
    { required: true, message: '请输入标签名称', trigger: 'blur' },
    { min: 1, max: 30, message: '长度在 1 到 30 个字符', trigger: 'blur' }
  ],
  tagAlias: [
    { max: 30, message: '长度不能超过 30 个字符', trigger: 'blur' }
  ],
  description: [
    { max: 255, message: '长度不能超过 255 个字符', trigger: 'blur' }
  ]
}

// 检查认证状态
const checkAuth = () => {
  const token = localStorage.getItem('auth_token')
  if (!token) {
    ElMessage.error('您尚未登录或登录已过期，请重新登录')
    router.push('/login')
    return false
  }
  return true
}

// 获取标签列表
const fetchTags = async () => {
  if (!checkAuth()) return
  loading.value = true
  try {
    const tagList = await TagService.getAllTags()
    tags.value = tagList
    total.value = tagList.length
  } catch (error: any) {
    console.error('获取标签列表失败:', error)
    // 优化错误消息显示
    let errorMessage = '';
    if (error instanceof Error) {
      errorMessage = error.message;
    } else if (typeof error === 'string') {
      errorMessage = error;
    } else if (error?.response?.data?.message) {
      errorMessage = error.response.data.message;
    } else {
      errorMessage = '获取标签列表失败';
    }
    ElMessage.error(errorMessage);
  } finally {
    loading.value = false
  }
}

// 打开新增标签对话框
const openAddTagDialog = () => {
  isEdit.value = false
  Object.assign(tagForm, {
    tagId: null,
    tagName: '',
    tagAlias: '',
    description: '',
    color: '#409EFF',
    isActive: true,
    displayOrder: 0,
    icon: ''
  })
  dialogVisible.value = true
}

// 编辑标签
const handleEdit = (row: any) => {
  isEdit.value = true
  Object.assign(tagForm, {
    tagId: row.tagId,
    tagName: row.tagName,
    tagAlias: row.tagAlias,
    description: row.description,
    color: row.color || '#409EFF',
    isActive: row.isActive !== false,
    displayOrder: row.displayOrder || 0,
    icon: row.icon || ''
  })
  dialogVisible.value = true
}

// 删除标签
const handleDelete = async (row: any) => {
  if (!checkAuth()) return

  try {
    await ElMessageBox.confirm(
      `确定要删除标签 "${row.tagName}" 吗？`,
      '警告',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    await TagService.deleteTag(row.tagId)
    ElMessage.success('删除标签成功')
    fetchTags()
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('删除标签失败:', error)
      // 优化错误消息显示
      let errorMessage = '';
      if (error instanceof Error) {
        errorMessage = error.message;
      } else if (typeof error === 'string') {
        errorMessage = error;
      } else if (error?.response?.data?.message) {
        errorMessage = error.response.data.message;
      } else {
        errorMessage = '删除标签失败';
      }
      ElMessage.error(errorMessage);
    }
  }
}

// 提交表单
const submitForm = async () => {
  if (!checkAuth()) return
  if (!tagFormRef.value) return

  try {
    const valid = await tagFormRef.value.validate()
    if (!valid) return

    submitting.value = true

    if (isEdit.value) {
      const { tagId, ...tagData } = tagForm
      await TagService.updateTag(tagForm.tagId!, tagData)
      ElMessage.success('更新标签成功')
    } else {
      const { tagId, ...tagData } = tagForm
      await TagService.createTag(tagData)
      ElMessage.success('创建标签成功')
    }

    // 成功后关闭对话框并刷新数据
    dialogVisible.value = false
    await fetchTags()

  } catch (error: any) {
    console.error('保存标签失败:', error);
    // 优化错误消息显示
    let errorMessage = '';
    if (error instanceof Error) {
      errorMessage = error.message;
    } else if (typeof error === 'string') {
      errorMessage = error;
    } else if (error?.response?.data?.message) {
      errorMessage = error.response.data.message;
    } else {
      errorMessage = isEdit.value ? '更新标签失败' : '创建标签失败';
    }
    ElMessage.error(errorMessage);
  } finally {
    submitting.value = false
  }
}

// 分页处理
const handlePageChange = (page: number) => {
  currentPage.value = page
}

// 初始化
onMounted(() => {
  fetchTags()
})
</script>

<style lang="sass">
@use '@/sass/tagmanagement.sass'

.color-preview
  display: inline-block
  width: 20px
  height: 20px
  border-radius: 4px
  margin-right: 8px
  vertical-align: middle

.color-text
  margin-left: 10px
  vertical-align: middle
  
.pagination-container
  margin-top: 20px
  display: flex
  justify-content: center

// Enhanced dialog styling
.tag-dialog
  border-radius: 8px
  overflow: hidden
  
  .el-dialog__header
    padding: 20px
    border-bottom: 1px solid #EBEEF5
    margin-right: 0
    
  .el-dialog__body
    padding: 20px
    
  .el-dialog__footer
    padding: 15px 20px
    border-top: 1px solid #EBEEF5

.tag-form
  .el-form-item
    margin-bottom: 18px
    
  .color-picker-container
    display: flex
    align-items: center
    
    .el-color-picker
      margin-right: 10px
      
// Dark mode support for dialog
.dark .tag-dialog
  background-color: #252525
  
  .el-dialog__header
    background-color: #1e1e1e
    border-bottom-color: #333
    
    .el-dialog__title
      color: #e0e0e0
      
  .el-dialog__body
    color: #e0e0e0
    
  .el-dialog__footer
    border-top-color: #333
    
  .el-form-item__label
    color: #c0c4cc
    
  .el-input__wrapper
    background-color: rgba(0, 0, 0, 0.3)
    border-color: rgba(255, 255, 255, 0.1)
    
  .el-textarea__inner
    background-color: rgba(0, 0, 0, 0.3)
    border-color: rgba(255, 255, 255, 0.1)
    color: #e0e0e0
</style>