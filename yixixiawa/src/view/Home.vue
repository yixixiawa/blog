<template>
    <div :class="theme">
        <el-container class="home-container">
            <el-header>
                <BlogHeader v-model:theme="theme" :title="'yixixiawa\'s blog'" :is-mobile="isMobile"
                    :show-mobile-menu="true" @toggle-menu="toggleDrawer" />
            </el-header>

            <el-container>
                <!-- 桌面端侧边栏 -->
                <el-aside v-if="!isMobile" width="220px" class="desktop-aside">
                    <BlogAside :tags="tags" :selected-tag="selectedTag" :get-tag-article-count="getTagArticleCount"
                        @tag-select="handleTagSelect" />
                </el-aside>

                <!-- 移动端抽屉 -->
                <el-drawer v-model="drawerVisible" :direction="'ltr'" :size="280" :with-header="true" title="导航菜单"
                    class="mobile-drawer">
                    <BlogAside :tags="tags" :selected-tag="selectedTag" :get-tag-article-count="getTagArticleCount"
                        @tag-select="handleTagSelect" />
                </el-drawer>

                <el-main class="content-container">
                    <!-- ...existing content... -->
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
import { ref, onMounted, computed, onUnmounted } from "vue"
import { Loading } from '@element-plus/icons-vue'
import ContentItem from '@/script/content'
import TagService from '@/script/Tag'
import BlogHeader from '@/view/backside/components/BlogHeader.vue'
import BlogAside from '@/view/backside/components/BlogAside.vue'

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
const windowWidth = ref<number>(window.innerWidth);
const drawerVisible = ref<boolean>(false);

const handleResize = () => {
    windowWidth.value = window.innerWidth;
    // 桌面端自动关闭抽屉
    if (windowWidth.value >= 660) {
        drawerVisible.value = false;
    }
};

const toggleDrawer = () => {
    drawerVisible.value = !drawerVisible.value;
};


const isMobile = computed(() => windowWidth.value < 660);

// 计算属性
const currentTagInfo = computed((): Tag | null => {
    if (selectedTag.value === 'all') return null;
    return tags.value.find(tag => tag.tagId.toString() === selectedTag.value) || null;
});

const filteredContent = computed((): Article[] => {
    // 现在直接返回content，因为数据已经在后端过滤了
    return content.value;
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
        console.error('获取文章数据失败:', err);
        error.value = '获取文章数据失败';
    } finally {
        loading.value = false;
    }
}

async function getContentByTag(tagId: number): Promise<void> {
    try {
        loading.value = true;
        error.value = '';
        const res = await ContentItem.getArticlesByTag(tagId);
        if (res && res.code === 200 && Array.isArray(res.data)) {
            content.value = res.data;
        } else if (res && Array.isArray(res.data)) {
            content.value = res.data;
        } else {
            content.value = [];
        }
    } catch (err) {
        console.error(`获取标签${tagId}的文章失败:`, err);
        error.value = '获取文章数据失败';
    } finally {
        loading.value = false;
    }
}

async function getTagData(): Promise<void> {
    try {
        // 直接使用TagService获取标签数据
        const tags_data = await TagService.getAllTags();
        tags.value = tags_data || [];
    } catch (err) {
        console.error('获取标签数据失败:', err);
        error.value = '获取标签数据失败';
        tags.value = [];
    }
}

async function handleTagSelect(tagId: string): Promise<void> {
    selectedTag.value = tagId;

    // 如果选择所有文章，重新获取全部文章数据
    if (tagId === 'all') {
        await getContentData();
    } else {
        // 否则获取特定标签下的文章
        const numericTagId = parseInt(tagId);
        if (!isNaN(numericTagId)) {
            await getContentByTag(numericTagId);
        }
    }

    // 移动端选择标签后关闭抽屉
    if (isMobile.value) {
        drawerVisible.value = false;
    }
}

function getTagArticleCount(tagId: number): number {
    // 如果当前选中的是所有文章，可以直接过滤计算
    if (selectedTag.value === 'all') {
        return content.value.filter((article: Article) =>
            article.tags && article.tags.some((tag: Tag) => tag.tagId === tagId)
        ).length;
    }

    // 如果选中的是特定标签，且就是当前标签，返回当前内容长度
    if (selectedTag.value === tagId.toString()) {
        return content.value.length;
    }

    // 其他情况需要重新计算（这种情况下数据可能不完整）
    return content.value.filter((article: Article) =>
        article.tags && article.tags.some((tag: Tag) => tag.tagId === tagId)
    ).length;
}

// 生命周期钩子
onMounted(async () => {
    // 添加窗口大小监听
    window.addEventListener('resize', handleResize);
    handleResize(); // 初始化

    try {
        await Promise.all([
            getContentData(),
            getTagData()
        ]);
    } catch (err) {
        console.error('初始化数据失败:', err);
        error.value = '初始化数据失败，请刷新页面重试';
    }
});

onUnmounted(() => {
    window.removeEventListener('resize', handleResize);
});
</script>

<style lang="sass" scoped>
@use "@/sass/Home.sass"
</style>