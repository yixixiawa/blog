<template>
    <el-header class="blog-header">
        <h1>{{ title }}</h1>
        <div class="actions-container">
            <!-- 移动端菜单触发器 -->
            <div class="mobile-menu-trigger" v-if="isMobile && showMobileMenu" @click="handleToggleMenu">
                <el-icon class="menu-icon">
                    <Menu />
                </el-icon>
                <span class="trigger-text">菜单</span>
            </div>

            <div class="back-button-container" v-if="showBackButton">
                <el-button @click="handleGoBack" type="primary" size="small" icon="ArrowLeft">
                    {{ backButtonText }}
                </el-button>
            </div>
            <div class="theme-switch-container">
                <el-switch v-model="localTheme" :active-value="'dark'" :inactive-value="'light'"
                    class="simple-switch" />
            </div>
        </div>
    </el-header>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { Menu } from '@element-plus/icons-vue'

interface Props {
    title?: string
    theme?: string
    showBackButton?: boolean
    backButtonText?: string
    isMobile?: boolean
    showMobileMenu?: boolean
}

interface Emits {
    (e: 'update:theme', value: string): void
    (e: 'back'): void
    (e: 'toggle-menu'): void
}

const props = withDefaults(defineProps<Props>(), {
    title: "yixixiawa's blog",
    theme: 'light',
    showBackButton: false,
    backButtonText: '返回',
    isMobile: false,
    showMobileMenu: false
})

const emit = defineEmits<Emits>()
const router = useRouter()

const localTheme = computed({
    get: () => props.theme,
    set: (value: string) => emit('update:theme', value)
})

const handleGoBack = () => {
    emit('back')
    router.back()
}

const handleToggleMenu = () => {
    emit('toggle-menu')
}
</script>

<style lang="sass">
@use "@/sass/BlogHeader.sass"
</style>
