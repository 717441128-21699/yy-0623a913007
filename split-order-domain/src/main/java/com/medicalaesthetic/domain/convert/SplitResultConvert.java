package com.medicalaesthetic.domain.convert;

import com.medicalaesthetic.domain.dto.SplitRuleConfigDTO;
import com.medicalaesthetic.domain.entity.SplitResult;
import com.medicalaesthetic.domain.entity.SplitResultDetail;
import com.medicalaesthetic.domain.vo.SplitResultDetailVO;
import com.medicalaesthetic.domain.vo.SplitResultVO;
import com.medicalaesthetic.common.enums.ConsultantTypeEnum;
import com.medicalaesthetic.common.enums.OwnershipTypeEnum;
import com.medicalaesthetic.common.enums.ProcessStatusEnum;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.math.BigDecimal;
import java.util.List;

@Mapper(componentModel = "spring")
public interface SplitResultConvert {

    @Mapping(target = "processStatusName", source = "processStatus", qualifiedByName = "processStatusToName")
    @Mapping(target = "auditStatusName", source = "auditStatus", qualifiedByName = "auditStatusToName")
    SplitResultVO toSplitResultVO(SplitResult entity);

    List<SplitResultVO> toSplitResultVOList(List<SplitResult> list);

    @Mapping(target = "consultantTypeName", source = "consultantType", qualifiedByName = "consultantTypeToName")
    @Mapping(target = "ownershipTypeName", source = "ownershipType", qualifiedByName = "ownershipTypeToName")
    SplitResultDetailVO toSplitResultDetailVO(SplitResultDetail entity);

    List<SplitResultDetailVO> toSplitResultDetailVOList(List<SplitResultDetail> list);

    @Named("processStatusToName")
    static String processStatusToName(Integer status) {
        ProcessStatusEnum e = ProcessStatusEnum.getByCode(status);
        return e == null ? "" : e.getDesc();
    }

    @Named("auditStatusToName")
    static String auditStatusToName(Integer status) {
        if (status == null) {
            return "";
        }
        return switch (status) {
            case 1 -> "待审核";
            case 2 -> "审核通过";
            case 3 -> "审核拒绝";
            default -> "";
        };
    }

    @Named("consultantTypeToName")
    static String consultantTypeToName(Integer type) {
        ConsultantTypeEnum e = ConsultantTypeEnum.getByCode(type);
        return e == null ? "" : e.getDesc();
    }

    @Named("ownershipTypeToName")
    static String ownershipTypeToName(Integer type) {
        OwnershipTypeEnum e = OwnershipTypeEnum.getByCode(type);
        return e == null ? "" : e.getDesc();
    }
}
