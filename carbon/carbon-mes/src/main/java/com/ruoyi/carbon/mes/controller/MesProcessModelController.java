package com.ruoyi.carbon.mes.controller;

import com.github.xiaoymin.knife4j.annotations.DynamicParameter;
import com.github.xiaoymin.knife4j.annotations.DynamicResponseParameters;
import com.ruoyi.carbon.mes.domain.MesProcessModel;
import com.ruoyi.carbon.mes.service.IMesProcessModelService;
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
 * 工艺建模Controller
 *
 * @author ruoyi
 * @date 2022-07-11
 */
@Api(tags = {"制造执行MES-工艺建模"})
@RestController
@RequestMapping("/mesModel/processModel")
public class MesProcessModelController extends BaseController {
    @Autowired
    private IMesProcessModelService mesProcessModelService;

    @Autowired
    private IWmsMaterialInfoService wmsMaterialInfoService;

    /**
     * 获取物料档案信息
     * @param model 工艺建模
     */
    public void getMaterialIInfo(MesProcessModel model) {
        WmsMaterialInfo materialInfo = wmsMaterialInfoService.selectWmsMaterialInfoById(model.getMaterialId());
        if (materialInfo != null) {
            model.setMaterialName(materialInfo.getName());
            model.setMaterialModel(materialInfo.getModel());
            model.setMaterialSpecification(materialInfo.getSpecification());
            model.setMaterialUnit(materialInfo.getUnit());
            model.setMaterialCode(materialInfo.getCode());
        }
    }

    /**
     * 查询工艺建模列表
     */
    @GetMapping("/list")
    @ApiOperation("查询工艺建模列表")
    @DynamicResponseParameters(name = "mesModelProcessModelList", properties = {
            @DynamicParameter(name = "total", value = "总记录数"),
            @DynamicParameter(name = "code", value = "状态码，200正确，其他错误"),
            @DynamicParameter(name = "rows", value = "返回业务数据（数组类型）", dataTypeClass = MesProcessModel.class),
            @DynamicParameter(name = "msg", value = "返回消息内容")
    })
    public TableDataInfo list(MesProcessModel mesProcessModel) {
        startPage();
        List<MesProcessModel> list = mesProcessModelService.selectMesProcessModelList(mesProcessModel);
        list.forEach(this::getMaterialIInfo);
        return getDataTable(list);
    }

    /**
     * 导出工艺建模列表
     */
    @ApiOperation("导出工艺建模列表")
    @DynamicResponseParameters(properties = {
            @DynamicParameter(name = "code", value = "状态码，200正确，其他错误"),
            @DynamicParameter(name = "msg", value = "文件名")
    })
    @PreAuthorize("@ss.hasPermi('mesModel:processModel:export')")
    @Log(title = "工艺建模", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(MesProcessModel mesProcessModel) {
        List<MesProcessModel> list = mesProcessModelService.selectMesProcessModelList(mesProcessModel);
        list.forEach(this::getMaterialIInfo);
        ExcelUtil<MesProcessModel> util = new ExcelUtil<MesProcessModel>(MesProcessModel.class);
        return util.exportExcel(list, "processModel");
    }

    /**
     * 获取工艺建模详细信息
     */
    @ApiOperation("获取工艺建模详细信息")
    @DynamicResponseParameters(name = "mesModelProcessModelGet", properties = {
            @DynamicParameter(name = "code", value = "状态码，200正确，其他错误"),
            @DynamicParameter(name = "data", value = "返回业务数据", dataTypeClass = MesProcessModel.class),
            @DynamicParameter(name = "msg", value = "返回消息内容")
    })
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        MesProcessModel model = mesProcessModelService.selectMesProcessModelById(id);
        getMaterialIInfo(model);
        return AjaxResult.success(model);
    }

    /**
     * 新增工艺建模
     */
    @ApiOperation("新增工艺建模")
    @DynamicResponseParameters(properties = {
            @DynamicParameter(name = "code", value = "状态码，200正确，其他错误"),
            @DynamicParameter(name = "msg", value = "返回消息内容")
    })
    @PreAuthorize("@ss.hasPermi('mesModel:processModel:add')")
    @Log(title = "工艺建模", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody MesProcessModel mesProcessModel) {
        return toAjax(mesProcessModelService.insertMesProcessModel(mesProcessModel));
    }

    /**
     * 修改工艺建模
     */
    @ApiOperation("修改工艺建模")
    @DynamicResponseParameters(properties = {
            @DynamicParameter(name = "code", value = "状态码，200正确，其他错误"),
            @DynamicParameter(name = "msg", value = "返回消息内容")
    })
    @PreAuthorize("@ss.hasPermi('mesModel:processModel:edit')")
    @Log(title = "工艺建模", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody MesProcessModel mesProcessModel) {
        return toAjax(mesProcessModelService.updateMesProcessModel(mesProcessModel));
    }

    /**
     * 删除工艺建模
     */
    @ApiOperation("删除工艺建模")
    @DynamicResponseParameters(properties = {
            @DynamicParameter(name = "code", value = "状态码，200正确，其他错误"),
            @DynamicParameter(name = "msg", value = "返回消息内容")
    })
    @PreAuthorize("@ss.hasPermi('mesModel:processModel:remove')")
    @Log(title = "工艺建模", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(mesProcessModelService.deleteMesProcessModelByIds(ids));
    }
}
