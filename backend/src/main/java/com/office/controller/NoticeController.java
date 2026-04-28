package com.office.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.office.common.Result;
import com.office.dto.NoticeQueryDTO;
import com.office.entity.Notice;
import com.office.service.NoticeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "通知公告", description = "通知公告相关接口")
@RestController
@RequestMapping("/api/notice")
@RequiredArgsConstructor
public class NoticeController {

    private final NoticeService noticeService;

    @Operation(summary = "获取最新公告列表")
    @GetMapping("/latest")
    public Result<List<Notice>> getLatestNotices(@RequestParam(required = false, defaultValue = "5") Integer limit) {
        List<Notice> notices = noticeService.getLatestNotices(limit);
        return Result.success(notices);
    }

    @Operation(summary = "分页查询公告列表")
    @GetMapping
    public Result<Page<Notice>> queryNotices(@Valid NoticeQueryDTO queryDTO) {
        queryDTO.setStatus(1);
        Page<Notice> page = noticeService.queryNotices(queryDTO);
        return Result.success(page);
    }

    @Operation(summary = "根据ID获取公告详情")
    @GetMapping("/{id}")
    public Result<Notice> getNoticeById(@PathVariable Long id) {
        Notice notice = noticeService.getNoticeById(id);
        if (notice.getStatus() != 1) {
            return Result.error(404, "公告不存在或未发布");
        }
        return Result.success(notice);
    }
}
