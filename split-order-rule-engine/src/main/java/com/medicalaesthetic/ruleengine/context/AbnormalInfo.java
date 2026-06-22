package com.medicalaesthetic.ruleengine.context;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AbnormalInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    private String abnormalCode;
    private String abnormalName;
    private String abnormalReason;
    private Integer abnormalLevel;
}
