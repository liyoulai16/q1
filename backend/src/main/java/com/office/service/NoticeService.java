package com.office.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.office.dto.CreateNoticeDTO;
import com.office.dto.NoticeQueryDTO;
import com.office.dto.UpdateNoticeDTO;
import com.office.entity.Notice;

import java.util.List;

public interface NoticeService extends IService<Notice> {
    
    Page<Notice> queryNotices(NoticeQueryDTO queryDTO);
    
    Notice getNoticeById(Long id);
    
    void createNotice(CreateNoticeDTO createNoticeDTO);
    
    void updateNotice(Long id, UpdateNoticeDTO updateNoticeDTO);
    
    void deleteNotice(Long id);
    
    void deleteNotices(List<Long> ids);
    
    List<Notice> getLatestNotices(Integer limit);
    
    void publishNotice(Long id);
    
    void revokeNotice(Long id);
    
    Page<Notice> queryDeletedNotices(NoticeQueryDTO queryDTO);
    
    void restoreNotice(Long id);
    
    void restoreNotices(List<Long> ids);
    
    void permanentDeleteNotice(Long id);
    
    void permanentDeleteNotices(List<Long> ids);
}
