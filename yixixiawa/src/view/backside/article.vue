<template>
  <el-container class="article-container">
    <el-header class="header">
      <h2>文章管理</h2>
      <el-button type="primary" @click="openDialog">新增文章</el-button>
    </el-header>
    <el-main>
      <el-table :data="articles" style="width: 100%">
        <el-table-column prop="title" label="标题" width="180"></el-table-column>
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

    <el-dialog :visible.sync="dialogVisible" :title="dialogTitle">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title"></el-input>
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input type="textarea" v-model="form.content"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </el-container>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import content from '@/script/content'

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

const openDialog = () => {
  dialogTitle.value = '新增文章'
  form.value = {
    id: null,
    title: '',
    content: '',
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

onMounted(fetchArticles)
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
</style>