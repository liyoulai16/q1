package com.office.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.office.common.Result;
import com.office.dto.CreateDocumentDTO;
import com.office.dto.DeleteDocumentsDTO;
import com.office.dto.DocumentQueryDTO;
import com.office.dto.UpdateDocumentDTO;
import com.office.entity.Document;
import com.office.entity.User;
import com.office.service.DocumentService;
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

@Tag(name = "文档管理", description = "文档管理相关接口")
@RestController
@RequestMapping("/api/admin/documents")
@RequiredArgsConstructor
public class AdminDocumentController {

    private final DocumentService documentService;
    private final UserService userService;

    @Operation(summary = "分页查询文档列表")
    @GetMapping
    public Result<Page<Document>> queryDocuments(@Valid DocumentQueryDTO queryDTO) {
        Page<Document> page = documentService.queryDocuments(queryDTO);
        return Result.success(page);
    }

    @Operation(summary = "根据ID获取文档详情")
    @GetMapping("/{id}")
    public Result<Document> getDocumentById(@PathVariable Long id) {
        Document document = documentService.getDocumentById(id);
        return Result.success(document);
    }

    @Operation(summary = "创建文档")
    @PostMapping
    public Result<Void> createDocument(@Valid @RequestBody CreateDocumentDTO createDocumentDTO) {
        if (createDocumentDTO.getAuthor() == null || createDocumentDTO.getAuthor().isEmpty()) {
            String currentAuthor = getCurrentUserNickname();
            createDocumentDTO.setAuthor(currentAuthor);
        }
        
        if (createDocumentDTO.getExpireTime() == null) {
            createDocumentDTO.setExpireTime(LocalDateTime.now().plusDays(30));
        }
        
        documentService.createDocument(createDocumentDTO);
        return Result.success();
    }

    @Operation(summary = "更新文档信息")
    @PutMapping("/{id}")
    public Result<Void> updateDocument(@PathVariable Long id, @Valid @RequestBody UpdateDocumentDTO updateDocumentDTO) {
        documentService.updateDocument(id, updateDocumentDTO);
        return Result.success();
    }

    @Operation(summary = "删除文档")
    @DeleteMapping("/{id}")
    public Result<Void> deleteDocument(@PathVariable Long id) {
        documentService.deleteDocument(id);
        return Result.success();
    }

    @Operation(summary = "批量删除文档")
    @PostMapping("/delete")
    public Result<Void> deleteDocuments(@Valid @RequestBody DeleteDocumentsDTO deleteDocumentsDTO) {
        documentService.deleteDocuments(deleteDocumentsDTO.getIds());
        return Result.success();
    }

    @Operation(summary = "发布文档")
    @PostMapping("/{id}/publish")
    public Result<Void> publishDocument(@PathVariable Long id) {
        documentService.publishDocument(id);
        return Result.success();
    }

    @Operation(summary = "撤销文档")
    @PostMapping("/{id}/revoke")
    public Result<Void> revokeDocument(@PathVariable Long id) {
        documentService.revokeDocument(id);
        return Result.success();
    }

    @Operation(summary = "分页查询回收站文档列表")
    @GetMapping("/recycle")
    public Result<Page<Document>> queryDeletedDocuments(@Valid DocumentQueryDTO queryDTO) {
        Page<Document> page = documentService.queryDeletedDocuments(queryDTO);
        return Result.success(page);
    }

    @Operation(summary = "恢复单个文档")
    @PostMapping("/{id}/restore")
    public Result<Void> restoreDocument(@PathVariable Long id) {
        documentService.restoreDocument(id);
        return Result.success();
    }

    @Operation(summary = "批量恢复文档")
    @PostMapping("/restore")
    public Result<Void> restoreDocuments(@Valid @RequestBody DeleteDocumentsDTO deleteDocumentsDTO) {
        documentService.restoreDocuments(deleteDocumentsDTO.getIds());
        return Result.success();
    }

    @Operation(summary = "永久删除单个文档")
    @DeleteMapping("/{id}/permanent")
    public Result<Void> permanentDeleteDocument(@PathVariable Long id) {
        documentService.permanentDeleteDocument(id);
        return Result.success();
    }

    @Operation(summary = "批量永久删除文档")
    @PostMapping("/permanent-delete")
    public Result<Void> permanentDeleteDocuments(@Valid @RequestBody DeleteDocumentsDTO deleteDocumentsDTO) {
        documentService.permanentDeleteDocuments(deleteDocumentsDTO.getIds());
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
