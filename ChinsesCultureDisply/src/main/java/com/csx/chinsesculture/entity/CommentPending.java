package com.csx.chinsesculture.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CommentPending {
    private Long id;
    private Long heritageId;
    private String nickname;
    private String identity;
    private String content;
    private String deviceId;
    private String ipAddress;
    
    // 审核状态: 0-待审核 1-通过 2-拒绝
    private Integer status;
    private String rejectReason;
    
    // AI审核结果
    private String aiResult;
    private Boolean aiFlagged;
    
    // 人工审核信息
    private LocalDateTime reviewTime;
    private String reviewer;
    
    private LocalDateTime createTime;
    
    // 非遗相关信息
    private String heritageName;
}
