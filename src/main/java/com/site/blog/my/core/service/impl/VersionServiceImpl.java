package com.site.blog.my.core.service.impl;

import com.site.blog.my.core.dao.BlogMapper;
import com.site.blog.my.core.dao.BlogVersionMapper;
import com.site.blog.my.core.entity.Blog;
import com.site.blog.my.core.entity.BlogVersion;
import com.site.blog.my.core.service.VersionService;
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
public class VersionServiceImpl implements VersionService {

    @Autowired
    private BlogVersionMapper blogVersionMapper;
    @Autowired
    private BlogMapper blogMapper;

    @Override
    @Transactional
    public Result saveVersion(Long blogId, String versionNote) {
        if (blogId == null) {
            return ResultGenerator.genFailResult("参数不能为空");
        }
        Blog blog = blogMapper.selectByPrimaryKey(blogId);
        if (blog == null) {
            return ResultGenerator.genFailResult("文章不存在");
        }

        // 获取最新版本号
        BlogVersion latestVersion = blogVersionMapper.selectLatestVersion(blogId);
        int newVersionNumber = latestVersion != null ? latestVersion.getVersionNumber() + 1 : 1;

        // 创建新版本
        BlogVersion blogVersion = new BlogVersion();
        blogVersion.setBlogId(blogId);
        blogVersion.setVersionNumber(newVersionNumber);
        blogVersion.setVersionTitle(blog.getBlogTitle());
        blogVersion.setVersionContent(blog.getBlogContent());
        blogVersion.setVersionSummary(getSummary(blog.getBlogContent()));
        blogVersion.setCreatedBy("system"); // 可以根据实际情况修改为当前登录用户
        blogVersion.setCreateTime(new Date());
        blogVersion.setVersionNote(StringUtils.hasText(versionNote) ? versionNote : "自动保存版本");

        if (blogVersionMapper.insertSelective(blogVersion) > 0) {
            return ResultGenerator.genSuccessResult("版本保存成功");
        } else {
            return ResultGenerator.genFailResult("版本保存失败");
        }
    }

    @Override
    public Result getVersionList(Long blogId, PageQueryUtil pageUtil) {
        if (blogId == null) {
            return ResultGenerator.genFailResult("参数不能为空");
        }
        pageUtil.put("blogId", blogId);
        List<BlogVersion> versionList = blogVersionMapper.findVersionList(pageUtil);
        int total = blogVersionMapper.getTotalVersions(pageUtil);
        PageResult pageResult = new PageResult(versionList, total, pageUtil.getLimit(), pageUtil.getPage());
        return ResultGenerator.genSuccessResult(pageResult);
    }

    @Override
    public Result getVersionById(Long versionId) {
        if (versionId == null) {
            return ResultGenerator.genFailResult("参数不能为空");
        }
        BlogVersion blogVersion = blogVersionMapper.selectByPrimaryKey(versionId);
        if (blogVersion == null) {
            return ResultGenerator.genFailResult("版本不存在");
        }
        return ResultGenerator.genSuccessResult(blogVersion);
    }

    @Override
    @Transactional
    public Result deleteVersion(Long versionId) {
        if (versionId == null) {
            return ResultGenerator.genFailResult("参数不能为空");
        }
        if (blogVersionMapper.deleteByPrimaryKey(versionId) > 0) {
            return ResultGenerator.genSuccessResult("版本删除成功");
        } else {
            return ResultGenerator.genFailResult("版本删除失败");
        }
    }

    @Override
    @Transactional
    public Result deleteBatch(Long[] ids) {
        if (ids == null || ids.length == 0) {
            return ResultGenerator.genFailResult("参数不能为空");
        }
        if (blogVersionMapper.deleteBatch(ids) > 0) {
            return ResultGenerator.genSuccessResult("版本删除成功");
        } else {
            return ResultGenerator.genFailResult("版本删除失败");
        }
    }

    @Override
    @Transactional
    public Result publishVersion(Long versionId) {
        if (versionId == null) {
            return ResultGenerator.genFailResult("参数不能为空");
        }
        BlogVersion blogVersion = blogVersionMapper.selectByPrimaryKey(versionId);
        if (blogVersion == null) {
            return ResultGenerator.genFailResult("版本不存在");
        }
        Blog blog = blogMapper.selectByPrimaryKey(blogVersion.getBlogId());
        if (blog == null) {
            return ResultGenerator.genFailResult("文章不存在");
        }

        // 保存当前版本作为历史版本
        saveVersion(blog.getBlogId(), "发布新版本前的备份");

        // 更新文章内容为选中的版本
        blog.setBlogTitle(blogVersion.getVersionTitle());
        blog.setBlogContent(blogVersion.getVersionContent());
        blog.setUpdateTime(new Date());

        if (blogMapper.updateByPrimaryKeySelective(blog) > 0) {
            return ResultGenerator.genSuccessResult("版本发布成功");
        } else {
            return ResultGenerator.genFailResult("版本发布失败");
        }
    }

    @Override
    @Transactional
    public Result rollbackToVersion(Long versionId) {
        if (versionId == null) {
            return ResultGenerator.genFailResult("参数不能为空");
        }
        BlogVersion blogVersion = blogVersionMapper.selectByPrimaryKey(versionId);
        if (blogVersion == null) {
            return ResultGenerator.genFailResult("版本不存在");
        }
        Blog blog = blogMapper.selectByPrimaryKey(blogVersion.getBlogId());
        if (blog == null) {
            return ResultGenerator.genFailResult("文章不存在");
        }

        // 保存当前版本作为历史版本
        saveVersion(blog.getBlogId(), "回滚到版本" + blogVersion.getVersionNumber() + "前的备份");

        // 回滚文章内容到选中的版本
        blog.setBlogTitle(blogVersion.getVersionTitle());
        blog.setBlogContent(blogVersion.getVersionContent());
        blog.setUpdateTime(new Date());

        if (blogMapper.updateByPrimaryKeySelective(blog) > 0) {
            return ResultGenerator.genSuccessResult("版本回滚成功");
        } else {
            return ResultGenerator.genFailResult("版本回滚失败");
        }
    }

    @Override
    public Result getVersionDiff(Long versionId1, Long versionId2) {
        if (versionId1 == null || versionId2 == null) {
            return ResultGenerator.genFailResult("参数不能为空");
        }
        BlogVersion version1 = blogVersionMapper.selectByPrimaryKey(versionId1);
        BlogVersion version2 = blogVersionMapper.selectByPrimaryKey(versionId2);
        if (version1 == null || version2 == null) {
            return ResultGenerator.genFailResult("版本不存在");
        }
        if (!version1.getBlogId().equals(version2.getBlogId())) {
            return ResultGenerator.genFailResult("两个版本不属于同一篇文章");
        }

        // 简单的文本差异对比
        String diff = compareText(version1.getVersionContent(), version2.getVersionContent());
        Map<String, Object> result = new HashMap<>();
        result.put("version1", version1);
        result.put("version2", version2);
        result.put("diff", diff);
        return ResultGenerator.genSuccessResult(result);
    }

    /**
     * 生成内容摘要
     * @param content 文章内容
     * @return 摘要
     */
    private String getSummary(String content) {
        if (!StringUtils.hasText(content)) {
            return "";
        }
        // 简单的摘要生成，取前200个字符
        return content.length() > 200 ? content.substring(0, 200) + "..." : content;
    }

    /**
     * 简单的文本差异对比
     * @param text1 文本1
     * @param text2 文本2
     * @return 差异结果
     */
    private String compareText(String text1, String text2) {
        if (text1 == null || text2 == null) {
            return "文本不能为空";
        }
        if (text1.equals(text2)) {
            return "两个版本内容相同";
        }

        // 简单的行对比
        String[] lines1 = text1.split("\n");
        String[] lines2 = text2.split("\n");
        StringBuilder diffBuilder = new StringBuilder();

        int maxLines = Math.max(lines1.length, lines2.length);
        for (int i = 0; i < maxLines; i++) {
            String line1 = i < lines1.length ? lines1[i] : "";
            String line2 = i < lines2.length ? lines2[i] : "";

            if (!line1.equals(line2)) {
                diffBuilder.append("第").append(i + 1).append("行不同：\n");
                diffBuilder.append("版本1：").append(line1).append("\n");
                diffBuilder.append("版本2：").append(line2).append("\n\n");
            }
        }

        return diffBuilder.toString();
    }
}