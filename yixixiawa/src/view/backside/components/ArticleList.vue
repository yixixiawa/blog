<template>
    <el-table :data="articles" style="width: 100%" v-loading="loading || false">
        <el-table-column prop="title" label="标题" width="180">
            <template #default="scope">
                <el-tooltip :content="scope.row.title" placement="top" :disabled="scope.row.title.length <= 20">
                    <span>{{ scope.row.title.length > 20 ? scope.row.title.slice(0, 20) + '...' : scope.row.title
                        }}</span>
                </el-tooltip>
            </template>
        </el-table-column>

        <el-table-column prop="briefIntroduction" label="简介" width="200">
            <template #default="scope">
                <el-tooltip :content="scope.row.briefIntroduction" placement="top"
                    :disabled="!scope.row.briefIntroduction || scope.row.briefIntroduction.length <= 30">
                    <span>{{ scope.row.briefIntroduction ? (scope.row.briefIntroduction.length > 30 ?
                        scope.row.briefIntroduction.slice(0, 30) + '...' : scope.row.briefIntroduction) : '无简介'
                        }}</span>
                </el-tooltip>
            </template>
        </el-table-column>

        <el-table-column prop="content" label="内容" min-width="200">
            <template #default="scope">
                <el-tooltip :content="scope.row.content" placement="top"
                    :disabled="!scope.row.content || scope.row.content.length <= 50">
                    <span>{{ scope.row.content ? (scope.row.content.length > 50 ? scope.row.content.slice(0, 50) + '...'
                        : scope.row.content) : '无内容' }}</span>
                </el-tooltip>
            </template>
        </el-table-column>

        <el-table-column prop="createTime" label="创建时间" width="180">
            <template #default="scope">
                <span>{{ formatDate(scope.row.createTime) }}</span>
            </template>
        </el-table-column>

        <el-table-column prop="updateTime" label="更新时间" width="180">
            <template #default="scope">
                <span>{{ formatDate(scope.row.updateTime) }}</span>
            </template>
        </el-table-column>

        <el-table-column label="操作" width="180" fixed="right">
            <template #default="scope">
                <el-button @click="$emit('edit', scope.row)" type="primary" size="small">编辑</el-button>
                <el-button @click="handleDelete(scope.row)" type="danger" size="small">删除</el-button>
            </template>
        </el-table-column>
    </el-table>

    <div class="empty-state" v-if="!loading && articles.length === 0">
        <el-empty description="暂无文章数据">
            <el-button type="primary" @click="$emit('add')">创建第一篇文章</el-button>
        </el-empty>
    </div>
</template>

<script setup lang="ts">
import { ElMessage, ElMessageBox } from 'element-plus'
import content from '@/script/content'

// Props
interface Props {
    articles: any[]
    loading?: boolean
}

const props = withDefaults(defineProps<Props>(), {
    articles: () => [],
    loading: false
})

// Emits
const emit = defineEmits<{
    'edit': [article: any]
    'add': []
    'refresh': []
}>()

// 格式化日期
const formatDate = (dateString: string) => {
    if (!dateString) return '—'
    try {
        const date = new Date(dateString)
        return date.toLocaleString('zh-CN', {
            year: 'numeric',
            month: '2-digit',
            day: '2-digit',
            hour: '2-digit',
            minute: '2-digit'
        })
    } catch {
        return dateString
    }
}

// 删除文章
const handleDelete = async (row: any) => {
    try {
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

        const response = await content.deleteArticle(row.id)

        if (response && response.code === 200) {
            ElMessage.success('文章删除成功')
            emit('refresh')
        } else {
            ElMessage.error(response?.message || '删除失败，请稍后重试')
        }
    } catch (error) {
        if (error !== 'cancel' && error !== 'close') {
            console.error('删除文章失败:', error)
            ElMessage.error('删除文章失败，请检查网络连接')
        }
    }
}
</script>

<style lang="scss" scoped>
.empty-state {
    margin-top: 40px;
    text-align: center;
}
</style>
