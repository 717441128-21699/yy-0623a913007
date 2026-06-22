package com.medicalaesthetic.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.medicalaesthetic.domain.entity.BatchProcess;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface BatchProcessMapper extends BaseMapper<BatchProcess> {
}
