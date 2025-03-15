import apiClient from './axios';


interface ContentData {
    id?: number;
    title: string;
    content: string;
    createTime?: string;
    updateTime?: string;
    viewCount?: number;
    userId?: number;
}

// 文章API接口
const content = {
    // 获取文章列表
    getArticles() {
        return apiClient.get('/backside/data');
    },

    // 新增文章
    addArticle(data: ContentData) {
        return apiClient.post('/backside/insert', data);
    },

    // 更新文章
    updateArticle(id: number, data: ContentData) {
        return apiClient.put(`/backside/update/${id}`, data);
    },

    // 删除文章
    deleteArticle(id: number) {
        return apiClient.delete(`/backside/delete/${id}`);
    },

    // 获取前端文章列表
    getContentData() {
        return apiClient.get('/getdata');
    },
};

export default content;