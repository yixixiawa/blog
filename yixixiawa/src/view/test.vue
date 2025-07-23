<div :class="theme">
        <el-container class="home-container">
            <!-- Header -->
            <BlogHeader v-model:theme="theme" :title="'yixixiawa\'s blog'" />
            <el-container>
                <!-- Sidebar with Tags -->
                <BlogAside :tags="tags" :selected-tag="selectedTag" :get-tag-article-count="getTagArticleCount"
                    @tag-select="handleTagSelect" />
                <!-- Main Content -->
                <el-main class="content-container">
                    <!-- Current Tag Info -->
                    <div v-if="selectedTag && selectedTag !== 'all'" class="current-tag-info">
                        <el-tag :color="currentTagInfo?.color" effect="dark" size="large">
                            {{ currentTagInfo?.tagName }}
                        </el-tag>
                        <span class="tag-description" v-if="currentTagInfo?.description">
                            {{ currentTagInfo.description }}
                        </span>
                        <span class="article-count">({{ filteredContent.length }} 篇文章)</span>
                    </div>
<!-- Articles Grid -->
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