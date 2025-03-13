<template>
  <div :class="theme">
    <div :class="tabbar">
      <h1 :class="title">后端管理页面</h1>
      <router-link>文章管理</router-link>
      <router-link>分类管理</router-link>
    </div>
    <div class="user">
      <div>当前用户名字：{{ username }}</div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'

const theme = ref('theme')
const tabbar = ref('tabbar')
const title = ref('title')

const username = ref('')
// 后台页面，对router-link进行跳转 ，相对应页面激活显示白色背景为active状态（建议使用component组件），其他默认为灰色背景

// 获取后端部分，待做 3/12

</script>

<style lang="sass">
// sass部分的想法，如果页面没能够及时渲染，则对页面进行一个过渡效果，如果页面渲染完成，则对页面进行一个过渡效果
.theme
  background-image: url(@/bgimage/light/lightimg.jpg)
  width: 100%
  height: 100%
  position: absolute
  display: flex
  background-size: cover
  background-position: center center
.tabbar
  display: flex
  align-items: center
  background: rgba(0, 0, 0, 0.5)
  color: white
  width: 100%
  height: 10%
  .title
    text-align: left
    margin-left: 20px
  a
    text-decoration: none
    color: white
    margin-left: 20px
    font-size: 20px
    padding: 10px
    border-radius: 5px
    transition: all 0.5s
    &:hover
      background: rgba(255, 255, 255, 0.5)
      color: black
      transition: all 0.5s
</style>