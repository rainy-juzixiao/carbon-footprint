package com.ruoyi.carbon.mes.controller;

import com.github.xiaoymin.knife4j.annotations.DynamicParameter;
import com.github.xiaoymin.knife4j.annotations.DynamicResponseParameters;
import com.ruoyi.carbon.mes.domain.*;
import com.ruoyi.carbon.mes.service.IMesProductJobService;
import com.ruoyi.carbon.mes.service.IMesProductPlanService;
import com.ruoyi.carbon.mes.service.IMesProductScheduleService;
import com.ruoyi.carbon.wms.domain.WmsMaterialInfo;
import com.ruoyi.carbon.wms.service.IWmsMaterialInfoService;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 作业装配Controller
 *
 * @author ruoyi
 * @date 2022-07-15
 */
@Api(tags = {"制造执行MES-作业装配"})
@RestController
@RequestMapping("/mesProduct/productJob")
public class MesProductJobController extends BaseController {
    @Autowired
    private IMesProductJobService mesProductJobService;
    @Autowired
    private IMesProductPlanService mesProductPlanService;
    @Autowired
    private IMesProductScheduleService mesProductScheduleService;
    @Autowired
    private IWmsMaterialInfoService wmsMaterialInfoService;

    /**
     * 查询作业装配列表
     */
    @GetMapping("/list")
    @ApiOperation("查询作业装配列表")
    @DynamicResponseParameters(name = "mesProductProductJobList", properties = {@DynamicParameter(name = "total", value = "总记录数"),
            @DynamicParameter(name = "code", value = "状态码，200正确，其他错误"),
            @DynamicParameter(name = "rows", value = "返回业务数据（数组类型）", dataTypeClass = MesProductJob.class),
            @DynamicParameter(name = "msg", value = "返回消息内容")})
    public TableDataInfo list(MesProductJob mesProductJob) {
        startPage();
        List<MesProductJob> list = mesProductJobService.selectMesProductJobList(mesProductJob);
        list.forEach(job -> {
            MesProductPlan plan = mesProductPlanService.selectMesProductPlanById(job.getPlanId());
            if (plan != null) {
                job.setPlanNo(plan.getSerialNo());
            }
            MesProductSchedule schedule = mesProductScheduleService.selectMesProductScheduleById(job.getScheduleId());
            if (schedule != null) {
                job.setScheduleNo(schedule.getSerialNo());
            }
            WmsMaterialInfo productInfo = wmsMaterialInfoService.selectWmsMaterialInfoById(job.getProductId());
            if (productInfo != null) {
                job.setProductName(productInfo.getName());
                job.setMaterialModel(productInfo.getUnit());
                job.setMaterialSpecification(productInfo.getSpecification());
                job.setMaterialCode(productInfo.getCode());
                job.setMaterialUnit(productInfo.getUnit());
            }
        });
        return getDataTable(list);
    }

    /**
     * 导出作业装配列表
     */
    @ApiOperation("导出作业装配列表")
    @DynamicResponseParameters(properties = {@DynamicParameter(name = "code", value = "状态码，200正确，其他错误"),
            @DynamicParameter(name = "msg", value = "文件名")})
    @PreAuthorize("@ss.hasPermi('mesProduct:productJob:export')")
    @Log(title = "作业装配", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(MesProductJob mesProductJob) {
        List<MesProductJob> list = mesProductJobService.selectMesProductJobList(mesProductJob);
        list.stream().forEach(job -> {
            MesProductPlan plan = mesProductPlanService.selectMesProductPlanById(job.getPlanId());
            if (plan != null) {
                job.setPlanNo(plan.getSerialNo());
            }
            MesProductSchedule schedule = mesProductScheduleService.selectMesProductScheduleById(job.getScheduleId());
            if (schedule != null) {
                job.setScheduleNo(schedule.getSerialNo());
            }
        });
        ExcelUtil<MesProductJob> util = new ExcelUtil<MesProductJob>(MesProductJob.class);
        return util.exportExcel(list, "productJob");
    }

    /**
     * 获取作业装配详细信息
     */
    @ApiOperation("获取作业装配详细信息")
    @DynamicResponseParameters(name = "mesProductProductJobGet", properties = {@DynamicParameter(name = "code", value = "状态码，200正确，其他错误"),
            @DynamicParameter(name = "data", value = "返回业务数据", dataTypeClass = MesProductJob.class),
            @DynamicParameter(name = "msg", value = "返回消息内容")})
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        MesProductJob job = mesProductJobService.selectMesProductJobById(id);

        // 获取生产计划
        MesProductPlan plan = mesProductPlanService.selectMesProductPlanById(job.getPlanId());
        if (plan != null) {
            job.setPlanNo(plan.getSerialNo());
        }

        // 获取排产信息
        MesProductSchedule schedule = mesProductScheduleService.selectMesProductScheduleById(job.getScheduleId());
        if (schedule!=null) {
            job.setRequireQuantity(schedule.getRequireQuantity());
            job.setFinishQuantity(schedule.getProductQuantity());
            job.setScheduleNo(schedule.getSerialNo());
        }

        // 获取产品信息
        WmsMaterialInfo productInfo = wmsMaterialInfoService.selectWmsMaterialInfoById(job.getProductId());
        if (productInfo != null) {
            job.setProductName(productInfo.getName());
            job.setMaterialModel(productInfo.getUnit());
            job.setMaterialSpecification(productInfo.getSpecification());
            job.setMaterialCode(productInfo.getCode());
            job.setMaterialUnit(productInfo.getUnit());
        }

        List<MesProductJobMaterial> detailList = job.getMesProductJobMaterialList();
        detailList.forEach(detail -> {
            // 获取物料信息
            WmsMaterialInfo materialInfo = wmsMaterialInfoService.selectWmsMaterialInfoById(detail.getMaterialId());
            if (materialInfo != null) {
                detail.setMaterialName(materialInfo.getName());
                detail.setMaterialModel(materialInfo.getModel());
                detail.setMaterialSpecification(materialInfo.getSpecification());
                detail.setMaterialCode(materialInfo.getCode());
                detail.setMaterialUnit(materialInfo.getUnit());
            }
        });

        return AjaxResult.success(job);
    }

    /**
     * 新增作业装配
     */
    @ApiOperation("新增作业装配")
    @DynamicResponseParameters(properties = {@DynamicParameter(name = "code", value = "状态码，200正确，其他错误"),
            @DynamicParameter(name = "msg", value = "返回消息内容")})
    @PreAuthorize("@ss.hasPermi('mesProduct:productJob:add')")
    @Log(title = "作业装配", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody MesProductJob mesProductJob) {
        // 校验排产明细物料是否充足
        MesProductSchedule schedule = mesProductScheduleService
                .selectMesProductScheduleById(mesProductJob.getScheduleId());
        if (schedule!=null) {
            List<MesProductScheduleMaterial> smList = schedule.getMesProductScheduleMaterialList();
            List<MesProductJobMaterial> pmList = mesProductJob.getMesProductJobMaterialList();
            StringBuilder error = new StringBuilder();
            for (MesProductJobMaterial pm : pmList) {
                smList.stream().filter(sm -> {
                    if (sm.getMaterialId().longValue() == pm.getMaterialId().longValue()) {
                        double left = sm.getLeftQuantity() == null ? 0 : sm.getLeftQuantity();
                        if (left < pm.getUsageQuantity()) {
                            return true;
                        }
                    }
                    return false;
                }).findAny().ifPresent(sm -> {
                    error.append("物料[" + pm.getMaterialName() + "]剩余数量[" + sm.getLeftQuantity() + "]已不足，不能生产<br/>");
                });
            }
            String msg = error.toString();
            if (StringUtils.isNotBlank(msg)) {
                return AjaxResult.error(msg);
            }
        }
        return toAjax(mesProductJobService.insertMesProductJob(mesProductJob));
    }

    /**
     * 修改作业装配
     */
    @ApiOperation("修改作业装配")
    @DynamicResponseParameters(properties = {@DynamicParameter(name = "code", value = "状态码，200正确，其他错误"),
            @DynamicParameter(name = "msg", value = "返回消息内容")})
    @PreAuthorize("@ss.hasPermi('mesProduct:productJob:edit')")
    @Log(title = "作业装配", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody MesProductJob mesProductJob) {
        return toAjax(mesProductJobService.updateMesProductJob(mesProductJob));
    }

    /**
     * 修改作业装配状态
     */
    @ApiOperation("修改作业装配状态")
    @DynamicResponseParameters(properties = {@DynamicParameter(name = "code", value = "状态码，200正确，其他错误"),
            @DynamicParameter(name = "msg", value = "返回消息内容")})
    @PreAuthorize("@ss.hasPermi('mesProduct:productJob:edit')")
    @Log(title = "作业装配", businessType = BusinessType.UPDATE)
    @PutMapping("/change/status")
    public AjaxResult changeStatus(@RequestBody MesProductJob mesProductJob) {
        String status = mesProductJob.getStatus();
        //执行生产校验物料是否充足
        if ("1".equals(status)) {
            MesProductJob job = mesProductJobService.selectMesProductJobById(mesProductJob.getId());
            MesProductSchedule schedule = mesProductScheduleService
                    .selectMesProductScheduleById(job.getScheduleId());
            if(schedule!=null) {
                List<MesProductScheduleMaterial> smList = schedule.getMesProductScheduleMaterialList();
                List<MesProductJobMaterial> pmList = job.getMesProductJobMaterialList();
                StringBuilder error = new StringBuilder();
                for (MesProductJobMaterial pm : pmList) {
                    smList.stream().filter(sm -> {
                        if (sm.getMaterialId().longValue() == pm.getMaterialId().longValue()) {
                            double left = sm.getLeftQuantity() == null ? 0 : sm.getLeftQuantity().doubleValue();
                            if (left < pm.getUsageQuantity().doubleValue()) {
                                return true;
                            }
                        }
                        return false;
                    }).findAny().ifPresent(sm -> {
                        error.append("物料[" + pm.getMaterialName() + "]剩余数量[" + sm.getLeftQuantity() + "]已不足，不能生产<br/>");
                    });
                }
                String msg = error.toString();
                if (StringUtils.isNotBlank(msg)) {
                    return AjaxResult.error(msg);
                }
            }
        }
        return toAjax(mesProductJobService.updateProductJobStatus(mesProductJob));
    }

    /**
     * 删除作业装配
     */
    @ApiOperation("删除作业装配")
    @DynamicResponseParameters(properties = {@DynamicParameter(name = "code", value = "状态码，200正确，其他错误"),
            @DynamicParameter(name = "msg", value = "返回消息内容")})
    @PreAuthorize("@ss.hasPermi('mesProduct:productJob:remove')")
    @Log(title = "作业装配", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(mesProductJobService.deleteMesProductJobByIds(ids));
    }
}
