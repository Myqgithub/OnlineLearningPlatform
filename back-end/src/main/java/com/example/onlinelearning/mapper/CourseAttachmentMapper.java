package com.example.onlinelearning.mapper;

import com.example.onlinelearning.entity.CourseAttachment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CourseAttachmentMapper {

    int insert(CourseAttachment record);

    int insertSelective(CourseAttachment record);

    CourseAttachment selectByPrimaryKey(Long attachmentId);

    int updateByPrimaryKeySelective(CourseAttachment record);

    int updateByPrimaryKey(CourseAttachment record);

    int deleteByPrimaryKey(Long attachmentId);

    List<CourseAttachment> selectByResourceId(@Param("resourceId") Long resourceId);

    List<CourseAttachment> selectBySectionId(@Param("sectionId") Long sectionId);

    int deleteByResourceId(@Param("resourceId") Long resourceId);
}