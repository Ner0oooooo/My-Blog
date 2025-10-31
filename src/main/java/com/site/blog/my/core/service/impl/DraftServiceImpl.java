package com.site.blog.my.core.service.impl;

import com.site.blog.my.core.dao.BlogDraftMapper;
import com.site.blog.my.core.dao.BlogMapper;
import com.site.blog.my.core.entity.Blog;
import com.site.blog.my.core.entity.BlogDraft;
import com.site.blog.my.core.service.DraftService;
import com.site.blog.my.core.util.PageQueryUtil;
import com.site.blog.my.core.util.PageResult;
import com.site.blog.my.core.util.ResultGenerator;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
public class DraftServiceImpl implements DraftService {

    @Autowired
    private BlogDraftMapper blogDraftMapper;
    @Autowired
    private BlogMapper blogMapper;

    @Override
    @Transactional
    public Result saveDraft(BlogDraft blogDraft) {
        if (blogDraft == null) {
            return ResultGenerator.genFailResult("参数不能为空");
        }
        if (!StringUtils.hasText(blogDraft.getDraftTitle())) {
            return ResultGenerator.genFailResult("草稿标题不能为空");
        }
        if (!StringUtils.hasText(blogDraft.getDraftContent())) {
            return ResultGenerator.genFailResult("草稿内容不能为空");
        }

        if (blogDraft.getDraftId() == null) {
            // 新增草稿
            blogDraft.setIsDeleted((byte) 0);
            blogDraft.setCreateTime(new Date());
            blogDraft.setUpdateTime(new Date());
            if (blogDraftMapper.insertSelective(blogDraft) > 0) {
                return ResultGenerator.genSuccessResult("草稿保存成功");
            } else {
                return ResultGenerator.genFailResult("草稿保存失败");
            }
        } else {
            // 更新草稿
            blogDraft.setUpdateTime(new Date());
            if (blogDraftMapper.updateByPrimaryKeySelective(blogDraft) > 0) {
                return ResultGenerator.genSuccessResult("草稿更新成功");
            } else {
                return ResultGenerator.genFailResult("草稿更新失败");
            }
        }
    }

    @Override
    public Result getDraftById(Long draftId) {
        if (draftId == null) {
            return ResultGenerator.genFailResult("参数不能为空");
        }
        BlogDraft blogDraft = blogDraftMapper.selectByPrimaryKey(draftId);
        if (blogDraft == null || blogDraft.getIsDeleted() == 1) {
            return ResultGenerator.genFailResult("草稿不存在");
        }
        return ResultGenerator.genSuccessResult(blogDraft);
    }

    @Override
    public Result getDraftByBlogId(Long blogId) {
        if (blogId == null) {
            return ResultGenerator.genFailResult("参数不能为空");
        }
        BlogDraft blogDraft = blogDraftMapper.selectByBlogId(blogId);
        if (blogDraft == null || blogDraft.getIsDeleted() == 1) {
            return ResultGenerator.genFailResult("草稿不存在");
        }
        return ResultGenerator.genSuccessResult(blogDraft);
    }

    @Override
    @Transactional
    public Result updateDraft(BlogDraft blogDraft) {
        return saveDraft(blogDraft);
    }

    @Override
    @Transactional
    public Result deleteDraft(Long draftId) {
        if (draftId == null) {
            return ResultGenerator.genFailResult("参数不能为空");
        }
        BlogDraft blogDraft = blogDraftMapper.selectByPrimaryKey(draftId);
        if (blogDraft == null || blogDraft.getIsDeleted() == 1) {
            return ResultGenerator.genFailResult("草稿不存在");
        }
        blogDraft.setIsDeleted((byte) 1);
        if (blogDraftMapper.updateByPrimaryKeySelective(blogDraft) > 0) {
            return ResultGenerator.genSuccessResult("草稿删除成功");
        } else {
            return ResultGenerator.genFailResult("草稿删除失败");
        }
    }

    @Override
    @Transactional
    public Result deleteBatch(Long[] ids) {
        if (ids == null || ids.length == 0) {
            return ResultGenerator.genFailResult("参数不能为空");
        }
        if (blogDraftMapper.deleteBatch(ids) > 0) {
            return ResultGenerator.genSuccessResult("草稿删除成功");
        } else {
            return ResultGenerator.genFailResult("草稿删除失败");
        }
    }

    @Override
    public Result getDraftList(PageQueryUtil pageUtil) {
        List<BlogDraft> draftList = blogDraftMapper.findDraftList(pageUtil);
        int total = blogDraftMapper.getTotalDrafts(pageUtil);
        PageResult pageResult = new PageResult(draftList, total, pageUtil.getLimit(), pageUtil.getPage());
        return ResultGenerator.genSuccessResult(pageResult);
    }

    @Override
    @Transactional
    public Result cleanExpiredDrafts(int days) {
        if (days <= 0) {
            return ResultGenerator.genFailResult("参数不正确");
        }
        int count = blogDraftMapper.cleanExpiredDrafts(days);
        return ResultGenerator.genSuccessResult("成功清理" + count + "篇过期草稿");
    }

    @Override
    @Transactional
    public Result publishDraft(Long draftId) {
        if (draftId == null) {
            return ResultGenerator.genFailResult("参数不能为空");
        }
        BlogDraft blogDraft = blogDraftMapper.selectByPrimaryKey(draftId);
        if (blogDraft == null || blogDraft.getIsDeleted() == 1) {
            return ResultGenerator.genFailResult("草稿不存在");
        }

        Blog blog;
        if (blogDraft.getBlogId() == null) {
            // 从草稿创建新文章
            blog = new Blog();
            BeanUtils.copyProperties(blogDraft, blog);
            blog.setBlogId(null);
            blog.setBlogStatus((byte) 1); // 发布状态
            blog.setBlogViews(0L);
            blog.setEnableComment((byte) 1);
            blog.setIsDeleted((byte) 0);
            blog.setCreateTime(new Date());
            blog.setUpdateTime(new Date());

            if (blogMapper.insertSelective(blog) > 0) {
                // 更新草稿的blogId
                blogDraft.setBlogId(blog.getBlogId());
                blogDraftMapper.updateByPrimaryKeySelective(blogDraft);
                return ResultGenerator.genSuccessResult("文章发布成功");
            } else {
                return ResultGenerator.genFailResult("文章发布失败");
            }
        } else {
            // 更新已有文章
            blog = blogMapper.selectByPrimaryKey(blogDraft.getBlogId());
            if (blog == null) {
                return ResultGenerator.genFailResult("文章不存在");
            }
            BeanUtils.copyProperties(blogDraft, blog);
            blog.setUpdateTime(new Date());

            if (blogMapper.updateByPrimaryKeySelective(blog) > 0) {
                return ResultGenerator.genSuccessResult("文章更新成功");
            } else {
                return ResultGenerator.genFailResult("文章更新失败");
            }
        }
    }

    @Override
    @Transactional
    public Result convertToDraft(Long blogId) {
        if (blogId == null) {
            return ResultGenerator.genFailResult("参数不能为空");
        }
        Blog blog = blogMapper.selectByPrimaryKey(blogId);
        if (blog == null) {
            return ResultGenerator.genFailResult("文章不存在");
        }

        // 检查是否已有对应的草稿
        BlogDraft existingDraft = blogDraftMapper.selectByBlogId(blogId);
        if (existingDraft != null && existingDraft.getIsDeleted() == 0) {
            return ResultGenerator.genFailResult("该文章已有对应的草稿");
        }

        BlogDraft blogDraft = new BlogDraft();
        BeanUtils.copyProperties(blog, blogDraft);
        blogDraft.setDraftId(null);
        blogDraft.setBlogId(blog.getBlogId());
        blogDraft.setIsDeleted((byte) 0);
        blogDraft.setCreateTime(new Date());
        blogDraft.setUpdateTime(new Date());

        if (blogDraftMapper.insertSelective(blogDraft) > 0) {
            return ResultGenerator.genSuccessResult("文章转换为草稿成功");
        } else {
            return ResultGenerator.genFailResult("文章转换为草稿失败");
        }
    }
}