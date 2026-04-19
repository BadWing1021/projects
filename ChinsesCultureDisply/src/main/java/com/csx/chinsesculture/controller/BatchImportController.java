package com.csx.chinsesculture.controller;

import com.csx.chinsesculture.utils.Result;
import com.csx.chinsesculture.entity.Province;
import com.csx.chinsesculture.mapper.ProvinceMapper;
import com.csx.chinsesculture.service.BatchImportService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class BatchImportController {

    private final BatchImportService batchImportService;
    private final ProvinceMapper provinceMapper;

    @PostMapping("/heritage/batch")
    public Result<String> batchImportHeritage(@RequestBody List<Map<String, Object>> list) {
        int success = batchImportService.batchImport(list);
        return Result.success("成功导入 " + success + " 条数据");
    }

    @GetMapping("/provinces")
    public Result<List<Province>> getAllProvinces() {
        return Result.success(provinceMapper.selectAllWithCount());
    }
}
