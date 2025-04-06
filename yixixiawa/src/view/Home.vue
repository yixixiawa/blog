<template>
    <div :class="theme">
        <app-header :title="'Welcome'" v-model:theme="theme" />
        <el-container class="home-container">
            <el-main class="content-container">
                <el-row :gutter="20">
                    <el-col v-for="item in content" :key="item.id" :xs="24" :sm="24" :md="24" :lg="12">
                        <el-card class="content-card" shadow="hover">
                            <router-link :to="{ name: 'Detail', query: { id: item.id } }">
                                <div class="card-content">
                                    <h2>{{ item.title }}</h2>
                                    <p class="briefintroduction"><span v-html="item.briefIntroduction"></span></p>
                                    <p>浏览量: {{ item.viewCount }}</p>
                                    <div class="time">
                                        <p>最后一次更新时间: {{ item.updateTime }}</p>
                                    </div>
                                </div>
                            </router-link>
                        </el-card>
                    </el-col>
                </el-row>
                <div v-if="loading">加载中...</div>
                <div v-if="error">{{ error }}</div>
                <div v-if="!loading && content.length === 0">暂无内容</div>
            </el-main>
        </el-container>
    </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from "vue"
import '@/script/content'
import ContentItem from '@/script/content'
import AppHeader from '@/components/AppHeader.vue'

const content = ref([]);
const loading = ref(false);
const error = ref('');

// 切换主题
const theme = ref('light');

// 获取内容数据
async function getContentdata() {
    loading.value = true;
    error.value = '';
    try {
        const response = await ContentItem.getContentItem();
        console.log('API Response raw:', response);

        // Check if response has a data property and handle accordingly
        if (response && response.data) {
            // Check if response.data is an array
            if (Array.isArray(response.data)) {
                content.value = response.data;
            }
            // If response.data contains a nested data property (common API pattern)
            else if (response.data.data && Array.isArray(response.data.data)) {
                content.value = response.data.data;
            }
            // If response.data is an object with content items
            else if (typeof response.data === 'object') {
                content.value = [response.data];
            }

            console.log('Processed content data:', content.value);
        } else {
            console.error('Unexpected API response format:', response);
            error.value = '获取数据格式不正确';
        }
    } catch (err) {
        console.error('Failed to fetch content:', err);
        error.value = '获取数据失败，请稍后再试';
    } finally {
        loading.value = false;
    }
}

// 在组件挂载后获取数据
onMounted(() => {
    getContentdata();
})
</script>

<style lang="sass">
@use "@/sass/Home.sass"
</style>