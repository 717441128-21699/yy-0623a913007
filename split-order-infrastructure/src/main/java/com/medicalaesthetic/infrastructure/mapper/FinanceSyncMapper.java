package com.medicalaesthetic.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.medicalaesthetic.domain.entity.FinanceSync;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface FinanceSyncMapper extends BaseMapper<FinanceSync> {
}
