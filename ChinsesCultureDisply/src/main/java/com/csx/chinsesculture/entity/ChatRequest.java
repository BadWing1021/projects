// ChatRequest.java
package com.csx.chinsesculture.entity;

import lombok.Data;

@Data
public class ChatRequest {
    private String message;
    private String sessionId;
    private Integer heritageId;
    private String heritageName;
}
