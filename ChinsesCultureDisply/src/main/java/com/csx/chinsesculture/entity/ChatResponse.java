// ChatResponse.java
package com.csx.chinsesculture.entity;

import lombok.Data;
import java.util.List;

@Data
public class ChatResponse {
    private String answer;
    private List<HeritageReference> references;
    private boolean success;
    private String error;
    
    @Data
    public static class HeritageReference {
        private Integer id;
        private String name;
        private String category;
        private String level;
        private String province;
        private String matchReason;
    }
}
