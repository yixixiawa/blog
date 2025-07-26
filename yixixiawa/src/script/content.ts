import apiClient from "./axios";

// 确保在每次请求前设置最新的token
const setupAuthHeader = () => {
  const token = localStorage.getItem('auth_token');
  if (token) {
    apiClient.defaults.headers.common['Authorization'] = `Bearer ${token}`;
    return true;
  }
  return false;
};

interface ContentItem {
  id?: number | null;
  title: string;
  content: string;
  briefIntroduction: string;
  createTime?: string;
  updateTime?: string;
  userId?: number;
  tags?: string;
}

interface ApiResponse {
  code: number;
  message: string;
  data: any;
}

// 标准化响应处理
const normalizeResponse = (response: any) => {
  // 如果响应中有data属性，使用其值
  if (response.data !== undefined) {
    // 检查data中是否有标准的API响应结构
    if (response.data.code !== undefined && response.data.message !== undefined) {
      return response.data;
    }
    // 否则包装为标准格式
    return {
      code: 200,
      message: '操作成功',
      data: response.data
    };
  }
  // 如果没有data属性，可能是直接返回了数据
  return {
    code: 200,
    message: '操作成功',
    data: response
  };
};

const ContentService = {
  // 获取所有文章 - 统一使用ContentController接口
  getArticlesWithoutToken() {
    return apiClient.get('/content')
      .then(res => {
        return normalizeResponse(res);
      })
      .catch(err => {
        console.error("获取文章列表错误:", err);
        throw err;
      });
  },

  // 根据ID获取文章 - 统一使用ContentController接口
  getArticleByIdWithoutToken(id: number) {
    return apiClient.get(`/content/${id}`)
      .then(res => {
        return normalizeResponse(res);
      })
      .catch(err => {
        console.error(`获取文章ID=${id}错误:`, err);
        throw err;
      });
  },

  // 根据标签获取文章 - 使用TagController接口
  getArticlesByTag(tagId: number) {
    return apiClient.get(`/tag/${tagId}/contents`)
      .then(res => {
        return normalizeResponse(res);
      })
      .catch(err => {
        console.error(`根据标签ID=${tagId}获取文章错误:`, err);
        throw err;
      });
  },

  // 获取所有标签 - 使用TagController接口
  getTagsWithoutToken() {
    return apiClient.get('/tag')
      .then(res => {
        return normalizeResponse(res);
      })
      .catch(err => {
        console.error("获取标签列表错误:", err);
        throw err;
      });
  },

  // 后台管理 - 获取文章列表
  getArticles() {
    setupAuthHeader();
    return apiClient.get('/content')
      .then(response => {
        console.log("Raw API response:", response);
        return normalizeResponse(response);
      })
      .catch(error => {
        console.error("获取文章列表错误:", error);
        throw error;
      });
  },

  // 后台管理 - 获取指定ID的文章
  getArticleById(id: number) {
    setupAuthHeader();
    return apiClient.get(`/content/${id}`)
      .then(response => normalizeResponse(response))
      .catch(error => {
        console.error(`获取文章ID=${id}错误:`, error);
        throw error;
      });
  },

  // 后台管理 - 新增文章
  addArticle(article: ContentItem) {
    setupAuthHeader();
    return apiClient.post('/content', article)
      .then(response => normalizeResponse(response))
      .catch(error => {
        console.error("新增文章错误:", error);
        throw error;
      });
  },

  // 后台管理 - 更新文章
  updateArticle(id: number, article: ContentItem) {
    setupAuthHeader();
    return apiClient.put(`/content/${id}`, article)
      .then(response => normalizeResponse(response))
      .catch(error => {
        console.error(`更新文章ID=${id}错误:`, error);
        throw error;
      });
  },

  // 后台管理 - 删除文章
  deleteArticle(id: number) {
    setupAuthHeader();
    return apiClient.delete(`/content/${id}`)
      .then(response => normalizeResponse(response))
      .catch(error => {
        console.error(`删除文章ID=${id}错误:`, error);
        throw error;
      });
  },

  // 后台管理 - 获取文章的标签
  getArticleTags(id: number) {
    setupAuthHeader();
    return apiClient.get(`/content/${id}/tags`)
      .then(response => normalizeResponse(response))
      .catch(error => {
        console.error(`获取文章ID=${id}标签错误:`, error);
        throw error;
      });
  },

  // 后台管理 - 更新文章的标签
  updateArticleTags(id: number, tagIds: number[]) {
    setupAuthHeader();
    return apiClient.post(`/content/${id}/tags`, { tagIds })
      .then(response => normalizeResponse(response))
      .catch(error => {
        console.error(`更新文章ID=${id}标签错误:`, error);
        throw error;
      });
  }
};

export default ContentService;