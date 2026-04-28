package com.office.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.office.dto.CreateNoticeDTO;
import com.office.dto.NoticeQueryDTO;
import com.office.dto.UpdateNoticeDTO;
import com.office.entity.Notice;
import com.office.exception.BusinessException;
import com.office.mapper.NoticeMapper;
import com.office.service.NoticeService;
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
public class NoticeServiceImpl extends ServiceImpl<NoticeMapper, Notice> 
        implements NoticeService {

    @Override
    public Page<Notice> queryNotices(NoticeQueryDTO queryDTO) {
        Page<Notice> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        
        LambdaQueryWrapper<Notice> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Notice::getDeleted, 0);
        
        if (StringUtils.hasText(queryDTO.getTitle())) {
            queryWrapper.like(Notice::getTitle, queryDTO.getTitle());
        }
        if (StringUtils.hasText(queryDTO.getAuthor())) {
            queryWrapper.like(Notice::getAuthor, queryDTO.getAuthor());
        }
        if (queryDTO.getType() != null) {
            queryWrapper.eq(Notice::getType, queryDTO.getType());
        }
        if (queryDTO.getStatus() != null) {
            queryWrapper.eq(Notice::getStatus, queryDTO.getStatus());
        }
        
        queryWrapper.orderByDesc(Notice::getCreateTime);
        
        return page(page, queryWrapper);
    }

    @Override
    public Notice getNoticeById(Long id) {
        Notice notice = getById(id);
        if (notice == null || notice.getDeleted() == 1) {
            throw new BusinessException("公告不存在");
        }
        return notice;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createNotice(CreateNoticeDTO createNoticeDTO) {
        Notice notice = new Notice();
        BeanUtils.copyProperties(createNoticeDTO, notice);
        
        if (notice.getStatus() == null) {
            notice.setStatus(0);
        }
        if (notice.getType() == null) {
            notice.setType(1);
        }
        
        notice.setDeleted(0);
        notice.setCreateTime(LocalDateTime.now());
        notice.setUpdateTime(LocalDateTime.now());
        
        save(notice);
        log.info("创建公告成功，标题: {}", notice.getTitle());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateNotice(Long id, UpdateNoticeDTO updateNoticeDTO) {
        Notice notice = getNoticeById(id);
        if (notice == null) {
            throw new BusinessException("公告不存在");
        }

        LambdaUpdateWrapper<Notice> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Notice::getId, id);

        if (updateNoticeDTO.getTitle() != null) {
            updateWrapper.set(Notice::getTitle, updateNoticeDTO.getTitle());
        }
        if (updateNoticeDTO.getContent() != null) {
            updateWrapper.set(Notice::getContent, updateNoticeDTO.getContent());
        }
        if (updateNoticeDTO.getAuthor() != null) {
            updateWrapper.set(Notice::getAuthor, updateNoticeDTO.getAuthor());
        }
        if (updateNoticeDTO.getType() != null) {
            updateWrapper.set(Notice::getType, updateNoticeDTO.getType());
        }
        if (updateNoticeDTO.getStatus() != null) {
            updateWrapper.set(Notice::getStatus, updateNoticeDTO.getStatus());
        }
        if (updateNoticeDTO.getPublishTime() != null) {
            updateWrapper.set(Notice::getPublishTime, updateNoticeDTO.getPublishTime());
        }
        if (updateNoticeDTO.getExpireTime() != null) {
            updateWrapper.set(Notice::getExpireTime, updateNoticeDTO.getExpireTime());
        }
        if (updateNoticeDTO.getLinkUrl() != null) {
            updateWrapper.set(Notice::getLinkUrl, updateNoticeDTO.getLinkUrl());
        }
        
        updateWrapper.set(Notice::getUpdateTime, LocalDateTime.now());

        update(updateWrapper);
        log.info("更新公告成功，ID: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteNotice(Long id) {
        Notice notice = getNoticeById(id);
        if (notice == null) {
            throw new BusinessException("公告不存在");
        }
        
        removeById(id);
        log.info("删除公告成功，ID: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteNotices(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException("公告ID列表不能为空");
        }
        
        removeByIds(ids);
        log.info("批量删除公告成功，IDs: {}", ids);
    }

    @Override
    public List<Notice> getLatestNotices(Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 5;
        }
        
        LambdaQueryWrapper<Notice> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Notice::getDeleted, 0)
                .eq(Notice::getStatus, 1)
                .orderByDesc(Notice::getPublishTime, Notice::getCreateTime)
                .last("LIMIT " + limit);
        
        return list(queryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publishNotice(Long id) {
        Notice notice = getNoticeById(id);
        if (notice == null) {
            throw new BusinessException("公告不存在");
        }
        
        if (notice.getStatus() == 1) {
            throw new BusinessException("公告已发布");
        }
        
        LambdaUpdateWrapper<Notice> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Notice::getId, id)
                .set(Notice::getStatus, 1)
                .set(Notice::getPublishTime, LocalDateTime.now())
                .set(Notice::getUpdateTime, LocalDateTime.now());
        
        update(updateWrapper);
        log.info("发布公告成功，ID: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void revokeNotice(Long id) {
        Notice notice = getNoticeById(id);
        if (notice == null) {
            throw new BusinessException("公告不存在");
        }
        
        if (notice.getStatus() == 0) {
            throw new BusinessException("公告未发布");
        }
        
        LambdaUpdateWrapper<Notice> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Notice::getId, id)
                .set(Notice::getStatus, 0)
                .set(Notice::getUpdateTime, LocalDateTime.now());
        
        update(updateWrapper);
        log.info("撤销公告成功，ID: {}", id);
    }

    @Override
    public Page<Notice> queryDeletedNotices(NoticeQueryDTO queryDTO) {
        Page<Notice> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        
        LambdaQueryWrapper<Notice> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Notice::getDeleted, 1);
        
        if (StringUtils.hasText(queryDTO.getTitle())) {
            queryWrapper.like(Notice::getTitle, queryDTO.getTitle());
        }
        if (StringUtils.hasText(queryDTO.getAuthor())) {
            queryWrapper.like(Notice::getAuthor, queryDTO.getAuthor());
        }
        if (queryDTO.getType() != null) {
            queryWrapper.eq(Notice::getType, queryDTO.getType());
        }
        
        queryWrapper.orderByDesc(Notice::getUpdateTime);
        
        return baseMapper.selectPage(page, queryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void restoreNotice(Long id) {
        LambdaUpdateWrapper<Notice> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Notice::getId, id)
                .eq(Notice::getDeleted, 1)
                .set(Notice::getDeleted, 0)
                .set(Notice::getUpdateTime, LocalDateTime.now());
        
        int rows = baseMapper.update(null, updateWrapper);
        if (rows == 0) {
            throw new BusinessException("公告不存在或未删除");
        }
        
        log.info("恢复公告成功，ID: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void restoreNotices(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException("公告ID列表不能为空");
        }
        
        LambdaUpdateWrapper<Notice> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.in(Notice::getId, ids)
                .eq(Notice::getDeleted, 1)
                .set(Notice::getDeleted, 0)
                .set(Notice::getUpdateTime, LocalDateTime.now());
        
        baseMapper.update(null, updateWrapper);
        log.info("批量恢复公告成功，IDs: {}", ids);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void permanentDeleteNotice(Long id) {
        LambdaQueryWrapper<Notice> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Notice::getId, id)
                .eq(Notice::getDeleted, 1);
        
        Notice notice = baseMapper.selectOne(queryWrapper);
        if (notice == null) {
            throw new BusinessException("公告不存在或未删除");
        }
        
        baseMapper.deleteById(id);
        log.info("永久删除公告成功，ID: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void permanentDeleteNotices(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException("公告ID列表不能为空");
        }
        
        baseMapper.deleteBatchIds(ids);
        log.info("批量永久删除公告成功，IDs: {}", ids);
    }
}
