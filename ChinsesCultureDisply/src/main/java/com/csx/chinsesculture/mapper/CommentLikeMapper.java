package com.csx.chinsesculture.mapper;

import com.csx.chinsesculture.entity.CommentLike;
import org.apache.ibatis.annotations.*;

@Mapper
public interface CommentLikeMapper {
    
    @Insert("INSERT INTO comment_like (comment_id, device_id) VALUES (#{commentId}, #{deviceId})")
    int insert(CommentLike commentLike);
    
    @Select("SELECT COUNT(*) FROM comment_like WHERE comment_id = #{commentId} AND device_id = #{deviceId}")
    int existsByCommentAndDevice(@Param("commentId") Long commentId, @Param("deviceId") String deviceId);
    
    @Delete("DELETE FROM comment_like WHERE comment_id = #{commentId} AND device_id = #{deviceId}")
    int deleteByCommentAndDevice(@Param("commentId") Long commentId, @Param("deviceId") String deviceId);
}
