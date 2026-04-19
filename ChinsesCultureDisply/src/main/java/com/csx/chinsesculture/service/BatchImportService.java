package com.csx.chinsesculture.service;
import com.csx.chinsesculture.entity.HeritageItem;
import com.csx.chinsesculture.entity.Inheritor;
import com.csx.chinsesculture.entity.Province;
import com.csx.chinsesculture.mapper.HeritageItemMapper;
import com.csx.chinsesculture.mapper.InheritorMapper;
import com.csx.chinsesculture.mapper.ProvinceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class BatchImportService {

    private final HeritageItemMapper heritageItemMapper;
    private final ProvinceMapper provinceMapper;
    private final InheritorMapper inheritorMapper;

    @Transactional
    public int batchImport(List<Map<String, Object>> list) {
        int count = 0;
        for (Map<String, Object> map : list) {
            String provinceName = (String) map.get("provinceName");
            Province province = provinceMapper.selectByName(provinceName);

            if (province == null) {
                throw new RuntimeException("省份不存在: " + provinceName);
            }

            HeritageItem item = new HeritageItem();
            item.setProvinceId(province.getId());
            item.setName((String) map.get("name"));
            item.setCategory((String) map.get("category"));
            item.setLevel((String) map.get("level"));
            item.setDeclarationArea((String) map.get("declarationArea"));
            item.setDescription((String) map.get("description"));
            item.setCoverImage((String) map.getOrDefault("coverImage", ""));
            item.setGallery("[]");

            heritageItemMapper.insert(item);
            count++;
        }
        return count;
    }

    @Transactional
    public int batchImportInheritors(List<Map<String, Object>> list) {
        int count = 0;
        for (Map<String, Object> map : list) {
            String projectName = (String) map.get("projectName");
            HeritageItem heritageItem = heritageItemMapper.selectByName(projectName);

            if (heritageItem == null) {
                throw new RuntimeException("非遗项目不存在: " + projectName);
            }

            Inheritor inheritor = new Inheritor();
            inheritor.setHeritageId(heritageItem.getId());
            inheritor.setName((String) map.get("name"));
            inheritor.setGender((String) map.get("gender"));
            inheritor.setNation((String) map.get("nation"));
            inheritor.setCategory((String) map.get("category"));
            inheritor.setProjectCode((String) map.get("projectCode"));
            inheritor.setProjectName(projectName);
            inheritor.setPublishTime((String) map.get("publishTime"));
            inheritor.setDeclarationArea((String) map.get("declarationArea"));
            inheritor.setDeclarationUnit((String) map.get("declarationUnit"));
            inheritor.setDescription((String) map.get("description"));
            inheritor.setPhotoUrl("");

            inheritorMapper.insert(inheritor);
            count++;
        }
        return count;
    }
}
