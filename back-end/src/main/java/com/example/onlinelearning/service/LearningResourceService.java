package com.example.onlinelearning.service;

import com.example.onlinelearning.entity.LearningResource;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public interface LearningResourceService {

    int createResource(LearningResource resource);

    void saveFileToAttachment(Long resourceId, MultipartFile file, boolean isMain);

    String saveCoverImage(MultipartFile coverImage) throws IOException;

    LearningResource getResourceById(Long resourceId);

    List<LearningResource> getAllResources();

    List<LearningResource> getResourcesByTeacher(Integer teacherId);

    List<LearningResource> getPublishedResources();

    List<LearningResource> getHotResources(Integer limit);

    int updateResource(LearningResource resource);

    int deleteResource(Long resourceId);

    Map<String, Object> listResources(Integer subject, String title, Integer order, Integer page, Integer size);

    Map<String, Object> getResourceDetailWithRelations(Long resourceId);

    void recordResourceView(Long resourceId);

    Map<String, Object> toggleLike(Long resourceId, Integer userId);

    Map<String, Object> toggleFavorite(Long resourceId, Integer userId);

    Map<String, Object> getInteractionStatus(Long resourceId, Integer userId);

    //List<ExerciseSet> getExerciseSetsByResourceId(Long resourceId);

    // 推荐系统相关
    List<LearningResource> getResourcesBySubjectAndDifficulty(Integer subject, String difficulty);
}