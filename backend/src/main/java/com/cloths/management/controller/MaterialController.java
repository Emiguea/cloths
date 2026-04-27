package com.cloths.management.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cloths.management.annotation.OperationLog;
import com.cloths.management.annotation.RequiresPermission;
import com.cloths.management.common.Result;
import com.cloths.management.common.UserContext;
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
    @RequiresPermission("material:query")
    @OperationLog(module = "物料管理", operationType = "QUERY", businessType = "Material")
    public Result<Page<Material>> pageMaterials(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String materialName,
            @RequestParam(required = false) String category) {
        Page<Material> page = materialService.pageMaterials(pageNum, pageSize, materialName, category);
        return Result.success(page);
    }
    
    @GetMapping("/list")
    @RequiresPermission("material:query")
    public Result<List<Material>> listMaterials(
            @RequestParam(required = false) String category) {
        List<Material> list = materialService.listByCategory(category);
        return Result.success(list);
    }
    
    @GetMapping("/{id}")
    @RequiresPermission("material:query")
    @OperationLog(module = "物料管理", operationType = "QUERY", businessType = "Material")
    public Result<Material> getById(@PathVariable Long id) {
        Material material = materialService.getById(id);
        return Result.success(material);
    }
    
    @PostMapping
    @RequiresPermission("material:create")
    @OperationLog(module = "物料管理", operationType = "CREATE", businessType = "Material")
    public Result<Boolean> save(@RequestBody Material material) {
        if (material.getMaterialName() != null) {
            UserContext.setBusinessName("物料编码: " + material.getMaterialCode() + ", 物料名称: " + material.getMaterialName());
        }
        boolean saved = materialService.save(material);
        return saved ? Result.success(saved) : Result.error("保存失败");
    }
    
    @PutMapping
    @RequiresPermission("material:update")
    @OperationLog(module = "物料管理", operationType = "UPDATE", businessType = "Material")
    public Result<Boolean> update(@RequestBody Material material) {
        if (material.getMaterialName() != null) {
            UserContext.setBusinessName("物料编码: " + material.getMaterialCode() + ", 物料名称: " + material.getMaterialName());
        }
        boolean updated = materialService.updateById(material);
        return updated ? Result.success(updated) : Result.error("更新失败");
    }
    
    @DeleteMapping("/{id}")
    @RequiresPermission("material:delete")
    @OperationLog(module = "物料管理", operationType = "DELETE", businessType = "Material")
    public Result<Boolean> delete(@PathVariable Long id) {
        Material material = materialService.getById(id);
        if (material != null) {
            UserContext.setBusinessName("物料编码: " + material.getMaterialCode() + ", 物料名称: " + material.getMaterialName());
        }
        boolean deleted = materialService.removeById(id);
        return deleted ? Result.success(deleted) : Result.error("删除失败");
    }
    
    @PostMapping("/batchDelete")
    @RequiresPermission("material:delete")
    @OperationLog(module = "物料管理", operationType = "DELETE", businessType = "Material")
    public Result<Boolean> batchDelete(@RequestBody List<Long> ids) {
        UserContext.setBusinessName("批量删除物料, 数量: " + ids.size() + " 个");
        boolean deleted = materialService.removeByIds(ids);
        return deleted ? Result.success(deleted) : Result.error("删除失败");
    }
}
