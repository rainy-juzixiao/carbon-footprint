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
import com.ruoyi.carbon.bid.domain.BidCommunityCategory;
import com.ruoyi.carbon.bid.service.IBidCommunityCategoryService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 社区分类Controller
 * 
 * @author ruoyi
 * @date 2026-12-13
 */
@Api(tags = {"社区分类"})
@RestController
@RequestMapping("/community/category")
public class BidCommunityCategoryController extends BaseController
{
    @Autowired
    private IBidCommunityCategoryService bidCommunityCategoryService;

    /**
     * 查询社区分类列表
     */
    @GetMapping("/list")
    @ApiOperation("查询社区分类列表")
    @DynamicResponseParameters(properties = {
	        @DynamicParameter(name = "total", value = "总记录数"),
            @DynamicParameter(name = "code", value = "状态码，200正确，其他错误"),
            @DynamicParameter(name = "rows", value = "返回业务数据（数组类型）", dataTypeClass = BidCommunityCategory.class),
            @DynamicParameter(name = "msg", value = "返回消息内容")
    })
    public TableDataInfo list(BidCommunityCategory bidCommunityCategory)
    {
        startPage();
        List<BidCommunityCategory> list = bidCommunityCategoryService.selectBidCommunityCategoryList(bidCommunityCategory);
        return getDataTable(list);
    }

    /**
     * 导出社区分类列表
     */
    @ApiOperation("导出社区分类列表")
    @DynamicResponseParameters(properties = {
            @DynamicParameter(name = "code", value = "状态码，200正确，其他错误"),
            @DynamicParameter(name = "msg", value = "文件名")
    })
    @PreAuthorize("@ss.hasPermi('community:category:export')")
    @Log(title = "社区分类", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(BidCommunityCategory bidCommunityCategory)
    {
        List<BidCommunityCategory> list = bidCommunityCategoryService.selectBidCommunityCategoryList(bidCommunityCategory);
        ExcelUtil<BidCommunityCategory> util = new ExcelUtil<BidCommunityCategory>(BidCommunityCategory.class);
        return util.exportExcel(list, "category");
    }

    /**
     * 获取社区分类详细信息
     */
    @ApiOperation("获取社区分类详细信息")
    @DynamicResponseParameters(properties = {
            @DynamicParameter(name = "code", value = "状态码，200正确，其他错误"),
            @DynamicParameter(name = "data", value = "返回业务数据", dataTypeClass = BidCommunityCategory.class),
            @DynamicParameter(name = "msg", value = "返回消息内容")
    })
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return AjaxResult.success(bidCommunityCategoryService.selectBidCommunityCategoryById(id));
    }

    /**
     * 新增社区分类
     */
    @ApiOperation("新增社区分类")
    @DynamicResponseParameters(properties = {
            @DynamicParameter(name = "code", value = "状态码，200正确，其他错误"),
            @DynamicParameter(name = "msg", value = "返回消息内容")
    })
    @PreAuthorize("@ss.hasPermi('community:category:add')")
    @Log(title = "社区分类", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody BidCommunityCategory bidCommunityCategory)
    {
        return toAjax(bidCommunityCategoryService.insertBidCommunityCategory(bidCommunityCategory));
    }

    /**
     * 修改社区分类
     */
    @ApiOperation("修改社区分类")
    @DynamicResponseParameters(properties = {
            @DynamicParameter(name = "code", value = "状态码，200正确，其他错误"),
            @DynamicParameter(name = "msg", value = "返回消息内容")
    })
    @PreAuthorize("@ss.hasPermi('community:category:edit')")
    @Log(title = "社区分类", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody BidCommunityCategory bidCommunityCategory)
    {
        return toAjax(bidCommunityCategoryService.updateBidCommunityCategory(bidCommunityCategory));
    }

    /**
     * 删除社区分类
     */
    @ApiOperation("删除社区分类")
    @DynamicResponseParameters(properties = {
            @DynamicParameter(name = "code", value = "状态码，200正确，其他错误"),
            @DynamicParameter(name = "msg", value = "返回消息内容")
    })
    @PreAuthorize("@ss.hasPermi('community:category:remove')")
    @Log(title = "社区分类", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(bidCommunityCategoryService.deleteBidCommunityCategoryByIds(ids));
    }
}
