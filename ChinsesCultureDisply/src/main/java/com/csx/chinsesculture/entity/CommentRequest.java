package com.csx.chinsesculture.entity;

import lombok.Data;

@Data
public class CommentRequest {
    private Long heritageId;
    private String nickname;
    private String identity;
    private String content;
}
