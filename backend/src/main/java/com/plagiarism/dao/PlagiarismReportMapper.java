package com.plagiarism.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.plagiarism.entity.PlagiarismReport;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PlagiarismReportMapper extends BaseMapper<PlagiarismReport> {
}