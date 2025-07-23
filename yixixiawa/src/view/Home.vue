<template>
    <div :class="theme">
        <el-container class="home-container">
            <el-header>
                <BlogHeader v-model:theme="theme" :title="'yixixiawa\'s blog'" />
            </el-header>
            <el-container>
                <el-aside width="220px">
                    <BlogAside :tags="tags" :selected-tag="selectedTag" :get-tag-article-count="getTagArticleCount"
                        @tag-select="handleTagSelect" />
                </el-aside>
                <el-main class="content-container">
                    <el-row :gutter="20">
                        <el-col v-for="item in filteredContent" :key="item.id" :xs="24" :sm="24" :md="24" :lg="12">
                            <el-card class="content-card" shadow="hover">
                                <router-link :to="{ name: 'Detail', query: { id: item.id } }">
                                    <div class="card-content">
                                        <h2>{{ item.title }}</h2>
                                        <p class="briefintroduction">{{ item.briefIntroduction }}</p>
                                        <div class="article-meta">
                                            <p>浏览量: {{ item.viewCount }}</p>
                                            <div class="article-tags" v-if="item.tags && item.tags.length > 0">
                                                <el-tag v-for="tag in item.tags" :key="tag.tagId" :color="tag.color"
                                                    size="small" class="article-tag">
                                                    {{ tag.tagName }}
                                                </el-tag>
                                            </div>
                                        </div>
                                        <div class="time">
                                            <p>最后一次更新时间: {{ item.updateTime }}</p>
                                        </div>
                                    </div>
                                </router-link>
                            </el-card>
                        </el-col>
                    </el-row>
                    <div v-if="loading" class="loading-container">
                        <el-icon class="is-loading" size="32">
                            <Loading />
                        </el-icon>
                        <p>加载中...</p>
                    </div>
                    <div v-if="error" class="error-container">
                        <el-alert :title="error" type="error" show-icon />
                    </div>
                    <div v-if="!loading && filteredContent.length === 0 && !error" class="empty-container">
                        <el-empty :description="selectedTag === 'all' ? '暂无内容' : '该标签下暂无文章'" :image-size="100" />
                    </div>
                </el-main>
            </el-container>
        </el-container>
    </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from "vue"
import { Loading } from '@element-plus/icons-vue'
import ContentItem from '@/script/content'
import TagService from '@/script/Tag'
import BlogHeader from '@/view/components/BlogHeader.vue'
import BlogAside from '@/view/components/BlogAside.vue'

// 定义类型接口
interface Tag {
    tagId: number
    tagName: string
    color?: string
    description?: string
}

interface Article {
    id: number
    title: string
    briefIntroduction: string
    content: string
    viewCount: number
    updateTime: string
    tags: Tag[]
}

// 响应式数据
const content = ref<Article[]>([]);
const tags = ref<Tag[]>([]);
const loading = ref<boolean>(false);
const error = ref<string>('');
const selectedTag = ref<string>('all');
const theme = ref<string>('light');

// 计算属性
const currentTagInfo = computed((): Tag | null => {
    if (selectedTag.value === 'all') return null;
    return tags.value.find(tag => tag.tagId.toString() === selectedTag.value) || null;
});

const filteredContent = computed((): Article[] => {
    if (selectedTag.value === 'all') {
        return content.value;
    }

    const tagId = parseInt(selectedTag.value);
    return content.value.filter((article: Article) =>
        article.tags && article.tags.some((tag: Tag) => tag.tagId === tagId)
    );
});

// 方法
async function getContentData(): Promise<void> {
    try {
        loading.value = true;
        error.value = '';
        const res = await ContentItem.getArticlesWithoutToken();
        if (res && res.code === 200 && Array.isArray(res.data)) {
            content.value = res.data;
        } else if (res && Array.isArray(res.data)) {
            content.value = res.data;
        } else {
            content.value = [];
        }
    } catch (err) {
        error.value = '获取文章数据失败';
    } finally {
        loading.value = false;
    }
}

async function getTagData(): Promise<void> {
    try {
        const res = await TagService.getAllTags();
        tags.value = res || [];
    } catch (err) {
        error.value = '获取标签数据失败';
    }
}

function handleTagSelect(tagId: string): void {
    selectedTag.value = tagId;
}

function getTagArticleCount(tagId: number): number {
    return content.value.filter((article: Article) =>
        article.tags && article.tags.some((tag: Tag) => tag.tagId === tagId)
    ).length;
}

// 生命周期钩子
onMounted(async () => {
    await Promise.all([
        getContentData(),
        getTagData()
    ]);
});
</script>

<style lang="sass">
@use "@/sass/Home.sass"
</style>