package com.office.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.office.common.Result;
import com.office.dto.CreateNoticeDTO;
import com.office.dto.DeleteNoticesDTO;
import com.office.dto.NoticeQueryDTO;
import com.office.dto.UpdateNoticeDTO;
import com.office.entity.Notice;
import com.office.service.NoticeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "公告管理", description = "公告管理相关接口")
@RestController
@RequestMapping("/api/admin/notices")
@RequiredArgsConstructor
public class AdminNoticeController {

    private final NoticeService noticeService;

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
}
