<template>
    <el-menu :default-active="selectedTag" class="sidebar-menu" @select="handleTagSelect">
        <el-menu-item index="all">
            <el-icon>
                <House />
            </el-icon>
            <span>全部文章</span>
        </el-menu-item>
        <el-divider content-position="center">标签分类</el-divider>
        <el-menu-item v-for="tagItem in tags" :key="tagItem.tagId" :index="tagItem.tagId.toString()">
            <span class="tag-color" :style="{ backgroundColor: tagItem.color || '#409EFF' }"></span>
            <span class="tag-name">{{ tagItem.tagName }}</span>
            <el-badge :value="getTagArticleCount?.(tagItem.tagId)" class="tag-badge"
                v-if="getTagArticleCount && getTagArticleCount(tagItem.tagId) > 0" />
        </el-menu-item>
    </el-menu>
</template>

<script setup lang="ts">
import { House } from '@element-plus/icons-vue'

interface Tag {
    tagId: number
    tagName: string
    color?: string
    description?: string
}

interface Props {
    tags?: Tag[]
    selectedTag?: string
    getTagArticleCount?: (tagId: number) => number
}

interface Emits {
    (e: 'tagSelect', tagId: string): void
}

const props = withDefaults(defineProps<Props>(), {
    tags: () => [],
    selectedTag: 'all',
    getTagArticleCount: () => () => 0
})

const emit = defineEmits<{
    tagSelect: [tagId: string]
}>()

const handleTagSelect = (tagId: string) => {
    emit('tagSelect', tagId)
}
</script>

<!-- 非scoped样式用于导入模块化SASS -->
<style lang="sass">
@use "@/sass/BlogAside.sass"
</style>

<!-- scoped样式用于组件保护 -->
<style lang="sass" scoped>
@use "@/sass/BlogAside.sass"
</style>
