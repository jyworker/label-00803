package com.link.common.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.link.common.entity.AuditLogEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AuditLogMapper extends BaseMapper<AuditLogEntity> {
}
