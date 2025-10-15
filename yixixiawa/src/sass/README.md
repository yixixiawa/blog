# SASS 模块化系统使用指南

## 📁 文件结构

```
src/sass/
├── _config.sass          # 核心配置 - 所有变量和基础设置
├── _glass.sass          # 玻璃效果 Mixins
├── _theme.sass          # 主题管理 Mixins  
├── _components.sass     # 组件样式 Mixins
├── _responsive.sass     # 响应式工具 Mixins
├── _animations.sass     # 动画效果 Mixins
├── _index.sass          # 主入口文件
├── variables.sass       # 向后兼容接口
└── [组件样式文件]       # 如 Detail.sass, BlogAside.sass 等
```

## 🚀 使用方式

### 1. 在组件中使用完整模块系统

```sass
@use "config" as *
@use "glass" as glass
@use "theme" as theme  
@use "components" as comp
@use "responsive" as resp
@use "animations" as anim

.my-component
    @include glass.glass-card
    @include anim.fade-in-up
    @include resp.responsive-container
```

### 2. 只使用特定模块

```sass
@use "glass" as *
@use "animations" as anim

.my-glass-button
    @include glass-button
    @include anim.hover-lift
```

### 3. 使用主入口文件（推荐）

```sass
@use "index" as *

.my-component
    @include glass.glass-card
    @include comp.card-base
    @include resp.mobile-only
        padding: 1rem
```

## 🎨 可用的 Mixins

### 玻璃效果 (Glass)
- `@include glass.glass-effect($opacity, $blur, $border-opacity)`
- `@include glass.glass-card($opacity, $blur, $shadow)`
- `@include glass.glass-button($hover-opacity)`
- `@include glass.glass-sidebar($opacity, $blur)`

### 主题管理 (Theme)
- `@include theme.light-theme($bg-image)`
- `@include theme.dark-theme($bg-image)`
- `@include theme.theme-aware-glass`
- `@include theme.theme-text($light-color, $dark-color)`

### 组件样式 (Components)
- `@include comp.card-base($padding)`
- `@include comp.button-base($padding)`
- `@include comp.menu-item-base`
- `@include comp.tag-base($padding)`
- `@include comp.code-block`

### 响应式工具 (Responsive)
- `@include resp.mobile-only { }`
- `@include resp.tablet-up { }`
- `@include resp.desktop-up { }`
- `@include resp.responsive-container($mobile-padding, $desktop-padding, $max-width)`
- `@include resp.responsive-font($mobile-size, $desktop-size)`

### 动画效果 (Animations)
- `@include anim.animation-fade-in-up($duration, $delay)`
- `@include anim.hover-lift($translate, $shadow)`
- `@include anim.hover-scale($scale)`

## 🎯 核心变量

### 颜色系统
```sass
$linear-primary: #5e72e4      // 主色调
$linear-secondary: #8b5cf6    // 次要色
$linear-accent: #06d6a0       // 强调色
$linear-glass: rgba(255, 255, 255, 0.05)  // 玻璃效果
```

### 圆角系统
```sass
$border-radius-small: 2px
$border-radius-medium: 8px  
$border-radius-large: 12px
$border-radius-xl: 16px
$border-radius-xxl: 20px
```

### 阴影系统
```sass
$box-shadow-light: 0 2px 12px 0 rgba(0, 0, 0, 0.1)
$box-shadow-medium: 0 4px 16px rgba(0, 0, 0, 0.1)
$box-shadow-heavy: 0 8px 32px rgba(0, 0, 0, 0.1)
```

## ✨ 优势

1. **模块化** - 按功能分离，便于维护
2. **可复用** - Mixins 可在多个组件中重复使用
3. **一致性** - 统一的设计语言和变量
4. **响应式** - 内置响应式支持
5. **主题感知** - 自动适应浅色/深色主题
6. **性能** - 只导入需要的模块

## 🔄 迁移指南

### 从旧系统迁移

1. **保持兼容性** - `variables.sass` 仍然可用
2. **逐步迁移** - 可以逐个文件迁移到新系统
3. **混合使用** - 新旧系统可以并存

### 推荐的迁移步骤

1. 在新组件中使用新的模块系统
2. 重构现有组件时升级到新系统  
3. 逐步移除对旧 `variables.sass` 的依赖

## 📝 示例

查看 `Detail.sass` 和 `BlogAside.sass` 文件，了解如何在实际项目中使用新的模块化系统。