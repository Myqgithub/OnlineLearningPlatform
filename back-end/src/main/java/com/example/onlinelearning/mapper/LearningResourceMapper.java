package com.example.onlinelearning.mapper;

import com.example.onlinelearning.entity.CourseAttachment;
import com.example.onlinelearning.entity.CourseSection;
import com.example.onlinelearning.entity.LearningResource;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface LearningResourceMapper {

    // 基础CRUD
    int insert(LearningResource record);

    int insertSelective(LearningResource record);

    LearningResource selectByPrimaryKey(Long resourceId);

    int updateByPrimaryKeySelective(LearningResource record);

    int updateByPrimaryKey(LearningResource record);

    int deleteByPrimaryKey(Long resourceId);

    // 业务常用查询
    List<LearningResource> selectAll();

    List<LearningResource> selectByTeacherId(@Param("teacherId") Integer teacherId);

    List<LearningResource> selectBySubjectAndDifficulty(@Param("subject") Integer subject,
                                                        @Param("difficulty") String difficulty);

    List<LearningResource> selectPublished();

    // 分页查询资源列表
    List<LearningResource> selectResourceList(
            @Param("subject") Integer subject,
            @Param("title") String title,
            @Param("order") Integer order,
            @Param("offset") Integer offset,
            @Param("size") Integer size
    );

    // 查询总记录数
    int countResourceList(
            @Param("subject") Integer subject,
            @Param("title") String title,
            @Param("order") Integer order
    );

    // 用于推荐系统：按浏览量/点赞量排序热门资源
    List<LearningResource> selectHotResources(@Param("limit") Integer limit);

    List<LearningResource> selectByIds(@Param("ids") List<Long> ids);

    // 带标签的资源列表（后续可扩展）
    List<LearningResource> selectByTagId(@Param("tagId") Long tagId);

    /**
     * 查询资源详情（包含章节和附件）
     */
    LearningResource selectResourceWithRelations(@Param("resourceId") Long resourceId);

    /**
     * 查询课程章节（仅当 resource_type = 'course' 时有效）
     */
    List<CourseSection> selectSectionsByResourceId(@Param("resourceId") Long resourceId);

    /**
     * 查询课程附件
     */
    List<CourseAttachment> selectAttachmentsByResourceId(@Param("resourceId") Long resourceId);

    // 添加分页查询方法
    List<LearningResource> selectByTeacherIdPaged(@Param("teacherId") Integer teacherId,
                                                  @Param("offset") int offset,
                                                  @Param("size") int size);

    // 添加计数方法
    int countByTeacherId(@Param("teacherId") Integer teacherId);

    int incrementViewCount(@Param("resourceId") Long resourceId);

    int incrementLikeCount(@Param("resourceId") Long resourceId);

    int decrementLikeCount(@Param("resourceId") Long resourceId);

    int insertResourceLike(@Param("resourceId") Long resourceId, @Param("userId") Integer userId);

    int deleteResourceLike(@Param("resourceId") Long resourceId, @Param("userId") Integer userId);

    int existsResourceLike(@Param("resourceId") Long resourceId, @Param("userId") Integer userId);

    int insertResourceFavorite(@Param("resourceId") Long resourceId, @Param("userId") Integer userId);

    int deleteResourceFavorite(@Param("resourceId") Long resourceId, @Param("userId") Integer userId);

    int existsResourceFavorite(@Param("resourceId") Long resourceId, @Param("userId") Integer userId);
}