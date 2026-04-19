package com.csx.chinsesculture.service;

import com.csx.chinsesculture.entity.Inheritor;
import com.csx.chinsesculture.mapper.InheritorMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class InheritorService {

    private final InheritorMapper inheritorMapper;

    public List<Inheritor> getInheritorsByHeritageId(Integer heritageId) {
        return inheritorMapper.selectByHeritageId(heritageId);
    }

    public Inheritor getInheritorById(Integer id) {
        return inheritorMapper.selectById(id);
    }

    public List<Inheritor> getAllInheritors() {
        return inheritorMapper.selectAll();
    }

    public List<Inheritor> searchInheritors(String keyword) {
        return inheritorMapper.selectByKeyword(keyword);
    }

    public int addInheritor(Inheritor inheritor) {
        return inheritorMapper.insert(inheritor);
    }

    public int updateInheritor(Inheritor inheritor) {
        return inheritorMapper.update(inheritor);
    }

    public int deleteInheritor(Integer id) {
        return inheritorMapper.deleteById(id);
    }

    // 分页查询
    public Map<String, Object> getInheritorPage(int page, int pageSize, String gender, String category, String keyword) {
        int offset = (page - 1) * pageSize;

        List<Inheritor> list;
        int total;

        // 筛选条件
        boolean hasConditions = (gender != null && !gender.isEmpty()) ||
                               (category != null && !category.isEmpty()) ||
                               (keyword != null && !keyword.isEmpty());

        if (hasConditions) {
            list = inheritorMapper.selectPageByConditions(offset, pageSize, gender, category, keyword);
            total = inheritorMapper.countByConditions(gender, category, keyword);
        } else {
            list = inheritorMapper.selectPage(offset, pageSize);
            total = inheritorMapper.countAll();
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
