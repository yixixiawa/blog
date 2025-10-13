<template>
    <!-- 标签管理对话框 -->
    <el-dialog v-model="dialogVisible" title="标签管理" width="50%" append-to-body>
        <div class="tag-manager">
            <div class="tag-list">
                <el-table :data="tags" stripe>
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

        <!-- 标签编辑对话框 -->
        <el-dialog v-model="tagFormVisible" :title="tagForm.id ? '编辑标签' : '新增标签'" width="40%" append-to-body>
            <el-form :model="tagForm" ref="tagFormRef" label-width="80px">
                <el-form-item label="标签名" prop="tagName"
                    :rules="[{ required: true, message: '请输入标签名', trigger: 'blur' }]">
                    <el-input v-model="tagForm.tagName" placeholder="请输入标签名"></el-input>
                </el-form-item>
                <el-form-item label="别名" prop="tagAlias">
                    <el-input v-model="tagForm.tagAlias" placeholder="请输入标签别名"></el-input>
                </el-form-item>
                <el-form-item label="描述" prop="description">
                    <el-input v-model="tagForm.description" placeholder="请输入标签描述（默认：no description）"></el-input>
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
    </el-dialog>
</template>

<script setup lang="ts">
import { ref, watch, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import TagService from '@/script/Tag'

// Props
interface Props {
    visible: boolean
    tags: any[]
}

const props = withDefaults(defineProps<Props>(), {
    visible: false,
    tags: () => []
})

// Emits
const emit = defineEmits<{
    'update:visible': [value: boolean]
    'tagsUpdated': []
}>()

// 双向绑定的 visible 属性
const dialogVisible = computed({
    get: () => props.visible,
    set: (value: boolean) => emit('update:visible', value)
})

// 标签表单相关
const tagFormVisible = ref(false)
const tagForm = ref({
    id: null,
    tagName: '',
    tagAlias: '',
    description: '',
    color: '#409EFF'
})
const tagFormRef = ref()

// 监听 visible 变化，当打开对话框时刷新标签列表
watch(() => props.visible, (newVisible) => {
    if (newVisible) {
        emit('tagsUpdated')
    }
})

// 打开标签表单
const openTagForm = () => {
    tagForm.value = {
        id: null,
        tagName: '',
        tagAlias: '',
        description: 'no description',
        color: '#409EFF'
    }
    tagFormVisible.value = true
}

// 编辑标签
const editTag = (tag: any) => {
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
const deleteTag = async (tag: any) => {
    try {
        await ElMessageBox.confirm(`确定要删除标签 "${tag.tagName}" 吗？`, '提示', {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
        })

        await TagService.deleteTag(tag.tagId)
        ElMessage.success('删除标签成功')
        emit('tagsUpdated')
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

        await tagFormRef.value.validate(async (valid: any) => {
            if (!valid) return

            const isUpdate = tagForm.value.id !== null

            const requestData = {
                tagName: tagForm.value.tagName,
                tagAlias: tagForm.value.tagAlias,
                description: tagForm.value.description || 'no description',
                color: tagForm.value.color,
                isActive: true
            }

            if (isUpdate) {
                await TagService.updateTag(tagForm.value.id!, requestData)
                ElMessage.success('更新标签成功')
            } else {
                await TagService.createTag(requestData)
                ElMessage.success('创建标签成功')
            }

            tagFormVisible.value = false
            emit('tagsUpdated')
        })
    } catch (error) {
        console.error('Save tag error:', error)
        ElMessage.error('保存标签失败')
    }
}
</script>

<style lang="scss" scoped>
.tag-manager {
    .tag-list {
        margin-bottom: 20px;
    }

    .tag-form {
        display: flex;
        justify-content: center;
    }
}

.color-preview {
    display: inline-block;
    width: 20px;
    height: 20px;
    border-radius: 4px;
    border: 1px solid #dcdcdc;
}
</style>
