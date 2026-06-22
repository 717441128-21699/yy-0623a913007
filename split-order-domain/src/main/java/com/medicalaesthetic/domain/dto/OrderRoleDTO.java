package com.medicalaesthetic.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

@Data
public class OrderRoleDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "角色类型不能为空")
    private Integer roleType;

    @NotBlank(message = "咨询师编码不能为空")
    private String consultantCode;

    @NotBlank(message = "咨询师姓名不能为空")
    private String consultantName;

    @NotBlank(message = "门店编码不能为空")
    private String storeCode;

    private String storeName;

    private Integer involvementDegree;

    private Integer roleSource;

    private String remark;
}
