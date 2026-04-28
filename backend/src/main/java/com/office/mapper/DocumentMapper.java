package com.office.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.office.entity.Document;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface DocumentMapper extends BaseMapper<Document> {

    @Select("SELECT * FROM sys_document WHERE deleted = 1 ${ew.customSqlSegment}")
    Page<Document> selectDeletedPage(Page<Document> page, @Param(Constants.WRAPPER) Wrapper<Document> queryWrapper);

    @Update("UPDATE sys_document SET deleted = 0, update_time = NOW() WHERE id = #{id} AND deleted = 1")
    int restoreById(@Param("id") Long id);

    @Update("<script>" +
            "UPDATE sys_document SET deleted = 0, update_time = NOW() " +
            "WHERE id IN " +
            "<foreach collection='ids' item='id' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach>" +
            " AND deleted = 1" +
            "</script>")
    int restoreByIds(@Param("ids") List<Long> ids);

    @Select("SELECT * FROM sys_document WHERE id = #{id} AND deleted = 1")
    Document selectDeletedById(@Param("id") Long id);

    @Delete("DELETE FROM sys_document WHERE id = #{id} AND deleted = 1")
    int permanentDeleteById(@Param("id") Long id);

    @Delete("<script>" +
            "DELETE FROM sys_document WHERE id IN " +
            "<foreach collection='ids' item='id' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach>" +
            " AND deleted = 1" +
            "</script>")
    int permanentDeleteByIds(@Param("ids") List<Long> ids);

    @Update("UPDATE sys_document SET download_count = download_count + 1 WHERE id = #{id} AND deleted = 0")
    int incrementDownloadCount(@Param("id") Long id);
}
