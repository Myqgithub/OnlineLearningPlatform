package com.example.onlinelearning.dto.request;

import com.example.onlinelearning.dto.AnswerItemDTO;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class SubmitExerciseSetRequest {

    private Long setId;                    // 习题集ID
    private Integer doTime;                // 作答耗时（秒）
    private List<AnswerItemDTO> answerItems;   // 每道题的作答

    // ==================== Getter 和 Setter (IDEA 生成) ====================

    public Long getSetId() {
        return setId;
    }

    public void setSetId(Long setId) {
        this.setId = setId;
    }

    public Integer getDoTime() {
        return doTime;
    }

    public void setDoTime(Integer doTime) {
        this.doTime = doTime;
    }

    public List<AnswerItemDTO> getAnswerItems() {
        return answerItems;
    }

    public void setAnswerItems(List<AnswerItemDTO> answerItems) {
        this.answerItems = answerItems;
    }
}
