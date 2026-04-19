// StatisticsController.java
package com.csx.chinsesculture.controller;

import com.csx.chinsesculture.mapper.HeritageItemMapper;
import com.csx.chinsesculture.mapper.InheritorMapper;
import com.csx.chinsesculture.mapper.ProvinceMapper;
import com.csx.chinsesculture.utils.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/statistics")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class StatisticsController {

    private final HeritageItemMapper heritageItemMapper;
    private final InheritorMapper inheritorMapper;
    private final ProvinceMapper provinceMapper;

    /**
     * 获取首页统计数据
     */
    @GetMapping("/overview")
    public Result<Map<String, Object>> getOverview() {
        Map<String, Object> stats = new HashMap<>();

        // 国家级非遗项目数量
        stats.put("nationalHeritage", heritageItemMapper.countByNationalLevel());

        // 国家级传承人数量
        stats.put("nationalInheritors", inheritorMapper.countAll());

        // 省级行政区数量（固定34个）
        stats.put("provinces", 34);

        // 非遗类别数量
        stats.put("categories", heritageItemMapper.countDistinctCategories());

        return Result.success(stats);
    }
}
