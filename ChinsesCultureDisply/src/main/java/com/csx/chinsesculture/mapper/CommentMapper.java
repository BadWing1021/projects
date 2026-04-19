package com.csx.chinsesculture.mapper;

import com.csx.chinsesculture.entity.Comment;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CommentMapper {
    
    @Insert("INSERT INTO comment (heritage_id, nickname, identity, content) VALUES (#{heritageId}, #{nickname}, #{identity}, #{content})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Comment comment);
    
    @Select("SELECT * FROM comment WHERE heritage_id = #{heritageId} ORDER BY create_time DESC")
    List<Comment> selectByHeritageId(@Param("heritageId") Long heritageId);

    @Select("SELECT c.*, h.name as heritageName, h.level as heritageLevel, h.category as heritageCategory, h.cover_image as heritageCover " +
            "FROM comment c " +
            "LEFT JOIN heritage_item h ON c.heritage_id = h.id " +
            "ORDER BY c.create_time DESC")
    List<Comment> selectAllWithHeritageInfo();

    @Select("SELECT * FROM comment WHERE id = #{id}")
    Comment selectById(@Param("id") Long id);
    
    @Update("UPDATE comment SET like_count = like_count + 1 WHERE id = #{id}")
    int incrementLikeCount(@Param("id") Long id);
    
    @Delete("DELETE FROM comment WHERE id = #{id}")
    int deleteById(@Param("id") Long id);

    @Update("UPDATE comment SET content = #{content} WHERE id = #{id}")
    int updateContent(@Param("id") Long id, @Param("content") String content);
}
