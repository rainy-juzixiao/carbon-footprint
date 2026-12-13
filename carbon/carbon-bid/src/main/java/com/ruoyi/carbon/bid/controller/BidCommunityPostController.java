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
import com.ruoyi.carbon.bid.domain.BidCommunityPost;
import com.ruoyi.carbon.bid.service.IBidCommunityPostService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 社区投稿Controller
 * 
 * @author ruoyi
 * @date 2026-12-13
 */
@Api(tags = {"社区投稿"})
@RestController
@RequestMapping("/community/post")
public class BidCommunityPostController extends BaseController
{
    @Autowired
    private IBidCommunityPostService bidCommunityPostService;

    /**
     * 查询社区投稿列表
     */
    @GetMapping("/list")
    @ApiOperation("查询社区投稿列表")
    @DynamicResponseParameters(properties = {
	        @DynamicParameter(name = "total", value = "总记录数"),
            @DynamicParameter(name = "code", value = "状态码，200正确，其他错误"),
            @DynamicParameter(name = "rows", value = "返回业务数据（数组类型）", dataTypeClass = BidCommunityPost.class),
            @DynamicParameter(name = "msg", value = "返回消息内容")
    })
    public TableDataInfo list(BidCommunityPost bidCommunityPost)
    {
        startPage();
        List<BidCommunityPost> list = bidCommunityPostService.selectBidCommunityPostList(bidCommunityPost);
        return getDataTable(list);
    }

    /**
     * 导出社区投稿列表
     */
    @ApiOperation("导出社区投稿列表")
    @DynamicResponseParameters(properties = {
            @DynamicParameter(name = "code", value = "状态码，200正确，其他错误"),
            @DynamicParameter(name = "msg", value = "文件名")
    })
    @PreAuthorize("@ss.hasPermi('community:post:export')")
    @Log(title = "社区投稿", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(BidCommunityPost bidCommunityPost)
    {
        List<BidCommunityPost> list = bidCommunityPostService.selectBidCommunityPostList(bidCommunityPost);
        ExcelUtil<BidCommunityPost> util = new ExcelUtil<BidCommunityPost>(BidCommunityPost.class);
        return util.exportExcel(list, "post");
    }

    /**
     * 获取社区投稿详细信息
     */
    @ApiOperation("获取社区投稿详细信息")
    @DynamicResponseParameters(properties = {
            @DynamicParameter(name = "code", value = "状态码，200正确，其他错误"),
            @DynamicParameter(name = "data", value = "返回业务数据", dataTypeClass = BidCommunityPost.class),
            @DynamicParameter(name = "msg", value = "返回消息内容")
    })
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return AjaxResult.success(bidCommunityPostService.selectBidCommunityPostById(id));
    }

    /**
     * 新增社区投稿
     */
    @ApiOperation("新增社区投稿")
    @DynamicResponseParameters(properties = {
            @DynamicParameter(name = "code", value = "状态码，200正确，其他错误"),
            @DynamicParameter(name = "msg", value = "返回消息内容")
    })
    @PreAuthorize("@ss.hasPermi('community:post:add')")
    @Log(title = "社区投稿", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody BidCommunityPost bidCommunityPost)
    {
        return toAjax(bidCommunityPostService.insertBidCommunityPost(bidCommunityPost));
    }

    /**
     * 修改社区投稿
     */
    @ApiOperation("修改社区投稿")
    @DynamicResponseParameters(properties = {
            @DynamicParameter(name = "code", value = "状态码，200正确，其他错误"),
            @DynamicParameter(name = "msg", value = "返回消息内容")
    })
    @PreAuthorize("@ss.hasPermi('community:post:edit')")
    @Log(title = "社区投稿", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody BidCommunityPost bidCommunityPost)
    {
        return toAjax(bidCommunityPostService.updateBidCommunityPost(bidCommunityPost));
    }

    /**
     * 删除社区投稿
     */
    @ApiOperation("删除社区投稿")
    @DynamicResponseParameters(properties = {
            @DynamicParameter(name = "code", value = "状态码，200正确，其他错误"),
            @DynamicParameter(name = "msg", value = "返回消息内容")
    })
    @PreAuthorize("@ss.hasPermi('community:post:remove')")
    @Log(title = "社区投稿", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(bidCommunityPostService.deleteBidCommunityPostByIds(ids));
    }
}
