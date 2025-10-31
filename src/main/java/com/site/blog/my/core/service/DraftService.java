package com.site.blog.my.core.service;

import com.site.blog.my.core.entity.BlogDraft;
import com.site.blog.my.core.util.PageQueryUtil;
import com.site.blog.my.core.util.Result;

public interface DraftService {
    Result saveDraft(BlogDraft blogDraft);

    Result getDraftById(Long draftId);

    Result getDraftByBlogId(Long blogId);

    Result updateDraft(BlogDraft blogDraft);

    Result deleteDraft(Long draftId);

    Result deleteBatch(Long[] ids);

    Result getDraftList(PageQueryUtil pageUtil);

    Result cleanExpiredDrafts(int days);

    Result publishDraft(Long draftId);

    Result convertToDraft(Long blogId);
}