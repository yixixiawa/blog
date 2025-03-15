<template>
  <el-container class="backside-container">
    <el-header class="header">
      <div class="header-right">
        <button v-for="(_, tab) in tabs" :key="tab" :class="['tab-button', { active: currentTab === tab }]"
          @click="currentTab = tab">
          {{ tab }}
        </button>
      </div>
    </el-header>

    <el-main class="main-content">
      <component :is="tabs[currentTab]" class="tab"></component>
    </el-main>
  </el-container>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import article from './backside/article.vue'
import { removePrivateRoutes } from '@/script/router'

const router = useRouter()
const currentTab = ref('Article')

const tabs = {
  Article: article
}

const logout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  }).then(() => {
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    removePrivateRoutes()
    router.push('/login')
    ElMessage.success('退出登录成功')
  }).catch(() => {
    ElMessage.info('已取消退出登录')
  })
}
</script>

<style lang="sass">
@use '@/sass/backsidepage.sass'
</style>