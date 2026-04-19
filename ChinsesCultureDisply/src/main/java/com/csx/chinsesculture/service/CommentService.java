package com.csx.chinsesculture.service;

import com.csx.chinsesculture.entity.Comment;
import com.csx.chinsesculture.entity.CommentLike;
import com.csx.chinsesculture.entity.CommentPending;
import com.csx.chinsesculture.entity.CommentRequest;
import com.csx.chinsesculture.mapper.CommentLikeMapper;
import com.csx.chinsesculture.mapper.CommentMapper;
import com.csx.chinsesculture.mapper.CommentPendingMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class CommentService {
    
    private final CommentMapper commentMapper;
    private final CommentLikeMapper commentLikeMapper;
    private final CommentPendingMapper commentPendingMapper;
    private final CommentModerationService moderationService;
    private final JdbcTemplate jdbcTemplate;
    

    @Transactional
    public Map<String, Object> addComment(CommentRequest request, String deviceId) {
        Map<String, Object> result = new HashMap<>();
        
        // 敏感词检测
        String violation = moderationService.moderateQuick(request.getContent());
        if (violation != null) {
            result.put("success", false);
            result.put("message", violation);
            return result;
        }
        
        // 保存待审核
        CommentPending pending = new CommentPending();
        pending.setHeritageId(request.getHeritageId());
        pending.setNickname(request.getNickname() != null ? request.getNickname().trim() : "匿名用户");
        pending.setIdentity(request.getIdentity());
        pending.setContent(request.getContent().trim());
        pending.setDeviceId(deviceId);
        pending.setStatus(0);
        pending.setAiResult("待AI审核");
        pending.setAiFlagged(false);
        
        commentPendingMapper.insert(pending);
        
        result.put("success", true);
        result.put("message", "评论已提交，等待管理员审核");
        return result;
    }
    

    public List<CommentPending> getPendingComments() {
        return commentPendingMapper.selectByStatus(0);
    }
    

    public List<CommentPending> getAllPendingComments() {
        return commentPendingMapper.selectAll();
    }
    

    @Transactional
    public Map<String, Object> reviewComment(Long pendingId, Integer status, String reviewer, String rejectReason) {
        Map<String, Object> result = new HashMap<>();
        
        CommentPending pending = commentPendingMapper.selectById(pendingId);
        if (pending == null) {
            result.put("success", false);
            result.put("message", "评论不存在");
            return result;
        }
        
        if (status == 1) {
            // 审核通过
            Comment comment = new Comment();
            comment.setHeritageId(pending.getHeritageId());
            comment.setNickname(pending.getNickname());
            comment.setIdentity(pending.getIdentity());
            comment.setContent(pending.getContent());
            comment.setLikeCount(0);
            commentMapper.insert(comment);
            
            // 更新待审核状态
            commentPendingMapper.updateStatus(pendingId, 1, reviewer);
            
            result.put("success", true);
            result.put("message", "评论已通过审核并发布");
        } else if (status == 2) {
            
            commentPendingMapper.updateStatusWithReason(pendingId, 2, rejectReason, reviewer);
            result.put("success", true);
            result.put("message", "评论已被拒绝");
        } else {
            result.put("success", false);
            result.put("message", "无效的审核操作");
        }
        
        return result;
    }
    

    public int getPendingCount() {
        return commentPendingMapper.countPending();
    }
    

    public List<Comment> getComments(Long heritageId) {
        List<Comment> comments = commentMapper.selectByHeritageId(heritageId);
        return comments;
    }


    public List<Comment> getAllComments() {
        List<Comment> comments = commentMapper.selectAllWithHeritageInfo();
        return comments;
    }
    

    @Transactional
    public Map<String, Object> toggleLike(Long commentId, String deviceId) {
        Map<String, Object> result = new HashMap<>();
        
        
        int exists = commentLikeMapper.existsByCommentAndDevice(commentId, deviceId);
        
        if (exists > 0) {
            
            commentLikeMapper.deleteByCommentAndDevice(commentId, deviceId);
            jdbcTemplate.update("UPDATE comment SET like_count = GREATEST(like_count - 1, 0) WHERE id = ?", commentId);
            result.put("liked", false);
            result.put("message", "已取消点赞");
        } else {
            
            CommentLike like = new CommentLike();
            like.setCommentId(commentId);
            like.setDeviceId(deviceId);
            commentLikeMapper.insert(like);
            commentMapper.incrementLikeCount(commentId);
            result.put("liked", true);
            result.put("message", "点赞成功");
        }
        
        
        Comment comment = commentMapper.selectById(commentId);
        result.put("likeCount", comment != null ? comment.getLikeCount() : 0);
        
        return result;
    }
    

    @Transactional
    public boolean deleteComment(Long commentId) {
        return commentMapper.deleteById(commentId) > 0;
    }


    @Transactional
    public Map<String, Object> editComment(Long commentId, String content) {
        Map<String, Object> result = new HashMap<>();

        Comment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            result.put("success", false);
            result.put("message", "评论不存在");
            return result;
        }

        // 敏感词检测
        String violation = moderationService.moderateQuick(content);
        if (violation != null) {
            result.put("success", false);
            result.put("message", violation);
            return result;
        }

        // 更新内容
        commentMapper.updateContent(commentId, content.trim());

        result.put("success", true);
        result.put("message", "评论已修改");
        return result;
    }
}
