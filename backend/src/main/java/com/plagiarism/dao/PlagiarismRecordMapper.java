package com.plagiarism.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.plagiarism.entity.PlagiarismRecord;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PlagiarismRecordMapper extends BaseMapper<PlagiarismRecord> {
}