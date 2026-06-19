package org.lj.tails.controller;

import org.lj.tails.pojo.ForumBlockedKeyword;
import org.lj.tails.pojo.ForumModerationSettings;
import org.lj.tails.pojo.Result;
import org.lj.tails.service.ForumContentModerationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端论坛关键词拦截控制器，负责拦截设置和关键词名单的查询、创建、修改、删除。
 */
@RestController
@RequestMapping("/admin/forum/moderation")
public class AdminForumModerationController {

    @Autowired
    private ForumContentModerationService forumContentModerationService;

    // 管理端进入“关键词拦截”tab 时加载当前自动封禁配置。
    @GetMapping("/settings")
    public Result getSettings() {
        return Result.success(forumContentModerationService.getSettings());
    }

    // 保存自动封禁开关和违规次数阈值，参数校验放在 service 层统一处理。
    @PutMapping("/settings")
    public Result updateSettings(@RequestBody ForumModerationSettings settings) {
        try {
            return Result.success(forumContentModerationService.updateSettings(settings));
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    // 关键词列表供后台分页管理，keyword 参数用于模糊搜索。
    @GetMapping("/keywords")
    public Result listKeywords(@RequestParam(defaultValue = "1") Integer page,
                               @RequestParam(defaultValue = "10") Integer pageSize,
                               @RequestParam(required = false) String keyword) {
        return Result.success(forumContentModerationService.listKeywords(keyword, page, pageSize));
    }

    // 新增拦截关键词，重复、空值等业务规则由 service 层返回明确提示。
    @PostMapping("/keywords")
    public Result createKeyword(@RequestBody ForumBlockedKeyword blockedKeyword) {
        try {
            return Result.success(forumContentModerationService.createKeyword(blockedKeyword));
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    // 编辑拦截关键词及启用状态。
    @PutMapping("/keywords/{id}")
    public Result updateKeyword(@PathVariable Integer id, @RequestBody ForumBlockedKeyword blockedKeyword) {
        try {
            return Result.success(forumContentModerationService.updateKeyword(id, blockedKeyword));
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    // 删除后不再参与后续发帖、评论内容审核。
    @DeleteMapping("/keywords/{id}")
    public Result deleteKeyword(@PathVariable Integer id) {
        forumContentModerationService.deleteKeyword(id);
        return Result.success("删除成功");
    }
}
