package com.medicalaesthetic.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AbnormalStatItemVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String abnormalCode;

    private String abnormalName;

    private Integer count;

    private String description;

    private String handleSuggestion;
}
