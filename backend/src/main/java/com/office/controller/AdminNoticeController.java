package com.office.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.office.common.Result;
import com.office.dto.CreateNoticeDTO;
import com.office.dto.DeleteNoticesDTO;
import com.office.dto.NoticeQueryDTO;
import com.office.dto.UpdateNoticeDTO;
import com.office.entity.Notice;
import com.office.entity.User;
import com.office.service.NoticeService;
import com.office.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@Tag(name = "公告管理", description = "公告管理相关接口")
@RestController
@RequestMapping("/api/admin/notices")
@RequiredArgsConstructor
public class AdminNoticeController {

    private final NoticeService noticeService;
    private final UserService userService;

    @Operation(summary = "分页查询公告列表")
    @GetMapping
    public Result<Page<Notice>> queryNotices(@Valid NoticeQueryDTO queryDTO) {
        Page<Notice> page = noticeService.queryNotices(queryDTO);
        return Result.success(page);
    }

    @Operation(summary = "根据ID获取公告详情")
    @GetMapping("/{id}")
    public Result<Notice> getNoticeById(@PathVariable Long id) {
        Notice notice = noticeService.getNoticeById(id);
        return Result.success(notice);
    }

    @Operation(summary = "创建公告")
    @PostMapping
    public Result<Void> createNotice(@Valid @RequestBody CreateNoticeDTO createNoticeDTO) {
        if (createNoticeDTO.getAuthor() == null || createNoticeDTO.getAuthor().isEmpty()) {
            String currentAuthor = getCurrentUserNickname();
            createNoticeDTO.setAuthor(currentAuthor);
        }
        
        if (createNoticeDTO.getExpireTime() == null) {
            createNoticeDTO.setExpireTime(LocalDateTime.now().plusDays(1));
        }
        
        noticeService.createNotice(createNoticeDTO);
        return Result.success();
    }

    @Operation(summary = "更新公告信息")
    @PutMapping("/{id}")
    public Result<Void> updateNotice(@PathVariable Long id, @Valid @RequestBody UpdateNoticeDTO updateNoticeDTO) {
        noticeService.updateNotice(id, updateNoticeDTO);
        return Result.success();
    }

    @Operation(summary = "删除公告")
    @DeleteMapping("/{id}")
    public Result<Void> deleteNotice(@PathVariable Long id) {
        noticeService.deleteNotice(id);
        return Result.success();
    }

    @Operation(summary = "批量删除公告")
    @PostMapping("/delete")
    public Result<Void> deleteNotices(@Valid @RequestBody DeleteNoticesDTO deleteNoticesDTO) {
        noticeService.deleteNotices(deleteNoticesDTO.getIds());
        return Result.success();
    }

    @Operation(summary = "发布公告")
    @PostMapping("/{id}/publish")
    public Result<Void> publishNotice(@PathVariable Long id) {
        noticeService.publishNotice(id);
        return Result.success();
    }

    @Operation(summary = "撤销公告")
    @PostMapping("/{id}/revoke")
    public Result<Void> revokeNotice(@PathVariable Long id) {
        noticeService.revokeNotice(id);
        return Result.success();
    }

    @Operation(summary = "分页查询回收站公告列表")
    @GetMapping("/recycle")
    public Result<Page<Notice>> queryDeletedNotices(@Valid NoticeQueryDTO queryDTO) {
        Page<Notice> page = noticeService.queryDeletedNotices(queryDTO);
        return Result.success(page);
    }

    @Operation(summary = "恢复单个公告")
    @PostMapping("/{id}/restore")
    public Result<Void> restoreNotice(@PathVariable Long id) {
        noticeService.restoreNotice(id);
        return Result.success();
    }

    @Operation(summary = "批量恢复公告")
    @PostMapping("/restore")
    public Result<Void> restoreNotices(@Valid @RequestBody DeleteNoticesDTO deleteNoticesDTO) {
        noticeService.restoreNotices(deleteNoticesDTO.getIds());
        return Result.success();
    }

    @Operation(summary = "永久删除单个公告")
    @DeleteMapping("/{id}/permanent")
    public Result<Void> permanentDeleteNotice(@PathVariable Long id) {
        noticeService.permanentDeleteNotice(id);
        return Result.success();
    }

    @Operation(summary = "批量永久删除公告")
    @PostMapping("/permanent-delete")
    public Result<Void> permanentDeleteNotices(@Valid @RequestBody DeleteNoticesDTO deleteNoticesDTO) {
        noticeService.permanentDeleteNotices(deleteNoticesDTO.getIds());
        return Result.success();
    }

    private String getCurrentUserNickname() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            String username = authentication.getName();
            User user = userService.getByUsername(username);
            if (user != null) {
                if (user.getNickname() != null && !user.getNickname().isEmpty()) {
                    return user.getNickname();
                }
                return user.getUsername();
            }
        }
        return "系统管理员";
    }
}
