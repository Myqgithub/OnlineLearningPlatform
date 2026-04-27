package com.example.onlinelearning.mapper;

import com.example.onlinelearning.entity.CourseSection;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CourseSectionMapper {

    int insert(CourseSection record);

    int insertSelective(CourseSection record);     // ← 需要这个

    CourseSection selectByPrimaryKey(Long sectionId);

    int updateByPrimaryKeySelective(CourseSection record);  // ← 需要这个

    int updateByPrimaryKey(CourseSection record);

    int deleteByPrimaryKey(Long sectionId);

    // 业务方法
    List<CourseSection> selectByResourceId(@Param("resourceId") Long resourceId);

    int deleteByResourceId(@Param("resourceId") Long resourceId);

    List<CourseSection> selectByResourceIdOrderBySectionOrder(@Param("resourceId") Long resourceId);
}