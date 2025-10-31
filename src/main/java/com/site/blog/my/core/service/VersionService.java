package com.site.blog.my.core.service;

import com.site.blog.my.core.entity.BlogVersion;
import com.site.blog.my.core.util.PageQueryUtil;
import com.site.blog.my.core.util.Result;

public interface VersionService {
    Result saveVersion(Long blogId, String versionNote);

    Result getVersionList(Long blogId, PageQueryUtil pageUtil);

    Result getVersionById(Long versionId);

    Result deleteVersion(Long versionId);

    Result deleteBatch(Long[] ids);

    Result publishVersion(Long versionId);

    Result rollbackToVersion(Long versionId);

    Result getVersionDiff(Long versionId1, Long versionId2);
}