package com.medicalaesthetic.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.medicalaesthetic.domain.entity.CustomerOwnership;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CustomerOwnershipMapper extends BaseMapper<CustomerOwnership> {
}
