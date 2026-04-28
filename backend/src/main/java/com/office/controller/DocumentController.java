package com.office.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.office.common.Result;
import com.office.dto.DocumentQueryDTO;
import com.office.entity.Document;
import com.office.service.DocumentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "文档", description = "文档相关接口")
@RestController
@RequestMapping("/api/document")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;

    @Operation(summary = "获取最新文档列表")
    @GetMapping("/latest")
    public Result<List<Document>> getLatestDocuments(@RequestParam(required = false, defaultValue = "5") Integer limit) {
        List<Document> documents = documentService.getLatestDocuments(limit);
        return Result.success(documents);
    }

    @Operation(summary = "分页查询文档列表")
    @GetMapping
    public Result<Page<Document>> queryDocuments(@Valid DocumentQueryDTO queryDTO) {
        queryDTO.setStatus(1);
        Page<Document> page = documentService.queryDocuments(queryDTO);
        return Result.success(page);
    }

    @Operation(summary = "根据ID获取文档详情")
    @GetMapping("/{id}")
    public Result<Document> getDocumentById(@PathVariable Long id) {
        Document document = documentService.getDocumentById(id);
        if (document.getStatus() != 1) {
            return Result.error(404, "文档不存在或未发布");
        }
        return Result.success(document);
    }

    @Operation(summary = "记录文档下载")
    @PostMapping("/{id}/download")
    public Result<Void> recordDownload(@PathVariable Long id) {
        documentService.incrementDownloadCount(id);
        return Result.success();
    }
}
