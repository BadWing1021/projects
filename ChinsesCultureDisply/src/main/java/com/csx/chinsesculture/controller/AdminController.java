package com.csx.chinsesculture.controller;

import com.csx.chinsesculture.entity.Comment;
import com.csx.chinsesculture.entity.CommentPending;
import com.csx.chinsesculture.entity.HeritageItem;
import com.csx.chinsesculture.entity.Inheritor;
import com.csx.chinsesculture.mapper.HeritageItemMapper;
import com.csx.chinsesculture.mapper.InheritorMapper;
import com.csx.chinsesculture.service.CommentService;
import com.csx.chinsesculture.utils.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AdminController {

    private final HeritageItemMapper heritageItemMapper;
    private final InheritorMapper inheritorMapper;
    private final CommentService commentService;
    
// 非遗列表
    @GetMapping("/heritage/list")
    public Result<Map<String, Object>> getHeritageList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword) {

        List<HeritageItem> list;
        if (keyword != null && !keyword.isEmpty()) {
            list = heritageItemMapper.searchByKeyword(keyword);
        } else {
            list = heritageItemMapper.selectAll();
        }

        
        int total = list.size();
        int start = (page - 1) * pageSize;
        int end = Math.min(start + pageSize, total);
        List<HeritageItem> pageData = list.subList(start, end);

        Map<String, Object> data = new HashMap<>();
        data.put("list", pageData);
        data.put("total", total);
        data.put("page", page);
        data.put("pageSize", pageSize);

        return Result.success(data);
    }
    
// 详情
    @GetMapping("/heritage/{id}")
    public Result<HeritageItem> getHeritageById(@PathVariable Integer id) {
        HeritageItem item = heritageItemMapper.selectDetailById(id);
        if (item == null) {
            return Result.error("非遗项目不存在");
        }
        return Result.success(item);
    }
    
// 更新
    @PutMapping("/heritage/update")
    public Result<String> updateHeritage(@RequestBody HeritageItem item) {
        try {
            heritageItemMapper.updateById(item);
            return Result.success("更新成功");
        } catch (Exception e) {
            return Result.error("更新失败: " + e.getMessage());
        }
    }
    
// 删除
    @DeleteMapping("/heritage/{id}")
    public Result<String> deleteHeritage(@PathVariable Integer id) {
        try {
            
            inheritorMapper.deleteByHeritageId(id);
        // 删除
            heritageItemMapper.deleteById(id);
            return Result.success("删除成功");
        } catch (Exception e) {
            return Result.error("删除失败: " + e.getMessage());
        }
    }

// 传承人列表
    @GetMapping("/inheritor/list")
    public Result<Map<String, Object>> getInheritorList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword) {

        List<Inheritor> list;
        if (keyword != null && !keyword.isEmpty()) {
            list = inheritorMapper.selectByKeyword(keyword);
        } else {
            list = inheritorMapper.selectAll();
        }

        
        int total = list.size();
        int start = (page - 1) * pageSize;
        int end = Math.min(start + pageSize, total);
        List<Inheritor> pageData = list.subList(start, end);

        Map<String, Object> data = new HashMap<>();
        data.put("list", pageData);
        data.put("total", total);
        data.put("page", page);
        data.put("pageSize", pageSize);

        return Result.success(data);
    }

// 详情
    @GetMapping("/inheritor/{id}")
    public Result<Inheritor> getInheritorById(@PathVariable Integer id) {
        Inheritor inheritor = inheritorMapper.selectById(id);
        if (inheritor == null) {
            return Result.error("传承人不存在");
        }
        return Result.success(inheritor);
    }

// 更新
    @PutMapping("/inheritor/update")
    public Result<String> updateInheritor(@RequestBody Inheritor inheritor) {
        try {
            inheritorMapper.update(inheritor);
            return Result.success("更新成功");
        } catch (Exception e) {
            return Result.error("更新失败: " + e.getMessage());
        }
    }

// 删除
    @DeleteMapping("/inheritor/{id}")
    public Result<String> deleteInheritor(@PathVariable Integer id) {
        try {
            inheritorMapper.deleteById(id);
            return Result.success("删除成功");
        } catch (Exception e) {
            return Result.error("删除失败: " + e.getMessage());
        }
    }
    

    
// 待审核数量
    @GetMapping("/comment/pending/count")
    public Result<Integer> getPendingCount() {
        return Result.success(commentService.getPendingCount());
    }
    
// 待审核列表
    @GetMapping("/comment/pending/list")
    public Result<List<CommentPending>> getPendingComments() {
        return Result.success(commentService.getPendingComments());
    }
    
    // 获取所有待审核评论（含已审核的）
    @GetMapping("/comment/all")
    public Result<List<CommentPending>> getAllPendingComments() {
        return Result.success(commentService.getAllPendingComments());
    }
    
    // 审核评论
    @PostMapping("/comment/review")
    public Result<Map<String, Object>> reviewComment(@RequestBody Map<String, Object> params) {
        Long pendingId = Long.valueOf(params.get("pendingId").toString());
        Integer status = Integer.valueOf(params.get("status").toString());
        String reviewer = (String) params.get("reviewer");
        String rejectReason = (String) params.get("rejectReason");
        
        Map<String, Object> result = commentService.reviewComment(pendingId, status, reviewer, rejectReason);

        if ((Boolean) result.get("success")) {
            return Result.success(result);
        } else {
            return Result.error((String) result.get("message"));
        }
    }

// 审核

// 已发布评论
    @GetMapping("/comment/published/list")
    public Result<List<Comment>> getPublishedComments() {
        return Result.success(commentService.getAllComments());
    }

// 删除
    @DeleteMapping("/comment/published/{id}")
    public Result<String> deletePublishedComment(@PathVariable Long id) {
        boolean success = commentService.deleteComment(id);
        if (success) {
            return Result.success("删除成功");
        } else {
            return Result.error("删除失败");
        }
    }

// 编辑
    @PutMapping("/comment/published/{id}")
    public Result<Map<String, Object>> editPublishedComment(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        String content = (String) params.get("content");

        Map<String, Object> result = commentService.editComment(id, content);

        if ((Boolean) result.get("success")) {
            return Result.success(result);
        } else {
            return Result.error((String) result.get("message"));
        }
    }
}
