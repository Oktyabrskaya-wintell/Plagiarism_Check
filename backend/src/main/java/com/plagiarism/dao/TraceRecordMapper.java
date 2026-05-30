package com.plagiarism.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.plagiarism.entity.TraceRecord;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TraceRecordMapper extends BaseMapper<TraceRecord> {
}