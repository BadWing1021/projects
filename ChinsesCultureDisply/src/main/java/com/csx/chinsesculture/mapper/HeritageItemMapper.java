// HeritageItemMapper.java
package com.csx.chinsesculture.mapper;

import com.csx.chinsesculture.entity.HeritageItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface HeritageItemMapper {
    
    List<HeritageItem> selectAll();

    @Select("SELECT COUNT(*) FROM heritage_item WHERE level = '国家级'")
    int countByNationalLevel();

    @Select("SELECT COUNT(DISTINCT category) FROM heritage_item")
    int countDistinctCategories();

    List<HeritageItem> selectRandomNationalLevel();
    
    HeritageItem selectDetailById(Integer id);
    
    List<HeritageItem> searchByKeyword(String keyword);
    
    List<HeritageItem> selectAllByProvinceId(Integer provinceId);
    
    HeritageItem selectByName(String name);
    
    int insert(HeritageItem item);
    
    int updateById(HeritageItem item);
    
    int deleteById(Integer id);

    // 分页查询
    List<HeritageItem> selectPage(@Param("offset") int offset, @Param("limit") int limit);

    // 条件分页查询
    List<HeritageItem> selectPageByConditions(
        @Param("offset") int offset,
        @Param("limit") int limit,
        @Param("level") String level,
        @Param("category") String category,
        @Param("keyword") String keyword
    );

    // 统计总数
    int countAll();

    // 条件统计总数
    int countByConditions(
        @Param("level") String level,
        @Param("category") String category,
        @Param("keyword") String keyword
    );
}
