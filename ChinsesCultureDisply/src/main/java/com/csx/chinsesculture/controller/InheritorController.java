package com.csx.chinsesculture.controller;

import com.csx.chinsesculture.entity.Inheritor;
import com.csx.chinsesculture.service.InheritorService;
import com.csx.chinsesculture.utils.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/inheritor")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class InheritorController {

    private final InheritorService inheritorService;

    @GetMapping("/heritage/{heritageId}")
    public Result<List<Inheritor>> getInheritorsByHeritageId(@PathVariable Integer heritageId) {
        List<Inheritor> list = inheritorService.getInheritorsByHeritageId(heritageId);
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<Inheritor> getInheritorById(@PathVariable Integer id) {
        Inheritor inheritor = inheritorService.getInheritorById(id);
        if (inheritor == null) {
            return Result.error("传承人不存在");
        }
        return Result.success(inheritor);
    }

    @GetMapping("/all")
    public Result<List<Inheritor>> getAllInheritors() {
        List<Inheritor> list = inheritorService.getAllInheritors();
        return Result.success(list);
    }

    @GetMapping("/search")
    public Result<List<Inheritor>> searchInheritors(@RequestParam String keyword) {
        List<Inheritor> list = inheritorService.searchInheritors(keyword);
        return Result.success(list);
    }

    @PostMapping
    public Result<String> addInheritor(@RequestBody Inheritor inheritor) {
        int result = inheritorService.addInheritor(inheritor);
        if (result > 0) {
            return Result.success("添加成功");
        }
        return Result.error("添加失败");
    }

    @PutMapping
    public Result<String> updateInheritor(@RequestBody Inheritor inheritor) {
        if (inheritor.getId() == null) {
            return Result.error("传承人ID不能为空");
        }
        int result = inheritorService.updateInheritor(inheritor);
        if (result > 0) {
            return Result.success("更新成功");
        }
        return Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<String> deleteInheritor(@PathVariable Integer id) {
        int result = inheritorService.deleteInheritor(id);
        if (result > 0) {
            return Result.success("删除成功");
        }
        return Result.error("删除失败");
    }

    /**
     * 分页查询传承人
     */
    @GetMapping("/page")
    public Result<Map<String, Object>> getInheritorPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "12") int pageSize,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword) {
        return Result.success(inheritorService.getInheritorPage(page, pageSize, gender, category, keyword));
    }
}
