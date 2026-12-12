package com.ruoyi.carbon.bid.controller;

import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.github.xiaoymin.knife4j.annotations.DynamicParameter;
import com.github.xiaoymin.knife4j.annotations.DynamicResponseParameters;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.carbon.bid.domain.BannerA;
import com.ruoyi.carbon.bid.service.IBannerAService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 招标轮播图Controller
 * 
 * @author neuedu
 * @date 2026-12-12
 */
@Api(tags = {"招标轮播图"})
@RestController
@RequestMapping("/bid/banner")
public class BannerAController extends BaseController
{
    @Autowired
    private IBannerAService bannerAService;

    /**
     * 查询招标轮播图列表
     */
    @GetMapping("/list")
    @ApiOperation("查询招标轮播图列表")
    @DynamicResponseParameters(properties = {
	        @DynamicParameter(name = "total", value = "总记录数"),
            @DynamicParameter(name = "code", value = "状态码，200正确，其他错误"),
            @DynamicParameter(name = "rows", value = "返回业务数据（数组类型）", dataTypeClass = BannerA.class),
            @DynamicParameter(name = "msg", value = "返回消息内容")
    })
    public TableDataInfo list(BannerA bannerA)
    {
        startPage();
        List<BannerA> list = bannerAService.selectBannerAList(bannerA);
        return getDataTable(list);
    }

    /**
     * 导出招标轮播图列表
     */
    @ApiOperation("导出招标轮播图列表")
    @DynamicResponseParameters(properties = {
            @DynamicParameter(name = "code", value = "状态码，200正确，其他错误"),
            @DynamicParameter(name = "msg", value = "文件名")
    })
    @PreAuthorize("@ss.hasPermi('bid:banner:export')")
    @Log(title = "招标轮播图", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(BannerA bannerA)
    {
        List<BannerA> list = bannerAService.selectBannerAList(bannerA);
        ExcelUtil<BannerA> util = new ExcelUtil<BannerA>(BannerA.class);
        return util.exportExcel(list, "banner");
    }

    /**
     * 获取招标轮播图详细信息
     */
    @ApiOperation("获取招标轮播图详细信息")
    @DynamicResponseParameters(properties = {
            @DynamicParameter(name = "code", value = "状态码，200正确，其他错误"),
            @DynamicParameter(name = "data", value = "返回业务数据", dataTypeClass = BannerA.class),
            @DynamicParameter(name = "msg", value = "返回消息内容")
    })
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return AjaxResult.success(bannerAService.selectBannerAById(id));
    }

    /**
     * 新增招标轮播图
     */
    @ApiOperation("新增招标轮播图")
    @DynamicResponseParameters(properties = {
            @DynamicParameter(name = "code", value = "状态码，200正确，其他错误"),
            @DynamicParameter(name = "msg", value = "返回消息内容")
    })
    @PreAuthorize("@ss.hasPermi('bid:banner:add')")
    @Log(title = "招标轮播图", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody BannerA bannerA)
    {
        return toAjax(bannerAService.insertBannerA(bannerA));
    }

    /**
     * 修改招标轮播图
     */
    @ApiOperation("修改招标轮播图")
    @DynamicResponseParameters(properties = {
            @DynamicParameter(name = "code", value = "状态码，200正确，其他错误"),
            @DynamicParameter(name = "msg", value = "返回消息内容")
    })
    @PreAuthorize("@ss.hasPermi('bid:banner:edit')")
    @Log(title = "招标轮播图", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody BannerA bannerA)
    {
        return toAjax(bannerAService.updateBannerA(bannerA));
    }

    /**
     * 删除招标轮播图
     */
    @ApiOperation("删除招标轮播图")
    @DynamicResponseParameters(properties = {
            @DynamicParameter(name = "code", value = "状态码，200正确，其他错误"),
            @DynamicParameter(name = "msg", value = "返回消息内容")
    })
    @PreAuthorize("@ss.hasPermi('bid:banner:remove')")
    @Log(title = "招标轮播图", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(bannerAService.deleteBannerAByIds(ids));
    }
}
