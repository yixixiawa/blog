<template>
    <div :class="theme">
        <div :class="home">
            <div class="header">
                <h1>welcome</h1>
                <button @click="switchTheme"> {{ theme }} </button>
            </div>
            <!-- 首页该展示的东西 -->

            <div v-for="item in content" :key="item.title" class="content">
                <router-link
                    :to="{ name: 'Detail', params: { data: item.data, title: item.title, content: item.content } }">
                    <h2>[{{ item.data }}] -- {{ item.title }}</h2>
                    <p>{{ item.content }}</p>
                </router-link>
            </div>
        </div>
    </div>
</template>

<script setup lang="ts">
import { ref } from "vue"


// 切换主题
const theme = ref('light')
// 切换主题触发器
function switchTheme() {
    console.log(theme.value);
    theme.value = theme.value === 'light' ? 'dark' : 'light'
}

const home = ref("home")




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

<style scoped lang="sass">
// 背景图片自适应，深浅背景已完成

.light
    padding: 20px
    // 图片路径随机预设？
    background-image: url("@/bgimage/light/lightimg4.jpg")
    background-position: center center
    background-size: cover
    background-attachment: fixed
    position: absolute
    width: 100%
    height: 100%
    color: black // 亮色主题下的文字颜色
    transition: all 0.5s
    a
        text-decoration: none
        color: rgba(30, 30, 30, 1) // 亮色主题下的文字颜色
    

.dark
    padding: 20px
    // 图片路径随机预设？
    background-image: url("@/bgimage/dark/darkimg.jpg")
    background-position: center center
    background-size: cover
    background-attachment: fixed
    position: absolute
    width: 100%
    height: 100%
    color: rgba(255, 255, 255, 1) // 暗色主题下的文字颜色
    transition: all 0.5s
    a
        text-decoration: none
        color: rgba(255, 255, 255, 1) // 暗色主题下的文字颜色

// 毛玻璃效果
.home
    padding: 20px
    backdrop-filter: blur(10px) brightness(125%)
    background-color: rgba(0, 0, 0, 0.5)
    border-radius: 10px
    margin: 20px
    .header
        display: flex
        justify-content: space-between
        align-items: center
    h1
        text-align: center
        font-size: 40px
    h2
        font-size: 30px
    p
        font-size: 20px
    button
        padding: 10px 20px
        font-size: 16px
        cursor: pointer
        border: none
        border-radius: 5px
        background-color: #007bff
        color: #fff
        &:hover
            background-color: #0056b3
    .content
        margin-top: 20px
    a
        text-decoration: none

// 对于按钮的响应式设计，true就是暗色按钮向右移动，false就是亮色按钮往左移动
@media screen and (max-width: 768px)
    .home
        padding: 10px
        margin: 10px
    h1
        font-size: 30px
    h2
        font-size: 24px
    p
        font-size: 16px
    button
        padding: 8px 16px
        font-size: 14px

@media screen and (max-width: 480px)
    .home
        padding: 5px
        margin: 5px
    h1
        font-size: 24px
    h2
        font-size: 20px
    p
        font-size: 14px
    button
        padding: 6px 12px
        font-size: 12px


</style>