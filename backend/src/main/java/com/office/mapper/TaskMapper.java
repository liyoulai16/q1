package com.office.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.office.entity.Task;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface TaskMapper extends BaseMapper<Task> {

    @Select("SELECT * FROM sys_task WHERE deleted = 1 ${ew.customSqlSegment}")
    Page<Task> selectDeletedPage(Page<Task> page, @Param(Constants.WRAPPER) Wrapper<Task> queryWrapper);

    @Update("UPDATE sys_task SET deleted = 0, update_time = NOW() WHERE id = #{id} AND deleted = 1")
    int restoreById(@Param("id") Long id);

    @Update("<script>" +
            "UPDATE sys_task SET deleted = 0, update_time = NOW() " +
            "WHERE id IN " +
            "<foreach collection='ids' item='id' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach>" +
            " AND deleted = 1" +
            "</script>")
    int restoreByIds(@Param("ids") List<Long> ids);

    @Select("SELECT * FROM sys_task WHERE id = #{id} AND deleted = 1")
    Task selectDeletedById(@Param("id") Long id);

    @Delete("DELETE FROM sys_task WHERE id = #{id} AND deleted = 1")
    int permanentDeleteById(@Param("id") Long id);

    @Delete("<script>" +
            "DELETE FROM sys_task WHERE id IN " +
            "<foreach collection='ids' item='id' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach>" +
            " AND deleted = 1" +
            "</script>")
    int permanentDeleteByIds(@Param("ids") List<Long> ids);
}
