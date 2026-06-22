package com.medicalaesthetic.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConsultantTypeRatioDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer consultantType;

    private String consultantTypeName;

    private BigDecimal splitRatio;

    private String description;
}
