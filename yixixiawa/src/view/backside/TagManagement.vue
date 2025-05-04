<template>
  <div class="tag-management-container">
    <div class="header">
      <h2>标签管理</h2>
      <el-button type="primary" @click="openAddTagDialog">新增标签</el-button>
    </div>

    <el-table
      v-loading="loading"
      :data="tags"
      style="width: 100%"
      border
      stripe
      highlight-current-row
    >
      <el-table-column prop="tagName" label="标签名称" width="180"></el-table-column>
      <el-table-column prop="tagAlias" label="别名" width="180"></el-table-column>
      <el-table-column prop="description" label="描述"></el-table-column>
      <el-table-column label="颜色" width="100">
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
          <el-button
            size="small"
            type="primary"
            @click="handleEdit(scope.row)"
          >编辑</el-button>
          <el-button
            size="small"
            type="danger"
            @click="handleDelete(scope.row)"
          >删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-container" v-if="tags.length > 0">
      <el-pagination
        layout="total, prev, pager, next"
        :total="total"
        :page-size="pageSize"
        :current-page="currentPage"
        @current-change="handlePageChange"
      />
    </div>

    <el-empty v-if="!loading && tags.length === 0" description="暂无标签数据" class="empty-block" />

    <!-- 标签表单对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑标签' : '新增标签'"
      width="50%"
      destroy-on-close
    >
      <el-form
        ref="tagFormRef"
        :model="tagForm"
        :rules="rules"
        label-width="100px"
        status-icon
      >
        <el-form-item label="标签名称" prop="tagName">
          <el-input v-model="tagForm.tagName" placeholder="请输入标签名称" />
        </el-form-item>
        <el-form-item label="别名" prop="tagAlias">
          <el-input v-model="tagForm.tagAlias" placeholder="请输入标签别名" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            type="textarea"
            v-model="tagForm.description"
            :rows="3"
            placeholder="请输入标签描述"
          />
        </el-form-item>
        <el-form-item label="颜色" prop="color">
          <el-color-picker v-model="tagForm.color" show-alpha />
        </el-form-item>
        <el-form-item label="状态" prop="isActive">
          <el-switch
            v-model="tagForm.isActive"
            active-text="启用"
            inactive-text="禁用"
          />
        </el-form-item>
        <el-form-item label="显示顺序" prop="displayOrder">
          <el-input-number v-model="tagForm.displayOrder" :min="0" :max="999" />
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
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'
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
  tagId: null,
  tagName: '',
  tagAlias: '',
  description: '',
  color: '#409EFF',
  isActive: true,
  displayOrder: 0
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
  
  // 确保设置了全局Authorization头
  axios.defaults.headers.common['Authorization'] = `Bearer ${token}`
  return true
}

// 获取标签列表
const fetchTags = async () => {
  if (!checkAuth()) return
  
  loading.value = true
  try {
    const response = await axios.get('/api/tag')
    if (response.data && response.data.code === 200) {
      tags.value = response.data.data || []
      total.value = tags.value.length
    } else {
      ElMessage.error(response.data?.message || '获取标签列表失败')
    }
  } catch (error) {
    console.error('获取标签列表失败:', error)
    ElMessage.error('获取标签列表失败，请检查网络连接')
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
    displayOrder: 0
  })
  dialogVisible.value = true
}

// 编辑标签
const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(tagForm, {
    tagId: row.tagId,
    tagName: row.tagName,
    tagAlias: row.tagAlias,
    description: row.description,
    color: row.color || '#409EFF',
    isActive: row.isActive !== false,
    displayOrder: row.displayOrder || 0
  })
  dialogVisible.value = true
}

// 删除标签
const handleDelete = async (row) => {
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
    
    const response = await axios.delete(`/api/tag/${row.tagId}`)
    if (response.data && response.data.code === 200) {
      ElMessage.success('删除标签成功')
      fetchTags()
    } else {
      ElMessage.error(response.data?.message || '删除标签失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除标签失败:', error)
      ElMessage.error('删除标签失败')
    }
  }
}

// 提交表单
const submitForm = async () => {
  if (!checkAuth()) return
  if (!tagFormRef.value) return

  await tagFormRef.value.validate(async (valid) => {
    if (!valid) return

    submitting.value = true
    try {
      const url = isEdit.value
        ? `/api/tag/${tagForm.tagId}`
        : '/api/tag'
      const method = isEdit.value ? 'put' : 'post'

      const response = await axios[method](url, tagForm)
      
      if (response.data && response.data.code === 200) {
        ElMessage.success(isEdit.value ? '更新标签成功' : '创建标签成功')
        dialogVisible.value = false
        fetchTags()
      } else {
        ElMessage.error(response.data?.message || (isEdit.value ? '更新标签失败' : '创建标签失败'))
      }
    } catch (error) {
      console.error('保存标签失败:', error)
      if (error.response && error.response.data) {
        ElMessage.error(error.response.data.message || '操作失败')
      } else {
        ElMessage.error(isEdit.value ? '更新标签失败' : '创建标签失败')
      }
    } finally {
      submitting.value = false
    }
  })
}

const handlePageChange = (page) => {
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

.pagination-container
  margin-top: 20px
  display: flex
  justify-content: center
</style>
