import apiClient from "./axios";

interface TagName {
  tagId: number;
  tagName: string;
  tagAlias?: string;
  description?: string;
  createTime?: string;
  updateTime?: string;
  isActive?: boolean;
  icon?: string;
  color?: string;
  displayOrder?: number;
}

interface ArticleTagRequest {
  tagIds: number[];
}

const TagService = {
  // 获取所有标签
  getAllTags() {
    return apiClient.get('/api/tag').then(response => {
      console.log("Raw tag response:", response);
      if (response.data && response.data.code === 200) {
        return response.data.data || [];
      } else {
        throw new Error(response.data?.message || "获取标签失败");
      }
    });
  },
  
  // 获取指定ID的标签
  getTagById(id: number) {
    return apiClient.get(`/api/tag/${id}`).then(response => {
      console.log("Tag detail response:", response);
      if (response.data && response.data.code === 200) {
        return response.data.data;
      } else {
        throw new Error(response.data?.message || "获取标签详情失败");
      }
    });
  },
  
  // 创建新标签
  createTag(tag: Partial<TagName>) {
    return apiClient.post('/api/tag', tag).then(response => {
      if (response.data && response.data.code === 200) {
        return response.data.data;
      } else {
        throw new Error(response.data?.message || "创建标签失败");
      }
    });
  },
  
  // 更新标签
  updateTag(id: number, tag: Partial<TagName>) {
    return apiClient.put(`/api/tag/${id}`, tag).then(response => {
      if (response.data && response.data.code === 200) {
        return response.data.data;
      } else {
        throw new Error(response.data?.message || "更新标签失败");
      }
    });
  },
  
  // 删除标签
  deleteTag(id: number) {
    return apiClient.delete(`/api/tag/${id}`).then(response => {
      if (response.data && response.data.code === 200) {
        return true;
      } else {
        throw new Error(response.data?.message || "删除标签失败");
      }
    });
  },
  
  // 获取文章的标签
  getArticleTags(contentId: number) {
    return apiClient.get(`/api/tag/article/${contentId}`).then(response => {
      if (response.data && response.data.code === 200) {
        return response.data.data || [];
      } else {
        throw new Error(response.data?.message || "获取文章标签失败");
      }
    });
  },
  
  // 更新文章的标签
  updateArticleTags(contentId: number, tagIds: number[]) {
    const request: ArticleTagRequest = { tagIds };
    return apiClient.post(`/api/tag/article/${contentId}`, request).then(response => {
      if (response.data && response.data.code === 200) {
        return true;
      } else {
        throw new Error(response.data?.message || "更新文章标签失败");
      }
    });
  }
};

export default TagService;