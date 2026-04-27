package com.example.onlinelearning.mapper;

import com.example.onlinelearning.entity.ResourceTag;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface ResourceTagMapper {

    int insert(ResourceTag record);

    int insertSelective(ResourceTag record);

    int deleteByPrimaryKey(@Param("resourceId") Long resourceId, @Param("tagId") Long tagId);

    int deleteByResourceId(@Param("resourceId") Long resourceId);

    List<ResourceTag> selectByResourceId(@Param("resourceId") Long resourceId);

    List<ResourceTag> selectByTagId(@Param("tagId") Long tagId);

    // 批量插入资源标签（推荐系统常用）
    int batchInsert(@Param("list") List<ResourceTag> list);

    List<Map<String, Object>> listTagNamesByResourceIds(@Param("resourceIds") List<Long> resourceIds);
}