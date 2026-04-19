// Province.java
package com.csx.chinsesculture.entity;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class Province {
    private Integer id;
    private String provinceCode;
    private String provinceName;
    private String aliasName;
    private String description;
    private Double latitude;
    private Double longitude;
    private LocalDateTime createdAt;

    // 非数据库字段
    private List<HeritageItem> heritageList;
    private Integer heritageCount;
}
