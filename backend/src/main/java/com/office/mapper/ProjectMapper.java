package com.office.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.office.entity.Project;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ProjectMapper extends BaseMapper<Project> {

    @Select("SELECT * FROM sys_project WHERE deleted = 1 ${ew.customSqlSegment}")
    Page<Project> selectDeletedPage(Page<Project> page, @Param(Constants.WRAPPER) Wrapper<Project> queryWrapper);

    @Update("UPDATE sys_project SET deleted = 0, update_time = NOW() WHERE id = #{id} AND deleted = 1")
    int restoreById(@Param("id") Long id);

    @Update("<script>" +
            "UPDATE sys_project SET deleted = 0, update_time = NOW() " +
            "WHERE id IN " +
            "<foreach collection='ids' item='id' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach>" +
            " AND deleted = 1" +
            "</script>")
    int restoreByIds(@Param("ids") List<Long> ids);

    @Select("SELECT * FROM sys_project WHERE id = #{id} AND deleted = 1")
    Project selectDeletedById(@Param("id") Long id);

    @Delete("DELETE FROM sys_project WHERE id = #{id} AND deleted = 1")
    int permanentDeleteById(@Param("id") Long id);

    @Delete("<script>" +
            "DELETE FROM sys_project WHERE id IN " +
            "<foreach collection='ids' item='id' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach>" +
            " AND deleted = 1" +
            "</script>")
    int permanentDeleteByIds(@Param("ids") List<Long> ids);
}
