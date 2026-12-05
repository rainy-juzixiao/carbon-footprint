package com.ruoyi.carbon.mes.controller;

import com.github.xiaoymin.knife4j.annotations.DynamicParameter;
import com.github.xiaoymin.knife4j.annotations.DynamicResponseParameters;
import com.ruoyi.carbon.mes.domain.MesProductModel;
import com.ruoyi.carbon.mes.domain.MesProductModelDetail;
import com.ruoyi.carbon.mes.service.IMesProductModelService;
import com.ruoyi.carbon.wms.domain.WmsMaterialInfo;
import com.ruoyi.carbon.wms.service.IWmsMaterialInfoService;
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
 * 产品建模Controller
 *
 * @author ruoyi
 * @date 2022-07-08
 */
@Api(tags = {"制造执行MES-产品建模"})
@RestController
@RequestMapping("/mesModel/productModel")
public class MesProductModelController extends BaseController {
    @Autowired
    private IMesProductModelService mesProductModelService;

    @Autowired
    private IWmsMaterialInfoService wmsMaterialInfoService;

    /**
     * 获取物料档案产品信息
     * @param model 工艺建模
     */
    public void getProductInfo(MesProductModel model) {
        WmsMaterialInfo productInfo = wmsMaterialInfoService.selectWmsMaterialInfoById(model.getProductId());
        if (productInfo != null) {
            model.setProductName(productInfo.getName());
            model.setProductModel(productInfo.getModel());
            model.setProductSpecification(productInfo.getSpecification());
            model.setProductUnit(productInfo.getUnit());
            model.setProductCode(productInfo.getCode());
        }
    }

    /**
     * 查询产品建模列表
     */
    @GetMapping("/list")
    @ApiOperation("查询产品建模列表")
    @DynamicResponseParameters(name = "mesModelProductModelList", properties = {
            @DynamicParameter(name = "total", value = "总记录数"),
            @DynamicParameter(name = "code", value = "状态码，200正确，其他错误"),
            @DynamicParameter(name = "rows", value = "返回业务数据（数组类型）", dataTypeClass = MesProductModel.class),
            @DynamicParameter(name = "msg", value = "返回消息内容")
    })
    public TableDataInfo list(MesProductModel mesProductModel) {
        startPage();
        List<MesProductModel> list = mesProductModelService.selectMesProductModelList(mesProductModel);
        list.forEach(this::getProductInfo);
        return getDataTable(list);
    }

    /**
     * 导出产品建模列表
     */
    @ApiOperation("导出产品建模列表")
    @DynamicResponseParameters(properties = {
            @DynamicParameter(name = "code", value = "状态码，200正确，其他错误"),
            @DynamicParameter(name = "msg", value = "文件名")
    })
    @PreAuthorize("@ss.hasPermi('mesModel:productModel:export')")
    @Log(title = "产品建模", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(MesProductModel mesProductModel) {
        List<MesProductModel> list = mesProductModelService.selectMesProductModelList(mesProductModel);
        ExcelUtil<MesProductModel> util = new ExcelUtil<MesProductModel>(MesProductModel.class);
        return util.exportExcel(list, "productModel");
    }

    /**
     * 获取产品建模详细信息
     */
    @ApiOperation("获取产品建模详细信息")
    @DynamicResponseParameters(name = "mesModelProductModelGet", properties = {
            @DynamicParameter(name = "code", value = "状态码，200正确，其他错误"),
            @DynamicParameter(name = "data", value = "返回业务数据", dataTypeClass = MesProductModel.class),
            @DynamicParameter(name = "msg", value = "返回消息内容")
    })
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        MesProductModel model = mesProductModelService.selectMesProductModelById(id);

        if (model != null) { // workaround: NullPointerException
            getProductInfo(model); // 获取物料信息
            List<MesProductModelDetail> detailList = model.getMesProductModelDetailList();
            detailList.forEach(detail -> {
                WmsMaterialInfo materialInfo = wmsMaterialInfoService.selectWmsMaterialInfoById(detail.getMaterialId());
                if (materialInfo!=null) {
                    detail.setMaterialCode(materialInfo.getCode());
                    detail.setMaterialModel(materialInfo.getModel());
                    detail.setMaterialName(materialInfo.getName());
                    detail.setMaterialSpecification(materialInfo.getSpecification());
                    detail.setMaterialUnit(materialInfo.getUnit());
                }
            });
        }

        return AjaxResult.success(model);
    }

    /**
     * 新增产品建模
     */
    @ApiOperation("新增产品建模")
    @DynamicResponseParameters(properties = {
            @DynamicParameter(name = "code", value = "状态码，200正确，其他错误"),
            @DynamicParameter(name = "msg", value = "返回消息内容")
    })
    @PreAuthorize("@ss.hasPermi('mesModel:productModel:add')")
    @Log(title = "产品建模", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody MesProductModel mesProductModel) {
        return toAjax(mesProductModelService.insertMesProductModel(mesProductModel));
    }

    /**
     * 修改产品建模
     */
    @ApiOperation("修改产品建模")
    @DynamicResponseParameters(properties = {
            @DynamicParameter(name = "code", value = "状态码，200正确，其他错误"),
            @DynamicParameter(name = "msg", value = "返回消息内容")
    })
    @PreAuthorize("@ss.hasPermi('mesModel:productModel:edit')")
    @Log(title = "产品建模", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody MesProductModel mesProductModel) {
        return toAjax(mesProductModelService.updateMesProductModel(mesProductModel));
    }

    /**
     * 删除产品建模
     */
    @ApiOperation("删除产品建模")
    @DynamicResponseParameters(properties = {
            @DynamicParameter(name = "code", value = "状态码，200正确，其他错误"),
            @DynamicParameter(name = "msg", value = "返回消息内容")
    })
    @PreAuthorize("@ss.hasPermi('mesModel:productModel:remove')")
    @Log(title = "产品建模", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(mesProductModelService.deleteMesProductModelByIds(ids));
    }
}
