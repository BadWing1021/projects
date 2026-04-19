package com.csx.chinsesculture.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CommentLike {
    private Long id;
    private Long commentId;
    private String deviceId;
    private LocalDateTime createTime;
}
