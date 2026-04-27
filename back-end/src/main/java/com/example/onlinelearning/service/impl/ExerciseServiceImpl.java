package com.example.onlinelearning.service.impl;

import com.example.onlinelearning.entity.Exercise;
import com.example.onlinelearning.exception.BusinessException;
import com.example.onlinelearning.mapper.ExerciseMapper;
import com.example.onlinelearning.service.ExerciseService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
public class ExerciseServiceImpl implements ExerciseService {

    @Autowired
    private ExerciseMapper exerciseMapper;

    @Override
    @Transactional
    public int createExercise(Exercise exercise) {
        if (exercise == null || exercise.getSetId() == null || exercise.getContent() == null) {
            throw new BusinessException(400, "练习题所属练习集和内容不能为空");
        }
        log.info("创建练习题，所属练习集: {}", exercise.getSetId());
        return exerciseMapper.insertSelective(exercise);
    }

    @Override
    public List<Exercise> getExercisesBySetId(Long setId) {
        if (setId == null) {
            throw new BusinessException(400, "练习集ID不能为空");
        }
        return exerciseMapper.selectBySetIdOrderByQuestionOrder(setId);
    }

    @Override
    public Exercise getExerciseById(Long exerciseId) {
        if (exerciseId == null) {
            throw new BusinessException(400, "题目ID不能为空");
        }
        return exerciseMapper.selectByPrimaryKey(exerciseId);
    }

    @Override
    @Transactional
    public int updateExercise(Exercise exercise) {
        if (exercise == null || exercise.getExerciseId() == null) {
            throw new BusinessException(400, "题目ID不能为空");
        }
        return exerciseMapper.updateByPrimaryKeySelective(exercise);
    }

    @Override
    @Transactional
    public int deleteExercise(Long exerciseId) {
        if (exerciseId == null) {
            throw new BusinessException(400, "题目ID不能为空");
        }
        return exerciseMapper.deleteByPrimaryKey(exerciseId);
    }

    @Override
    public int countExercisesBySet(Long setId) {
        if (setId == null) {
            throw new BusinessException(400, "练习集ID不能为空");
        }
        return exerciseMapper.countBySetId(setId);
    }
}