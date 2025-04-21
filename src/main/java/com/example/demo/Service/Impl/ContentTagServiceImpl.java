package com.example.demo.Service.Impl;

import com.example.demo.Service.ContentTagService;
import com.example.demo.Bean.ContentTag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ContentTagServiceImpl implements ContentTagService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    @Transactional
    public boolean addContentTags(Long contentId, List<Integer> tagIds) {
        if (contentId == null || tagIds == null || tagIds.isEmpty()) {
            return false;
        }
        
        String now = LocalDateTime.now().format(DATE_FORMATTER);
        
        try {
            for (Integer tagId : tagIds) {
                jdbcTemplate.update(
                    "INSERT INTO content_tag (content_id, tag_id, create_time) VALUES (?, ?, ?)",
                    contentId, tagId, now
                );
            }
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public List<Integer> getTagIdsByContentId(Long contentId) {
        String sql = "SELECT tag_id FROM content_tag WHERE content_id = ?";
        return jdbcTemplate.queryForList(sql, Integer.class, contentId);
    }

    @Override
    public List<Long> getContentIdsByTagId(Integer tagId) {
        String sql = "SELECT content_id FROM content_tag WHERE tag_id = ?";
        return jdbcTemplate.queryForList(sql, Long.class, tagId);
    }

    @Override
    @Transactional
    public boolean updateContentTags(Long contentId, List<Integer> tagIds) {
        // 先删除所有关联
        deleteContentTags(contentId);
        
        // 然后添加新的关联
        return addContentTags(contentId, tagIds);
    }

    @Override
    @Transactional
    public boolean deleteContentTags(Long contentId) {
        try {
            jdbcTemplate.update("DELETE FROM content_tag WHERE content_id = ?", contentId);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
