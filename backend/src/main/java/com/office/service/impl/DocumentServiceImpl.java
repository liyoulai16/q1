package com.office.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.office.dto.CreateDocumentDTO;
import com.office.dto.DocumentQueryDTO;
import com.office.dto.UpdateDocumentDTO;
import com.office.entity.Document;
import com.office.exception.BusinessException;
import com.office.mapper.DocumentMapper;
import com.office.service.DocumentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentServiceImpl extends ServiceImpl<DocumentMapper, Document> 
        implements DocumentService {

    @Override
    public Page<Document> queryDocuments(DocumentQueryDTO queryDTO) {
        Page<Document> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        
        LambdaQueryWrapper<Document> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Document::getDeleted, 0);
        
        if (StringUtils.hasText(queryDTO.getTitle())) {
            queryWrapper.like(Document::getTitle, queryDTO.getTitle());
        }
        if (StringUtils.hasText(queryDTO.getAuthor())) {
            queryWrapper.like(Document::getAuthor, queryDTO.getAuthor());
        }
        if (queryDTO.getType() != null) {
            queryWrapper.eq(Document::getType, queryDTO.getType());
        }
        if (queryDTO.getStatus() != null) {
            queryWrapper.eq(Document::getStatus, queryDTO.getStatus());
        }
        if (StringUtils.hasText(queryDTO.getFileType())) {
            queryWrapper.eq(Document::getFileType, queryDTO.getFileType());
        }
        
        queryWrapper.orderByDesc(Document::getCreateTime);
        
        return page(page, queryWrapper);
    }

    @Override
    public Document getDocumentById(Long id) {
        Document document = getById(id);
        if (document == null || document.getDeleted() == 1) {
            throw new BusinessException("文档不存在");
        }
        return document;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createDocument(CreateDocumentDTO createDocumentDTO) {
        Document document = new Document();
        BeanUtils.copyProperties(createDocumentDTO, document);
        
        if (document.getStatus() == null) {
            document.setStatus(0);
        }
        if (document.getType() == null) {
            document.setType(1);
        }
        if (document.getDownloadCount() == null) {
            document.setDownloadCount(0);
        }
        
        document.setDeleted(0);
        document.setCreateTime(LocalDateTime.now());
        document.setUpdateTime(LocalDateTime.now());
        
        save(document);
        log.info("创建文档成功，标题: {}", document.getTitle());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDocument(Long id, UpdateDocumentDTO updateDocumentDTO) {
        Document document = getDocumentById(id);
        if (document == null) {
            throw new BusinessException("文档不存在");
        }

        LambdaUpdateWrapper<Document> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Document::getId, id);

        if (updateDocumentDTO.getTitle() != null) {
            updateWrapper.set(Document::getTitle, updateDocumentDTO.getTitle());
        }
        if (updateDocumentDTO.getDescription() != null) {
            updateWrapper.set(Document::getDescription, updateDocumentDTO.getDescription());
        }
        if (updateDocumentDTO.getAuthor() != null) {
            updateWrapper.set(Document::getAuthor, updateDocumentDTO.getAuthor());
        }
        if (updateDocumentDTO.getType() != null) {
            updateWrapper.set(Document::getType, updateDocumentDTO.getType());
        }
        if (updateDocumentDTO.getStatus() != null) {
            updateWrapper.set(Document::getStatus, updateDocumentDTO.getStatus());
        }
        if (updateDocumentDTO.getFilePath() != null) {
            updateWrapper.set(Document::getFilePath, updateDocumentDTO.getFilePath());
        }
        if (updateDocumentDTO.getFileType() != null) {
            updateWrapper.set(Document::getFileType, updateDocumentDTO.getFileType());
        }
        if (updateDocumentDTO.getFileSize() != null) {
            updateWrapper.set(Document::getFileSize, updateDocumentDTO.getFileSize());
        }
        if (updateDocumentDTO.getFileUrl() != null) {
            updateWrapper.set(Document::getFileUrl, updateDocumentDTO.getFileUrl());
        }
        if (updateDocumentDTO.getPublishTime() != null) {
            updateWrapper.set(Document::getPublishTime, updateDocumentDTO.getPublishTime());
        }
        if (updateDocumentDTO.getExpireTime() != null) {
            updateWrapper.set(Document::getExpireTime, updateDocumentDTO.getExpireTime());
        }
        if (updateDocumentDTO.getKeywords() != null) {
            updateWrapper.set(Document::getKeywords, updateDocumentDTO.getKeywords());
        }
        
        updateWrapper.set(Document::getUpdateTime, LocalDateTime.now());

        update(updateWrapper);
        log.info("更新文档成功，ID: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDocument(Long id) {
        Document document = getDocumentById(id);
        if (document == null) {
            throw new BusinessException("文档不存在");
        }
        
        removeById(id);
        log.info("删除文档成功，ID: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDocuments(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException("文档ID列表不能为空");
        }
        
        removeByIds(ids);
        log.info("批量删除文档成功，IDs: {}", ids);
    }

    @Override
    public List<Document> getLatestDocuments(Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 5;
        }
        
        LambdaQueryWrapper<Document> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Document::getDeleted, 0)
                .eq(Document::getStatus, 1)
                .orderByDesc(Document::getPublishTime, Document::getCreateTime)
                .last("LIMIT " + limit);
        
        return list(queryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publishDocument(Long id) {
        Document document = getDocumentById(id);
        if (document == null) {
            throw new BusinessException("文档不存在");
        }
        
        if (document.getStatus() == 1) {
            throw new BusinessException("文档已发布");
        }
        
        LambdaUpdateWrapper<Document> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Document::getId, id)
                .set(Document::getStatus, 1)
                .set(Document::getPublishTime, LocalDateTime.now())
                .set(Document::getUpdateTime, LocalDateTime.now());
        
        update(updateWrapper);
        log.info("发布文档成功，ID: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void revokeDocument(Long id) {
        Document document = getDocumentById(id);
        if (document == null) {
            throw new BusinessException("文档不存在");
        }
        
        if (document.getStatus() == 0) {
            throw new BusinessException("文档未发布");
        }
        
        LambdaUpdateWrapper<Document> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Document::getId, id)
                .set(Document::getStatus, 0)
                .set(Document::getUpdateTime, LocalDateTime.now());
        
        update(updateWrapper);
        log.info("撤销文档成功，ID: {}", id);
    }

    @Override
    public Page<Document> queryDeletedDocuments(DocumentQueryDTO queryDTO) {
        Page<Document> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        
        LambdaQueryWrapper<Document> queryWrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(queryDTO.getTitle())) {
            queryWrapper.like(Document::getTitle, queryDTO.getTitle());
        }
        if (StringUtils.hasText(queryDTO.getAuthor())) {
            queryWrapper.like(Document::getAuthor, queryDTO.getAuthor());
        }
        if (queryDTO.getType() != null) {
            queryWrapper.eq(Document::getType, queryDTO.getType());
        }
        
        queryWrapper.orderByDesc(Document::getUpdateTime);
        
        return baseMapper.selectDeletedPage(page, queryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void restoreDocument(Long id) {
        int rows = baseMapper.restoreById(id);
        if (rows == 0) {
            throw new BusinessException("文档不存在或未删除");
        }
        
        log.info("恢复文档成功，ID: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void restoreDocuments(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException("文档ID列表不能为空");
        }
        
        baseMapper.restoreByIds(ids);
        log.info("批量恢复文档成功，IDs: {}", ids);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void permanentDeleteDocument(Long id) {
        Document document = baseMapper.selectDeletedById(id);
        if (document == null) {
            throw new BusinessException("文档不存在或未删除");
        }
        
        int rows = baseMapper.permanentDeleteById(id);
        if (rows == 0) {
            throw new BusinessException("文档不存在或未删除");
        }
        
        log.info("永久删除文档成功，ID: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void permanentDeleteDocuments(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException("文档ID列表不能为空");
        }
        
        baseMapper.permanentDeleteByIds(ids);
        log.info("批量永久删除文档成功，IDs: {}", ids);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void incrementDownloadCount(Long id) {
        Document document = getDocumentById(id);
        if (document == null) {
            throw new BusinessException("文档不存在");
        }
        
        int rows = baseMapper.incrementDownloadCount(id);
        if (rows == 0) {
            throw new BusinessException("更新下载次数失败");
        }
        
        log.info("更新文档下载次数成功，ID: {}", id);
    }
}
