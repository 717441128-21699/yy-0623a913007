package com.medicalaesthetic.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.medicalaesthetic.domain.entity.Appeal;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AppealMapper extends BaseMapper<Appeal> {
}
