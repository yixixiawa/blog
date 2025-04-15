import apiClient from './axios';
import { processContent } from './markdown';

interface ContentItem {
    id: number;
    title: string;
    content: string;
    createTime: string;
    updateTime?: string;
    briefIntroduction?: string;
    viewCount?: number;
    code : string;
    tags: string;
    message : string;
}

// 文章API接口
const ContentItem = {
    // 获取文章列表
    getArticles() {
        return apiClient.get('/backside/data');
    },

    // 新增文章
    addArticle(data: ContentItem) {
        return apiClient.post('/backside/insert', data);
    },

    // 更新文章
    updateArticle(id: number, data: ContentItem) {
        return apiClient.put(`/backside/update/${id}`, data);
    },

    // 删除文章
    deleteArticle(id: number) {
        return apiClient.delete(`/backside/delete/${id}`);
    },

    // 获取前端文章列表
    getContentItem() {
        return apiClient.post('/getdata').then(response => {
            console.log("Raw API response:", response);

            // Process content if available
            if (response.data) {
                let items = [];

                // Handle different response structures
                if (Array.isArray(response.data)) {
                    items = response.data;
                } else if (response.data.data && Array.isArray(response.data.data)) {
                    items = response.data.data;
                } else if (typeof response.data === 'object') {
                    items = [response.data];
                }

                // Process each item
                items.forEach(item => {
                    if (item.content) {
                        // Process markdown content to HTML
                        item.content = processContent(item.content);
                    }
                    if (item.briefIntroduction) {
                        // Also process brief introductions
                        item.briefIntroduction = processContent(item.briefIntroduction);
                    }
                });

                // If we modified a nested data structure, make sure to update it back
                if (response.data.data && Array.isArray(response.data.data)) {
                    response.data.data = items;
                } else if (Array.isArray(response.data)) {
                    response.data = items;
                }
            }

            return response;
        });
    },
};

export default ContentItem;