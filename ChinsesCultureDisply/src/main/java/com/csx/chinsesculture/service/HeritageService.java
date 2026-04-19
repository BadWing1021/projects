// HeritageService.java
package com.csx.chinsesculture.service;


import com.csx.chinsesculture.entity.HeritageItem;
import com.csx.chinsesculture.entity.Province;
import com.csx.chinsesculture.mapper.HeritageItemMapper;
import com.csx.chinsesculture.mapper.ProvinceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class HeritageService {

    private final ProvinceMapper provinceMapper;
    private final HeritageItemMapper heritageItemMapper;

    // 地图数据
    public List<Province> getMapData() {
        return provinceMapper.selectAllWithCount();
    }

    // 省份详情
    public Province getProvinceDetail(String code) {
        return provinceMapper.selectByCodeWithHeritage(code);
    }

    // 详情
    public HeritageItem getHeritageDetail(Integer id) {
        return heritageItemMapper.selectDetailById(id);
    }

    
    public List<HeritageItem> search(String keyword) {
        return heritageItemMapper.searchByKeyword(keyword);
    }

    // 省份非遗
    public List<HeritageItem> getProvinceAllHeritage(String code) {
        Province province = provinceMapper.selectByCode(code);
        if (province == null) {
            return List.of();
        }
        
        return heritageItemMapper.selectAllByProvinceId(province.getId());
    }

    // 随机国家级
    public List<HeritageItem> getRandomNationalHeritage() {
        return heritageItemMapper.selectRandomNationalLevel();
    }

    // 所有非遗
    public List<HeritageItem> getAllHeritage() {
        return heritageItemMapper.selectAll();
    }

    // 分页查询
    public Map<String, Object> getHeritagePage(int page, int pageSize, String level, String category, String keyword) {
        int offset = (page - 1) * pageSize;

        List<HeritageItem> list;
        int total;

        // 筛选条件
        boolean hasConditions = (level != null && !level.isEmpty()) ||
                               (category != null && !category.isEmpty()) ||
                               (keyword != null && !keyword.isEmpty());

        if (hasConditions) {
            list = heritageItemMapper.selectPageByConditions(offset, pageSize, level, category, keyword);
            total = heritageItemMapper.countByConditions(level, category, keyword);
        } else {
            list = heritageItemMapper.selectPage(offset, pageSize);
            total = heritageItemMapper.countAll();
        }

        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        result.put("page", page);
        result.put("pageSize", pageSize);
        result.put("totalPages", (int) Math.ceil((double) total / pageSize));

        return result;
    }

}
