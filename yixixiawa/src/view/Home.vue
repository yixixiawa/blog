<template>
    <div :class="theme">
        <el-container class="home-container">
            <el-header class="header">
                <h1>Welcome</h1>
                <div class="theme-switch">
                    <el-switch v-model="theme" :active-value="'dark'" :inactive-value="'light'" class="simple-switch" />
                </div>
            </el-header>

            <el-main class="content-container">
                <el-row :gutter="20">
                    <el-col v-for="item in content" :key="item.title" :xs="24" :sm="12" :md="8" :lg="6">
                        <el-card class="content-card" shadow="hover">
                            <router-link
                                :to="{ name: 'Detail', params: { data: item.data, title: item.title, content: item.content } }">
                                <div class="card-content">
                                    <h2>[{{ item.data }}] -- {{ item.title }}</h2>
                                    <p>{{ item.content }}</p>
                                </div>
                            </router-link>
                        </el-card>
                    </el-col>
                </el-row>
            </el-main>
        </el-container>
    </div>
</template>

<script setup lang="ts">
import { ref } from "vue"
import { Sunny, Moon } from '@element-plus/icons-vue'

// 切换主题
const theme = ref('light')
// 切换主题触发器
function switchTheme() {
    theme.value = theme.value === 'light' ? 'dark' : 'light'
}


// 选择数据内容后输出相关信息，传值传输到详情页

const content = ref([
    {
        data: '2025-2-18',
        title: "标题1",
        content: "内容1",
        alias: 'Detail'
    },
    {
        data: '2025-2-19',
        title: "标题2",
        content: "内容2"
    },
])
</script>

<style lang="sass">
@use "@/sass/Home.sass"
</style>