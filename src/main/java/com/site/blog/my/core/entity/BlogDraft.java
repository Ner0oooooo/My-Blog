package com.site.blog.my.core.entity;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.util.Date;

public class BlogDraft {
    private Long draftId;
    private Long blogId;
    private String draftTitle;
    private String draftSubUrl;
    private String draftCoverImage;
    private Integer draftCategoryId;
    private String draftCategoryName;
    private String draftTags;
    private String draftContent;
    private Byte isDeleted;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    // Getters and Setters
    public Long getDraftId() {
        return draftId;
    }

    public void setDraftId(Long draftId) {
        this.draftId = draftId;
    }

    public Long getBlogId() {
        return blogId;
    }

    public void setBlogId(Long blogId) {
        this.blogId = blogId;
    }

    public String getDraftTitle() {
        return draftTitle;
    }

    public void setDraftTitle(String draftTitle) {
        this.draftTitle = draftTitle == null ? null : draftTitle.trim();
    }

    public String getDraftSubUrl() {
        return draftSubUrl;
    }

    public void setDraftSubUrl(String draftSubUrl) {
        this.draftSubUrl = draftSubUrl == null ? null : draftSubUrl.trim();
    }

    public String getDraftCoverImage() {
        return draftCoverImage;
    }

    public void setDraftCoverImage(String draftCoverImage) {
        this.draftCoverImage = draftCoverImage == null ? null : draftCoverImage.trim();
    }

    public Integer getDraftCategoryId() {
        return draftCategoryId;
    }

    public void setDraftCategoryId(Integer draftCategoryId) {
        this.draftCategoryId = draftCategoryId;
    }

    public String getDraftCategoryName() {
        return draftCategoryName;
    }

    public void setDraftCategoryName(String draftCategoryName) {
        this.draftCategoryName = draftCategoryName == null ? null : draftCategoryName.trim();
    }

    public String getDraftTags() {
        return draftTags;
    }

    public void setDraftTags(String draftTags) {
        this.draftTags = draftTags == null ? null : draftTags.trim();
    }

    public String getDraftContent() {
        return draftContent;
    }

    public void setDraftContent(String draftContent) {
        this.draftContent = draftContent == null ? null : draftContent.trim();
    }

    public Byte getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Byte isDeleted) {
        this.isDeleted = isDeleted;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", draftId=").append(draftId);
        sb.append(", blogId=").append(blogId);
        sb.append(", draftTitle=").append(draftTitle);
        sb.append(", draftSubUrl=").append(draftSubUrl);
        sb.append(", draftCoverImage=").append(draftCoverImage);
        sb.append(", draftCategoryId=").append(draftCategoryId);
        sb.append(", draftCategoryName=").append(draftCategoryName);
        sb.append(", draftTags=").append(draftTags);
        sb.append(", draftContent=").append(draftContent);
        sb.append(", isDeleted=").append(isDeleted);
        sb.append(", createTime=").append(createTime);
        sb.append(", updateTime=").append(updateTime);
        sb.append("]");
        return sb.toString();
    }
}