// HeritageController.java
package com.csx.chinsesculture.controller;


import com.csx.chinsesculture.entity.HeritageItem;
import com.csx.chinsesculture.entity.Province;
import com.csx.chinsesculture.service.HeritageService;
import com.csx.chinsesculture.utils.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/heritage")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class HeritageController {

    private final HeritageService heritageService;


    @GetMapping("/map")
    public Result<List<Province>> getMapData() {
        return Result.success(heritageService.getMapData());
    }


    @GetMapping("/province/{code}")
    public Result<Province> getProvinceDetail(@PathVariable String code) {
        Province province = heritageService.getProvinceDetail(code);
        if (province == null) {
            return Result.error("省份不存在");
        }
        return Result.success(province);
    }

    @GetMapping("/province/{code}/all")
    public Result<List<HeritageItem>> getProvinceAllHeritage(@PathVariable String code) {
        List<HeritageItem> list = heritageService.getProvinceAllHeritage(code);
        return Result.success(list);
    }



    @GetMapping("/detail/{id}")
    public Result<HeritageItem> getHeritageDetail(@PathVariable Integer id) {
        HeritageItem detail = heritageService.getHeritageDetail(id);
        if (detail == null) {
            return Result.error("非遗项目不存在");
        }
        return Result.success(detail);
    }


    @GetMapping("/search")
    public Result<List<HeritageItem>> search(@RequestParam String keyword) {
        return Result.success(heritageService.search(keyword));
    }


    @GetMapping("/all")
    public Result<List<HeritageItem>> getAllHeritage() {
        return Result.success(heritageService.getAllHeritage());
    }


    @GetMapping("/random")
    public Result<List<HeritageItem>> getRandomNationalHeritage() {
        return Result.success(heritageService.getRandomNationalHeritage());
    }


    @GetMapping("/page")
    public Result<Map<String, Object>> getHeritagePage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "12") int pageSize,
            @RequestParam(required = false) String level,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword) {
        return Result.success(heritageService.getHeritagePage(page, pageSize, level, category, keyword));
    }
}
