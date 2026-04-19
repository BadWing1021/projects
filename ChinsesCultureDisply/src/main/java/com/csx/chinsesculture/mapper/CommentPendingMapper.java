package com.csx.chinsesculture.mapper;

import com.csx.chinsesculture.entity.CommentPending;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CommentPendingMapper {
    
    @Insert("INSERT INTO comment_pending (heritage_id, nickname, identity, content, device_id, ip_address, status, ai_result, ai_flagged, create_time) " +
            "VALUES (#{heritageId}, #{nickname}, #{identity}, #{content}, #{deviceId}, #{ipAddress}, #{status}, #{aiResult}, #{aiFlagged}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(CommentPending comment);
    
    @Select("SELECT cp.*, h.name as heritageName " +
            "FROM comment_pending cp " +
            "LEFT JOIN heritage_item h ON cp.heritage_id = h.id " +
            "WHERE cp.status = #{status} " +
            "ORDER BY cp.create_time DESC")
    List<CommentPending> selectByStatus(@Param("status") Integer status);
    
    @Select("SELECT cp.*, h.name as heritageName " +
            "FROM comment_pending cp " +
            "LEFT JOIN heritage_item h ON cp.heritage_id = h.id " +
            "ORDER BY cp.create_time DESC")
    List<CommentPending> selectAll();
    
    @Select("SELECT * FROM comment_pending WHERE id = #{id}")
    CommentPending selectById(@Param("id") Long id);
    
    @Update("UPDATE comment_pending SET status = #{status}, review_time = NOW(), reviewer = #{reviewer} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status, @Param("reviewer") String reviewer);
    
    @Update("UPDATE comment_pending SET status = #{status}, reject_reason = #{rejectReason}, review_time = NOW(), reviewer = #{reviewer} WHERE id = #{id}")
    int updateStatusWithReason(@Param("id") Long id, @Param("status") Integer status, @Param("rejectReason") String rejectReason, @Param("reviewer") String reviewer);
    
    @Delete("DELETE FROM comment_pending WHERE id = #{id}")
    int deleteById(@Param("id") Long id);
    
    @Select("SELECT COUNT(*) FROM comment_pending WHERE status = 0")
    int countPending();
}
