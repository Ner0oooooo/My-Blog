package com.site.blog.my.core.controller.admin;

import com.site.blog.my.core.entity.BlogDraft;
import com.site.blog.my.core.entity.BlogVersion;
import com.site.blog.my.core.service.DraftService;
import com.site.blog.my.core.service.VersionService;
import com.site.blog.my.core.util.PageQueryUtil;
import com.site.blog.my.core.util.Result;
import com.site.blog.my.core.util.ResultGenerator;
import org.springframework.stereotype.Controller;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 草稿与版本管理控制器
 * @author 13
 * @qq交流群 796794009
 * @email 2449207463@qq.com
 * @link http://13blog.site
 */
@Controller
@RequestMapping("/admin")
public class DraftVersionController {

    @Resource
    private DraftService draftService;
    @Resource
    private VersionService versionService;

    // 草稿管理

    @GetMapping("/drafts/list")
    @ResponseBody
    public Result draftList(@RequestParam Map<String, Object> params) {
        if (ObjectUtils.isEmpty(params.get("page")) || ObjectUtils.isEmpty(params.get("limit"))) {
            return ResultGenerator.genFailResult("参数异常！");
        }
        PageQueryUtil pageUtil = new PageQueryUtil(params);
        return ResultGenerator.genSuccessResult(draftService.getDraftList(pageUtil));
    }

    @GetMapping("/drafts")
    public String drafts(HttpServletRequest request) {
        request.setAttribute("path", "drafts");
        return "admin/draft_list";
    }

    @GetMapping("/drafts/edit/{draftId}")
    public String editDraft(HttpServletRequest request, @PathVariable("draftId") Long draftId) {
        request.setAttribute("path", "draft_edit");
        Result result = draftService.getDraftById(draftId);
        if (result.getResultCode() != 200) {
            return "error/error_400";
        }
        request.setAttribute("draft", result.getData());
        return "admin/draft_edit";
    }

    @PostMapping("/drafts/save")
    @ResponseBody
    public Result saveDraft(@RequestParam("draftTitle") String draftTitle,
                           @RequestParam(name = "draftSubUrl", required = false) String draftSubUrl,
                           @RequestParam("draftCategoryId") Integer draftCategoryId,
                           @RequestParam("draftTags") String draftTags,
                           @RequestParam("draftContent") String draftContent,
                           @RequestParam("draftCoverImage") String draftCoverImage,
                           @RequestParam(name = "draftId", required = false) Long draftId,
                           @RequestParam(name = "blogId", required = false) Long blogId) {
        if (!StringUtils.hasText(draftTitle)) {
            return ResultGenerator.genFailResult("请输入草稿标题");
        }
        if (draftTitle.trim().length() > 150) {
            return ResultGenerator.genFailResult("标题过长");
        }
        if (!StringUtils.hasText(draftTags)) {
            return ResultGenerator.genFailResult("请输入草稿标签");
        }
        if (draftTags.trim().length() > 150) {
            return ResultGenerator.genFailResult("标签过长");
        }
        if (!StringUtils.hasText(draftContent)) {
            return ResultGenerator.genFailResult("请输入草稿内容");
        }
        if (!StringUtils.hasText(draftCoverImage)) {
            return ResultGenerator.genFailResult("请输入封面图");
        }

        BlogDraft blogDraft = new BlogDraft();
        blogDraft.setDraftId(draftId);
        blogDraft.setBlogId(blogId);
        blogDraft.setDraftTitle(draftTitle);
        blogDraft.setDraftSubUrl(draftSubUrl);
        blogDraft.setDraftCoverImage(draftCoverImage);
        blogDraft.setDraftCategoryId(draftCategoryId);
        blogDraft.setDraftTags(draftTags);
        blogDraft.setDraftContent(draftContent);

        return draftService.saveDraft(blogDraft);
    }

    @PostMapping("/drafts/delete")
    @ResponseBody
    public Result deleteDraft(@RequestBody Integer[] ids) {
        if (ids.length < 1) {
            return ResultGenerator.genFailResult("参数异常！");
        }
        return draftService.deleteBatch(ids);
    }

    @PostMapping("/drafts/clean")
    @ResponseBody
    public Result cleanExpiredDrafts(@RequestParam(name = "days", defaultValue = "30") int days) {
        return draftService.cleanExpiredDrafts(days);
    }

    @PostMapping("/drafts/publish")
    @ResponseBody
    public Result publishDraft(@RequestParam("draftId") Long draftId) {
        if (draftId == null) {
            return ResultGenerator.genFailResult("参数异常！");
        }
        return draftService.publishDraft(draftId);
    }

    @PostMapping("/drafts/convert")
    @ResponseBody
    public Result convertToDraft(@RequestParam("blogId") Long blogId) {
        if (blogId == null) {
            return ResultGenerator.genFailResult("参数异常！");
        }
        return draftService.convertToDraft(blogId);
    }

    // 版本管理

    @GetMapping("/versions/list/{blogId}")
    @ResponseBody
    public Result versionList(@PathVariable("blogId") Long blogId,
                             @RequestParam Map<String, Object> params) {
        if (blogId == null || ObjectUtils.isEmpty(params.get("page")) || ObjectUtils.isEmpty(params.get("limit"))) {
            return ResultGenerator.genFailResult("参数异常！");
        }
        PageQueryUtil pageUtil = new PageQueryUtil(params);
        return ResultGenerator.genSuccessResult(versionService.getVersionList(blogId, pageUtil));
    }

    @GetMapping("/versions/{blogId}")
    public String versions(HttpServletRequest request, @PathVariable("blogId") Long blogId) {
        request.setAttribute("path", "versions");
        request.setAttribute("blogId", blogId);
        return "admin/version_list";
    }

    @GetMapping("/versions/view/{versionId}")
    @ResponseBody
    public Result viewVersion(@PathVariable("versionId") Long versionId) {
        if (versionId == null) {
            return ResultGenerator.genFailResult("参数异常！");
        }
        return versionService.getVersionById(versionId);
    }

    @PostMapping("/versions/delete")
    @ResponseBody
    public Result deleteVersion(@RequestBody Integer[] ids) {
        if (ids.length < 1) {
            return ResultGenerator.genFailResult("参数异常！");
        }
        return versionService.deleteBatch(ids);
    }

    @PostMapping("/versions/publish")
    @ResponseBody
    public Result publishVersion(@RequestParam("versionId") Long versionId) {
        if (versionId == null) {
            return ResultGenerator.genFailResult("参数异常！");
        }
        return versionService.publishVersion(versionId);
    }

    @PostMapping("/versions/rollback")
    @ResponseBody
    public Result rollbackToVersion(@RequestParam("versionId") Long versionId) {
        if (versionId == null) {
            return ResultGenerator.genFailResult("参数异常！");
        }
        return versionService.rollbackToVersion(versionId);
    }

    @PostMapping("/versions/diff")
    @ResponseBody
    public Result getVersionDiff(@RequestParam("versionId1") Long versionId1,
                                @RequestParam("versionId2") Long versionId2) {
        if (versionId1 == null || versionId2 == null) {
            return ResultGenerator.genFailResult("参数异常！");
        }
        return versionService.getVersionDiff(versionId1, versionId2);
    }
}