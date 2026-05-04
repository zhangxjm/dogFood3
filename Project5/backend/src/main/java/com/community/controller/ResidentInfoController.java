package com.community.controller;

import com.community.common.PageQuery;
import com.community.common.PageResult;
import com.community.common.Result;
import com.community.entity.ResidentInfo;
import com.community.service.ResidentInfoService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/resident")
@RequiredArgsConstructor
public class ResidentInfoController {

    private final ResidentInfoService residentInfoService;

    @GetMapping("/page")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<PageResult<ResidentInfo>> getPage(PageQuery query,
            @RequestParam(required = false) Long buildingId,
            @RequestParam(required = false) Integer status) {
        return Result.success(residentInfoService.getPage(query, buildingId, status));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<ResidentInfo> getById(@PathVariable Long id) {
        return Result.success(residentInfoService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> create(@RequestBody ResidentInfo residentInfo) {
        boolean success = residentInfoService.create(residentInfo);
        return success ? Result.success() : Result.error("创建失败");
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> update(@PathVariable Long id, @RequestBody ResidentInfo residentInfo) {
        residentInfo.setId(id);
        boolean success = residentInfoService.update(residentInfo);
        return success ? Result.success() : Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> delete(@PathVariable Long id) {
        boolean success = residentInfoService.deleteById(id);
        return success ? Result.success() : Result.error("删除失败");
    }

    @PutMapping("/{id}/move-out")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> moveOut(@PathVariable Long id) {
        boolean success = residentInfoService.moveOut(id);
        return success ? Result.success() : Result.error("操作失败");
    }
}
