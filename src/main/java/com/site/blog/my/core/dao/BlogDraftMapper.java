package com.site.blog.my.core.dao;

import com.site.blog.my.core.entity.BlogDraft;
import com.site.blog.my.core.util.PageQueryUtil;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface BlogDraftMapper {
    int deleteByPrimaryKey(Long draftId);

    int insert(BlogDraft record);

    int insertSelective(BlogDraft record);

    BlogDraft selectByPrimaryKey(Long draftId);

    BlogDraft selectByBlogId(Long blogId);

    int updateByPrimaryKeySelective(BlogDraft record);

    int updateByPrimaryKeyWithBLOBs(BlogDraft record);

    int updateByPrimaryKey(BlogDraft record);

    List<BlogDraft> findDraftList(PageQueryUtil pageUtil);

    int getTotalDrafts(PageQueryUtil pageUtil);

    int deleteBatch(Long[] ids);

    int cleanExpiredDrafts(@Param("days") int days);
}