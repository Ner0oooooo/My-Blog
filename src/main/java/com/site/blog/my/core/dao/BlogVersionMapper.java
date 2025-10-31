package com.site.blog.my.core.dao;

import com.site.blog.my.core.entity.BlogVersion;
import com.site.blog.my.core.util.PageQueryUtil;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface BlogVersionMapper {
    int deleteByPrimaryKey(Long versionId);

    int insert(BlogVersion record);

    int insertSelective(BlogVersion record);

    BlogVersion selectByPrimaryKey(Long versionId);

    List<BlogVersion> selectByBlogId(Long blogId);

    int updateByPrimaryKeySelective(BlogVersion record);

    int updateByPrimaryKeyWithBLOBs(BlogVersion record);

    int updateByPrimaryKey(BlogVersion record);

    List<BlogVersion> findVersionList(PageQueryUtil pageUtil);

    int getTotalVersions(PageQueryUtil pageUtil);

    int deleteBatch(Long[] ids);

    int deleteByBlogId(Long blogId);

    BlogVersion selectLatestVersion(Long blogId);
}