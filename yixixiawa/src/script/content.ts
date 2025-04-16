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
    tags: string;
}

// 接口定义
interface ContentItemResponse {
    code: number;
    msg: string;
    data: ContentItem[];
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
            // 处理文章内容（将Markdown转换为HTML）
            if (Array.isArray(response.data)) {
                // 处理文章数组
                response.data = response.data.map(item => ({
                    ...item,
                    content: item.content ? processContent(item.content) : '',
                    briefIntroduction: item.briefIntroduction ? processContent(item.briefIntroduction) : ''
                }));
            }
            return response;
        });
    },
};

export default ContentItem;