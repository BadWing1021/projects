package com.csx.chinsesculture.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Comment {
    private Long id;
    private Long heritageId;
    private String nickname;
    private String identity;
    private String content;
    private Integer likeCount;
    private LocalDateTime createTime;

    // 非遗相关信息
    private String heritageName;
    private String heritageLevel;
    private String heritageCategory;
    private String heritageCover;
}
