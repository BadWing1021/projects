package com.csx.chinsesculture.controller;

import com.csx.chinsesculture.entity.Comment;
import com.csx.chinsesculture.entity.CommentRequest;
import com.csx.chinsesculture.service.CommentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/comment")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CommentController {
    
    private final CommentService commentService;
    

    @PostMapping("/add")
    public Map<String, Object> addComment(@RequestBody CommentRequest request,
                                           @RequestHeader(value = "X-Device-Id", required = false) String deviceId) {
        log.info("发表评论: heritageId={}, deviceId={}", request.getHeritageId(), deviceId);
        
        
        if (deviceId == null || deviceId.isEmpty()) {
            deviceId = "device_" + System.currentTimeMillis();
        }
        
        return commentService.addComment(request, deviceId);
    }
    

    @GetMapping("/list/{heritageId}")
    public List<Comment> getComments(@PathVariable Long heritageId) {
        log.info("获取评论列表: heritageId={}", heritageId);
        return commentService.getComments(heritageId);
    }


    @GetMapping("/list/all")
    public List<Comment> getAllComments() {
        log.info("获取所有评论列表");
        return commentService.getAllComments();
    }
    

    @PostMapping("/like/{commentId}")
    public Map<String, Object> toggleLike(@PathVariable Long commentId,
                                          @RequestHeader(value = "X-Device-Id", required = false) String deviceId) {
        log.info("点赞操作: commentId={}, deviceId={}", commentId, deviceId);
        
        if (deviceId == null || deviceId.isEmpty()) {
            deviceId = "device_" + System.currentTimeMillis();
        }
        
        return commentService.toggleLike(commentId, deviceId);
    }
    

    @DeleteMapping("/{commentId}")
    public Map<String, Object> deleteComment(@PathVariable Long commentId) {
        log.info("删除评论: commentId={}", commentId);
        boolean success = commentService.deleteComment(commentId);
        return Map.of("success", success, "message", success ? "删除成功" : "删除失败");
    }
}
