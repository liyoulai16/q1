package com.office.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.office.entity.Notice;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface NoticeMapper extends BaseMapper<Notice> {

    @Select("SELECT * FROM sys_notice WHERE deleted = 1 ${ew.customSqlSegment}")
    Page<Notice> selectDeletedPage(Page<Notice> page, @Param(Constants.WRAPPER) Wrapper<Notice> queryWrapper);

    @Update("UPDATE sys_notice SET deleted = 0, update_time = NOW() WHERE id = #{id} AND deleted = 1")
    int restoreById(@Param("id") Long id);

    @Update("<script>" +
            "UPDATE sys_notice SET deleted = 0, update_time = NOW() " +
            "WHERE id IN " +
            "<foreach collection='ids' item='id' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach>" +
            " AND deleted = 1" +
            "</script>")
    int restoreByIds(@Param("ids") List<Long> ids);

    @Select("SELECT * FROM sys_notice WHERE id = #{id} AND deleted = 1")
    Notice selectDeletedById(@Param("id") Long id);

    @Delete("DELETE FROM sys_notice WHERE id = #{id} AND deleted = 1")
    int permanentDeleteById(@Param("id") Long id);

    @Delete("<script>" +
            "DELETE FROM sys_notice WHERE id IN " +
            "<foreach collection='ids' item='id' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach>" +
            " AND deleted = 1" +
            "</script>")
    int permanentDeleteByIds(@Param("ids") List<Long> ids);
}
