// ProvinceMapper.java
package com.csx.chinsesculture.mapper;

import com.csx.chinsesculture.entity.Province;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface ProvinceMapper {
    
    List<Province> selectAll();
    
    Province selectByCode(String code);
    
    Province selectByCodeWithHeritage(String code);
    
    List<Province> selectAllWithCount();
    
    Province selectByName(String name);
}
