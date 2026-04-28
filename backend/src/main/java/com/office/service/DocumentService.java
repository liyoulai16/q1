package com.office.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.office.dto.CreateDocumentDTO;
import com.office.dto.DocumentQueryDTO;
import com.office.dto.UpdateDocumentDTO;
import com.office.entity.Document;

import java.util.List;

public interface DocumentService extends IService<Document> {
    
    Page<Document> queryDocuments(DocumentQueryDTO queryDTO);
    
    Document getDocumentById(Long id);
    
    void createDocument(CreateDocumentDTO createDocumentDTO);
    
    void updateDocument(Long id, UpdateDocumentDTO updateDocumentDTO);
    
    void deleteDocument(Long id);
    
    void deleteDocuments(List<Long> ids);
    
    List<Document> getLatestDocuments(Integer limit);
    
    void publishDocument(Long id);
    
    void revokeDocument(Long id);
    
    Page<Document> queryDeletedDocuments(DocumentQueryDTO queryDTO);
    
    void restoreDocument(Long id);
    
    void restoreDocuments(List<Long> ids);
    
    void permanentDeleteDocument(Long id);
    
    void permanentDeleteDocuments(List<Long> ids);
    
    void incrementDownloadCount(Long id);
}
