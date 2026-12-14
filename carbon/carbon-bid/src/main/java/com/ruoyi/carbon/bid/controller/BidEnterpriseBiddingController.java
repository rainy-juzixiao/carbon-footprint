package com.ruoyi.carbon.bid.controller;

import com.github.xiaoymin.knife4j.annotations.DynamicParameter;
import com.github.xiaoymin.knife4j.annotations.DynamicResponseParameters;
import com.ruoyi.carbon.bid.domain.BidEnterpriseBidding;
import com.ruoyi.carbon.bid.domain.BidBidding;
import com.ruoyi.carbon.bid.service.IBidBiddingService;
import com.ruoyi.carbon.bid.service.IBidEnterpriseBiddingService;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 企业投标Controller
 *
 * @author ruoyi
 * @date 2023-04-21
 */
@Api(tags = {"招投标-企业投标"})
@RestController
@RequestMapping("/bid/enterprise/bidding")
public class BidEnterpriseBiddingController extends BaseController {
    @Autowired
    private IBidEnterpriseBiddingService bidEnterpriseBiddingService;

    @Autowired
    private IBidBiddingService bidBiddingService;

    /**
     * 查询企业投标列表
     */
    @GetMapping("/list")
    @ApiOperation("查询企业投标列表")
    @DynamicResponseParameters(name = "bidEnterpriseBiddingList", properties = {
            @DynamicParameter(name = "total", value = "总记录数"),
            @DynamicParameter(name = "code", value = "状态码，200正确，其他错误"),
            @DynamicParameter(name = "rows", value = "返回业务数据（数组类型）", dataTypeClass = BidEnterpriseBidding.class),
            @DynamicParameter(name = "msg", value = "返回消息内容")
    })
    public TableDataInfo list(BidEnterpriseBidding bidEnterpriseBidding) {
        startPage();
        List<BidEnterpriseBidding> list = bidEnterpriseBiddingService.selectBidEnterpriseBiddingList(bidEnterpriseBidding);
        list.forEach(item -> {
            BidBidding bidding = bidBiddingService.selectBidBiddingById(item.getBidId());
            if (bidding != null) {
                item.setBidTitle(bidding.getBidTitle());
                item.setEndDate(bidding.getEndDate());
            }
        });
        return getDataTable(list);
    }

    @GetMapping("/front/list")
    @ApiOperation("查询企业投标列表用户接口")
    @DynamicResponseParameters(name = "bidEnterpriseBiddingFrontList", properties = {
            @DynamicParameter(name = "total", value = "总记录数"),
            @DynamicParameter(name = "code", value = "状态码，200正确，其他错误"),
            @DynamicParameter(name = "rows", value = "返回业务数据（数组类型）", dataTypeClass = BidEnterpriseBidding.class),
            @DynamicParameter(name = "msg", value = "返回消息内容")
    })
    public TableDataInfo frontList(BidEnterpriseBidding bidEnterpriseBidding) {
        startPage();
        List<BidEnterpriseBidding> list = bidEnterpriseBiddingService.selectBidEnterpriseBiddingList(bidEnterpriseBidding);
        list.forEach(item -> {
            BidBidding bidding = bidBiddingService.selectBidBiddingById(item.getBidId());
            if (bidding != null) {
                item.setBidTitle(bidding.getBidTitle());
                item.setEndDate(bidding.getEndDate());
            }
        });
        return getDataTable(list);
    }

    /**
     * 导出企业投标列表
     */
    @ApiOperation("导出企业投标列表")
    @DynamicResponseParameters(properties = {
            @DynamicParameter(name = "code", value = "状态码，200正确，其他错误"),
            @DynamicParameter(name = "msg", value = "文件名")
    })
    @PreAuthorize("@ss.hasPermi('bid:enterprisebidding:export')")
    @Log(title = "企业投标", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(BidEnterpriseBidding bidEnterpriseBidding) {
        List<BidEnterpriseBidding> list = bidEnterpriseBiddingService.selectBidEnterpriseBiddingList(bidEnterpriseBidding);
        ExcelUtil<BidEnterpriseBidding> util = new ExcelUtil<BidEnterpriseBidding>(BidEnterpriseBidding.class);
        return util.exportExcel(list, "bidding");
    }

    /**
     * 获取企业投标详细信息
     */
    @ApiOperation("获取企业投标详细信息")
    @DynamicResponseParameters(name="bidEnterpriseBiddingGet", properties = {
            @DynamicParameter(name = "code", value = "状态码，200正确，其他错误"),
            @DynamicParameter(name = "data", value = "返回业务数据", dataTypeClass = BidEnterpriseBidding.class),
            @DynamicParameter(name = "msg", value = "返回消息内容")
    })
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(bidEnterpriseBiddingService.selectBidEnterpriseBiddingById(id));
    }


    @GetMapping(value = "/front/{id}")
    @ApiOperation("获取企业投标详细信息用户端接口")
    @DynamicResponseParameters(name="bidEnterpriseBiddingFrontGet",properties = {
            @DynamicParameter(name = "code", value = "状态码，200正确，其他错误"),
            @DynamicParameter(name = "data", value = "返回业务数据", dataTypeClass = BidEnterpriseBidding.class),
            @DynamicParameter(name = "msg", value = "返回消息内容")
    })
    public AjaxResult frontGetInfo(@PathVariable("id") Long id) {
        BidEnterpriseBidding bidding = bidEnterpriseBiddingService.selectBidEnterpriseBiddingById(id);
        BidBidding bid = bidBiddingService.selectBidBiddingById(bidding.getBidId());
        if (bid != null) {
            bidding.setBidTitle(bid.getBidTitle());
            bidding.setEndDate(bid.getEndDate());
        }
        return AjaxResult.success(bidding);
    }

    /**
     * 新增企业投标
     */
    @ApiOperation("新增企业投标")
    @DynamicResponseParameters(properties = {
            @DynamicParameter(name = "code", value = "状态码，200正确，其他错误"),
            @DynamicParameter(name = "msg", value = "返回消息内容")
    })
    @PreAuthorize("@ss.hasPermi('bid:enterprisebidding:add')")
    @Log(title = "企业投标", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody BidEnterpriseBidding bidEnterpriseBidding) {
        return toAjax(bidEnterpriseBiddingService.insertBidEnterpriseBidding(bidEnterpriseBidding));
    }

    @ApiOperation("新增企业投标")
    @DynamicResponseParameters(properties = {
            @DynamicParameter(name = "code", value = "状态码，200正确，其他错误"),
            @DynamicParameter(name = "msg", value = "返回消息内容")
    })
    @PostMapping("/front/add")
    public AjaxResult frontAdd(@RequestBody BidEnterpriseBidding bidEnterpriseBidding) {
        return toAjax(bidEnterpriseBiddingService.insertBidEnterpriseBidding(bidEnterpriseBidding));
    }

    /**
     * 修改企业投标
     */
    @ApiOperation("修改企业投标")
    @DynamicResponseParameters(properties = {
            @DynamicParameter(name = "code", value = "状态码，200正确，其他错误"),
            @DynamicParameter(name = "msg", value = "返回消息内容")
    })
    @PreAuthorize("@ss.hasPermi('bid:enterprisebidding:edit')")
    @Log(title = "企业投标", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody BidEnterpriseBidding bidEnterpriseBidding) {
        return toAjax(bidEnterpriseBiddingService.updateBidEnterpriseBidding(bidEnterpriseBidding));
    }


    @PostMapping("/front/edit")
    public AjaxResult frontEdit(@RequestBody BidEnterpriseBidding bidEnterpriseBidding) {
        return toAjax(bidEnterpriseBiddingService.updateBidEnterpriseBidding(bidEnterpriseBidding));
    }

    /**
     * 删除企业投标
     */
    @ApiOperation("删除企业投标")
    @DynamicResponseParameters(properties = {
            @DynamicParameter(name = "code", value = "状态码，200正确，其他错误"),
            @DynamicParameter(name = "msg", value = "返回消息内容")
    })
    @PreAuthorize("@ss.hasPermi('bid:enterprisebidding:remove')")
    @Log(title = "企业投标", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(bidEnterpriseBiddingService.deleteBidEnterpriseBiddingByIds(ids));
    }
}
