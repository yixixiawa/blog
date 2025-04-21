package com.example.demo.Service;

import java.util.List;

public interface ContentTagService {

    /**
     * 添加文章标签关联
     * @param contentId 文章ID
     * @param tagIds 标签ID列表
     * @return 是否成功
     */
    boolean addContentTags(Long contentId, List<Integer> tagIds);
    
    /**
     * 获取文章的标签列表
     * @param contentId 文章ID
     * @return 标签ID列表
     */
    List<Integer> getTagIdsByContentId(Long contentId);
    
    /**
     * 获取标签下的文章ID列表
     * @param tagId 标签ID
     * @return 文章ID列表
     */
    List<Long> getContentIdsByTagId(Integer tagId);
    
    /**
     * 更新文章标签关联
     * @param contentId 文章ID
     * @param tagIds 标签ID列表
     * @return 是否成功
     */
    boolean updateContentTags(Long contentId, List<Integer> tagIds);
    
    /**
     * 删除文章标签关联
     * @param contentId 文章ID
     * @return 是否成功
     */
    boolean deleteContentTags(Long contentId);
}
