<template>
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑文章' : '新增文章'" width="80%" destroy-on-close>
        <el-form :model="form" :rules="rules" ref="formRef" label-width="100px" class="article-form">
            <el-form-item label="标题" prop="title">
                <el-input v-model="form.title" placeholder="请输入文章标题"></el-input>
            </el-form-item>

            <el-form-item label="简介" prop="briefIntroduction">
                <el-input type="textarea" v-model="form.briefIntroduction" :rows="8" placeholder="请输入文章简介，会显示在文章列表中"
                    maxlength="200" show-word-limit></el-input>
            </el-form-item>

            <el-form-item label="标签">
                <el-select v-model="form.tagIds" multiple placeholder="请选择标签" style="width: 100%">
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
                    <el-button type="text" size="small" @click="$emit('openTagManager')" style="margin-left: 10px;">
                        管理标签
                    </el-button>
                </div>
            </el-form-item>

            <el-form-item label="内容" prop="content" class="content-item">
                <div class="markdown-editor">
                    <div class="editor-toolbar">
                        <el-button-group>
                            <el-button size="small" :type="previewMode === 'edit' ? 'primary' : ''"
                                @click="previewMode = 'edit'">
                                编辑
                            </el-button>
                            <el-button size="small" :type="previewMode === 'split' ? 'primary' : ''"
                                @click="previewMode = 'split'">
                                分栏预览
                            </el-button>
                            <el-button size="small" :type="previewMode === 'preview' ? 'primary' : ''"
                                @click="previewMode = 'preview'">
                                预览
                            </el-button>
                        </el-button-group>
                        <div class="editor-tips">
                            支持 Markdown 语法
                        </div>
                    </div>

                    <div class="editor-content" :class="`mode-${previewMode}`">
                        <!-- 编辑器 -->
                        <div class="editor-pane" v-if="previewMode === 'edit' || previewMode === 'split'">
                            <el-input type="textarea" v-model="form.content" :rows="20"
                                placeholder="请输入文章内容，支持 Markdown 语法" resize="none" class="content-editor"
                                @keydown.tab.prevent="handleTabKey"></el-input>
                        </div>

                        <!-- 预览区域 -->
                        <div class="preview-pane" v-if="previewMode === 'preview' || previewMode === 'split'">
                            <div class="preview-content" v-html="renderedMarkdown"></div>
                        </div>
                    </div>
                </div>
            </el-form-item>

            <el-form-item class="form-actions">
                <el-button @click="handleCancel">取消</el-button>
                <el-button type="primary" @click="handleSubmit" :loading="submitting">保存</el-button>
            </el-form-item>
        </el-form>
    </el-dialog>
</template>

<script setup lang="ts">
import { ref, watch, nextTick, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { InfoFilled } from '@element-plus/icons-vue'
import { marked } from 'marked'
import content from '@/script/content'
import TagService from '@/script/Tag'

// Props
interface Props {
    visible: boolean
    articleData?: any
    availableTags: any[]
}

const props = withDefaults(defineProps<Props>(), {
    visible: false,
    articleData: null,
    availableTags: () => []
})

// Emits
const emit = defineEmits<{
    'update:visible': [value: boolean]
    'success': []
    'openTagManager': []
}>()

// 双向绑定的 visible 属性
const dialogVisible = computed({
    get: () => props.visible,
    set: (value: boolean) => emit('update:visible', value)
})

// 表单数据
const form = ref({
    id: null,
    title: '',
    content: '',
    briefIntroduction: '',
    tagIds: [] as number[]
})

const formRef = ref()
const submitting = ref(false)
const isEdit = ref(false)
const previewMode = ref<'edit' | 'split' | 'preview'>('edit')

// Markdown 渲染
const renderedMarkdown = computed(() => {
    if (!form.value.content) {
        return '<p>请输入内容...</p>'
    }

    // 配置 marked 选项
    marked.setOptions({
        breaks: true,
        gfm: true
    })

    return marked(form.value.content)
})

// 表单验证规则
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

// 监听父组件传入的文章数据
watch(() => props.articleData, async (newData) => {
    if (newData) {
        isEdit.value = true
        form.value = {
            ...newData,
            tagIds: []
        }
        // 获取文章标签
        await fetchArticleTags(newData.id)
    } else {
        isEdit.value = false
        resetForm()
    }
}, { immediate: true })

// 重置表单
const resetForm = () => {
    form.value = {
        id: null,
        title: '',
        content: '',
        briefIntroduction: '',
        tagIds: []
    }
}

// 处理Tab键，插入制表符而不是切换焦点
const handleTabKey = (e: any) => {
    e.preventDefault()
    const textarea = e.target
    const start = textarea.selectionStart
    const end = textarea.selectionEnd

    const newText = form.value.content.substring(0, start) +
        '    ' +
        form.value.content.substring(end)

    form.value.content = newText

    nextTick(() => {
        textarea.selectionStart = textarea.selectionEnd = start + 4
    })
}

// 获取文章标签
const fetchArticleTags = async (articleId: any) => {
    if (!articleId) return

    try {
        const tags = await TagService.getArticleTags(articleId)
        form.value.tagIds = tags.map((tag: any) => tag.tagId)
    } catch (error) {
        console.error('Error fetching article tags:', error)
    }
}

// 取消操作
const handleCancel = () => {
    emit('update:visible', false)
    resetForm()
}

// 提交表单
const handleSubmit = async () => {
    if (!formRef.value) return

    await formRef.value.validate(async (valid: any) => {
        if (valid) {
            try {
                submitting.value = true

                const submitData = {
                    ...form.value,
                    tagIds: form.value.tagIds || [],
                    createTime: form.value.id ? undefined : new Date().toISOString()
                }

                let response
                if (form.value.id) {
                    response = await content.updateArticle(form.value.id, submitData)
                } else {
                    response = await content.addArticle(submitData)
                }

                if (response && response.data) {
                    if (response.code === 200) {
                        ElMessage.success(form.value.id ? '更新成功' : '新增成功')
                        emit('update:visible', false)
                        emit('success')
                        resetForm()
                    } else {
                        ElMessage.error(`操作失败: ${response.data.msg || '未知错误'}`)
                    }
                } else {
                    ElMessage.error('服务器响应异常')
                }
            } catch (error: any) {
                console.error('提交失败', error)
                ElMessage.error(form.value.id ? '更新失败: 请检查API连接' : '新增失败: 请检查API连接')
            } finally {
                submitting.value = false
            }
        }
    })
}
</script>

<style lang="sass" scoped>
@use "@/sass/ArticleEditor.sass";
</style>
