package com.example.onlinelearning.mapper;

import com.example.onlinelearning.entity.Tag;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TagMapper {

    int insert(Tag record);

    int insertSelective(Tag record);

    Tag selectByPrimaryKey(Long tagId);

    int updateByPrimaryKeySelective(Tag record);

    int updateByPrimaryKey(Tag record);

    int deleteByPrimaryKey(Long tagId);

    List<Tag> selectAll();

    Tag selectByTagName(@Param("tagName") String tagName);

    List<Tag> selectByTagType(@Param("tagType") String tagType);
}