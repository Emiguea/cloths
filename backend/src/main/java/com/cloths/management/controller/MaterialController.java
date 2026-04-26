package com.cloths.management.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cloths.management.common.Result;
import com.cloths.management.entity.Material;
import com.cloths.management.service.MaterialService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/materials")
public class MaterialController {
    
    @Autowired
    private MaterialService materialService;
    
    @GetMapping("/page")
    public Result<Page<Material>> pageMaterials(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String materialName,
            @RequestParam(required = false) String category) {
        Page<Material> page = materialService.pageMaterials(pageNum, pageSize, materialName, category);
        return Result.success(page);
    }
    
    @GetMapping("/list")
    public Result<List<Material>> listMaterials(
            @RequestParam(required = false) String category) {
        List<Material> list = materialService.listByCategory(category);
        return Result.success(list);
    }
    
    @GetMapping("/{id}")
    public Result<Material> getById(@PathVariable Long id) {
        Material material = materialService.getById(id);
        return Result.success(material);
    }
    
    @PostMapping
    public Result<Boolean> save(@RequestBody Material material) {
        boolean saved = materialService.save(material);
        return saved ? Result.success(saved) : Result.error("保存失败");
    }
    
    @PutMapping
    public Result<Boolean> update(@RequestBody Material material) {
        boolean updated = materialService.updateById(material);
        return updated ? Result.success(updated) : Result.error("更新失败");
    }
    
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean deleted = materialService.removeById(id);
        return deleted ? Result.success(deleted) : Result.error("删除失败");
    }
    
    @PostMapping("/batchDelete")
    public Result<Boolean> batchDelete(@RequestBody List<Long> ids) {
        boolean deleted = materialService.removeByIds(ids);
        return deleted ? Result.success(deleted) : Result.error("删除失败");
    }
}
