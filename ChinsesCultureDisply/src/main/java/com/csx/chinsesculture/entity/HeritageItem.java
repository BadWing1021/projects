// HeritageItem.java
package com.csx.chinsesculture.entity;

import com.csx.chinsesculture.entity.Province;
import lombok.Data;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class HeritageItem {
    private Integer id;
    private Integer provinceId;
    private String name;
    private String category;
    private String level;
    private String batchNo;
    private String declarationArea;
    private String protectUnit;
    private String description;
    private String history;
    private String inheritance;
    private String coverImage;
    private String gallery; // JSON字符串存储
    private String videoUrl;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    
    private Province province;
    private List<Inheritor> inheritors;

    // 图集
    public List<String> getGalleryList() {
        if (gallery == null || gallery.isEmpty()) {
            return List.of();
        }
        return JSON.parseObject(gallery, new TypeReference<List<String>>() {});
    }
}
