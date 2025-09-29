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
  // 获取所有标签 - 统一使用TagController的接口
  getAllTags() {
    return apiClient.get('/tag').then(response => {
      console.log("Raw tag response:", response);

      // 检查是否返回了HTML而不是JSON
      if (typeof response.data === 'string' && response.data.includes('<!doctype html>')) {
        console.error("Received HTML response instead of JSON");
        throw new Error("服务器返回了HTML页面，可能是路由配置问题");
      }

      if (response.data && response.data.code === 200) {
        const tags = response.data.data || [];
        // 转换数据格式以匹配前端期望的格式
        const formattedTags = tags.map((tag: any) => ({
          tagId: tag.tagId || tag.id,
          tagName: tag.tagName || tag.name,
          tagAlias: tag.tagAlias || tag.alias,
          color: tag.color || '#409EFF', // 默认颜色
          description: tag.description,
          createTime: tag.createTime,
          updateTime: tag.updateTime,
          isActive: tag.isActive !== false, // 默认为 true
          icon: tag.icon,
          displayOrder: tag.displayOrder
        }));
        console.log("Formatted tags:", formattedTags);
        return formattedTags;
      } else {
        throw new Error(response.data?.message || "获取标签失败");
      }
    }).catch(error => {
      console.error("Get tags error:", error);
      // 如果是HTML响应错误，提供更明确的错误信息
      if (error.message.includes("HTML页面")) {
        throw new Error("API服务连接失败，请检查服务器状态");
      }
      throw error;
    });
  },

  // 获取指定ID的标签
  getTagById(id: number) {
    return apiClient.get(`/tag/${id}`).then(response => {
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
    return apiClient.post('/tag', tag).then(response => {
      console.log("Create tag response:", response);

      // 检查是否返回了HTML而不是JSON
      if (typeof response.data === 'string' && response.data.includes('<!doctype html>')) {
        console.error("Received HTML response instead of JSON for create tag");
        throw new Error("创建标签失败：服务器返回了HTML页面，可能是路由配置问题");
      }

      // 统一使用200作为成功状态码
      if (response.data && response.data.code === 200) {
        return response.data.data;
      } else {
        // 提取具体的错误信息
        const errorMessage = response.data?.message ||
          (response.data?.code === 207 ? "标签已存在" : "创建标签失败");
        throw new Error(errorMessage);
      }
    }).catch(error => {
      console.error("Create tag error:", error);

      // 特殊处理HTML响应错误
      if (error.message.includes("HTML页面")) {
        throw new Error("创建标签失败：API服务连接失败");
      }

      // 如果是axios错误，提取响应中的错误信息
      if (error.response && error.response.data) {
        const errorMessage = error.response.data.message ||
          (error.response.data.code === 207 ? "标签已存在" : "创建标签失败");
        throw new Error(errorMessage);
      }
      // 如果是其他类型的错误，直接抛出
      throw error;
    });
  },

  // 更新标签
  updateTag(id: number, tag: Partial<TagName>) {
    return apiClient.put(`/tag/${id}`, tag).then(response => {
      console.log("Update tag response:", response);
      // 统一使用200作为成功状态码
      if (response.data && response.data.code === 200) {
        return response.data.data;
      } else {
        // 提取具体的错误信息
        const errorMessage = response.data?.message ||
          (response.data?.code === 207 ? "标签已存在" : "更新标签失败");
        throw new Error(errorMessage);
      }
    }).catch(error => {
      console.error("Update tag error:", error);
      // 如果是axios错误，提取响应中的错误信息
      if (error.response && error.response.data) {
        const errorMessage = error.response.data.message ||
          (error.response.data.code === 207 ? "标签已存在" : "更新标签失败");
        throw new Error(errorMessage);
      }
      // 如果是其他类型的错误，直接抛出
      throw error;
    });
  },

  // 删除标签
  deleteTag(id: number) {
    return apiClient.delete(`/tag/${id}`).then(response => {
      // 统一使用200作为成功状态码
      if (response.data && response.data.code === 200) {
        return true;
      } else {
        const errorMessage = response.data?.message ||
          (response.data?.code === 208 ? "标签正在使用中，无法删除" : "删除标签失败");
        throw new Error(errorMessage);
      }
    });
  },

  // 获取标签下的所有内容
  getContentsByTagId(tagId: number) {
    return apiClient.get(`/tag/${tagId}/contents`).then(response => {
      console.log("Tag contents response:", response);
      if (response.data && response.data.code === 200) {
        return response.data.data || [];
      } else {
        throw new Error(response.data?.message || "获取标签内容失败");
      }
    });
  },

  // 获取文章的标签 - 保持原有接口
  getArticleTags(contentId: number) {
    return apiClient.get(`/tag/article/${contentId}`).then(response => {
      if (response.data && response.data.code === 200) {
        return response.data.data || [];
      } else {
        throw new Error(response.data?.message || "获取文章标签失败");
      }
    });
  },

  // 更新文章的标签 - 保持原有接口
  updateArticleTags(contentId: number, tagIds: number[]) {
    const request: ArticleTagRequest = { tagIds };
    return apiClient.post(`/tag/article/${contentId}`, request).then(response => {
      if (response.data && response.data.code === 200) {
        return true;
      } else {
        throw new Error(response.data?.message || "更新文章标签失败");
      }
    });
  }
};

export default TagService;