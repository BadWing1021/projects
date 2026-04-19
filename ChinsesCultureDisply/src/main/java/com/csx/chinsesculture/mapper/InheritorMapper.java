package com.csx.chinsesculture.mapper;

import com.csx.chinsesculture.entity.Inheritor;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface InheritorMapper {

    @Select("SELECT COUNT(*) FROM inheritor")
    int countAll();

    List<Inheritor> selectByHeritageId(@Param("heritageId") Integer heritageId);

    Inheritor selectById(@Param("id") Integer id);

    List<Inheritor> selectAll();

    List<Inheritor> selectByKeyword(@Param("keyword") String keyword);

    int insert(Inheritor inheritor);

    int update(Inheritor inheritor);

    int deleteById(@Param("id") Integer id);

    int deleteByHeritageId(@Param("heritageId") Integer heritageId);

    // 分页查询
    List<Inheritor> selectPage(@Param("offset") int offset, @Param("limit") int limit);

    // 条件分页查询
    List<Inheritor> selectPageByConditions(
        @Param("offset") int offset,
        @Param("limit") int limit,
        @Param("gender") String gender,
        @Param("category") String category,
        @Param("keyword") String keyword
    );

    // 条件统计总数
    int countByConditions(
        @Param("gender") String gender,
        @Param("category") String category,
        @Param("keyword") String keyword
    );
}