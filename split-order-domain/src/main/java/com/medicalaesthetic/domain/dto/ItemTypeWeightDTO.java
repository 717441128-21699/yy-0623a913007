package com.medicalaesthetic.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ItemTypeWeightDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String itemType;

    private String itemTypeName;

    private BigDecimal weightRatio;

    private String description;
}
