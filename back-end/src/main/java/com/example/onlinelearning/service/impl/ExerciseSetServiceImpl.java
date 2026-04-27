package com.example.onlinelearning.service.impl;

import com.example.onlinelearning.entity.Exercise;
import com.example.onlinelearning.entity.ExerciseSet;
import com.example.onlinelearning.exception.BusinessException;
import com.example.onlinelearning.mapper.ExerciseSetMapper;
import com.example.onlinelearning.service.ExerciseService;
import com.example.onlinelearning.service.ExerciseSetService;
import com.example.onlinelearning.vo.ExerciseSetDetailVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
public class ExerciseSetServiceImpl implements ExerciseSetService {

    @Autowired
    private ExerciseSetMapper exerciseSetMapper;

    @Autowired
    private ExerciseService exerciseService;

    @Override
    @Transactional
    public int createExerciseSet(ExerciseSet exerciseSet) {
        if (exerciseSet == null || exerciseSet.getTitle() == null) {
            throw new BusinessException(400, "练习集标题不能为空");
        }
        if (exerciseSet.getTeacherId() == null) {
            throw new BusinessException(400, "教师ID不能为空");
        }
        log.info("创建练习集: {}", exerciseSet.getTitle());
        return exerciseSetMapper.insertSelective(exerciseSet);
    }

    @Override
    public ExerciseSet getExerciseSetById(Long setId) {
        if (setId == null) {
            throw new BusinessException(400, "练习集ID不能为空");
        }
        ExerciseSet set = exerciseSetMapper.selectByPrimaryKey(setId);
        if (set == null) {
            throw new BusinessException(404, "练习集不存在");
        }
        return set;
    }

    @Override
    public List<ExerciseSet> getExerciseSetsByResource(Long resourceId) {
        return exerciseSetMapper.selectByResourceId(resourceId);
    }

    @Override
    public List<ExerciseSet> getIndependentExerciseSets() {
        return exerciseSetMapper.selectIndependentSets();
    }

    @Override
    public List<ExerciseSet> getExerciseSetsByTeacher(Integer teacherId) {
        if (teacherId == null) {
            throw new BusinessException(400, "教师ID不能为空");
        }
        return exerciseSetMapper.selectByTeacherId(teacherId);
    }

    @Override
    @Transactional
    public int updateExerciseSet(ExerciseSet exerciseSet) {
        if (exerciseSet == null || exerciseSet.getSetId() == null) {
            throw new BusinessException(400, "练习集ID不能为空");
        }
        log.info("更新练习集: {}", exerciseSet.getSetId());
        return exerciseSetMapper.updateByPrimaryKeySelective(exerciseSet);
    }

    @Override
    @Transactional
    public int deleteExerciseSet(Long setId) {
        if (setId == null) {
            throw new BusinessException(400, "练习集ID不能为空");
        }
        log.info("删除练习集: {}", setId);
        return exerciseSetMapper.deleteByPrimaryKey(setId);
    }

    @Override
    @Transactional(readOnly = true)
    public ExerciseSetDetailVO getExerciseSetDetailForAnswer(Long setId) {
        if (setId == null) {
            throw new BusinessException(400, "习题集ID不能为空");
        }

        // 查询习题集基本信息
        ExerciseSet set = exerciseSetMapper.selectByPrimaryKey(setId);
        if (set == null) {
            throw new BusinessException(404, "习题集不存在");
        }

        // 查询该习题集下的所有题目（按题号顺序）
        List<Exercise> exercises = exerciseService.getExercisesBySetId(setId);

        ExerciseSetDetailVO vo = new ExerciseSetDetailVO();
        vo.setSetId(set.getSetId());
        vo.setTitle(set.getTitle());
        vo.setDescription(set.getDescription() != null ? set.getDescription() : "");
        vo.setTotalScore(set.getTotalScore());
        vo.setDurationMinutes(set.getDurationMinutes());
        vo.setPassScore(set.getPassScore());
        vo.setExercises(exercises);

        log.info("成功加载习题集详情 setId={}, 共{}道题", setId, exercises.size());
        return vo;
    }

    /**
     * 增加习题集的提交次数（提交答题后调用）
     */
    @Override
    @Transactional
    public int incrementSubmitCount(Long setId) {
        if (setId == null) {
            throw new BusinessException(400, "习题集ID不能为空");
        }
        log.info("增加习题集提交次数 setId: {}", setId);
        return exerciseSetMapper.incrementSubmitCount(setId);
    }
}