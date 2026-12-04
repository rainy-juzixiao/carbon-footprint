package com.ruoyi.carbon.scm.domain;

import java.util.List;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 采购申请对象 scm_purchase_apply
 * 
 * @author ruoyi
 * @date 2022-06-29
 */
@ApiModel("采购申请")
public class ScmPurchaseApply extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 编号 */
    @ApiModelProperty("编号")
    private Long id;

    /** 申请单号 */
    @ApiModelProperty("申请单号")
    @Excel(name = "申请单号")
    private String applyNo;

    /** 采购计划id */
    @ApiModelProperty("采购计划id")
    private Long planId;

    /** 采购计划no */
    @ApiModelProperty("采购计划no")
    @Excel(name = "采购计划编号")
    private String planNo;

    /** 购买申请类型 */
    @ApiModelProperty("购买申请类型 1计划申请 2补货申请")
    @Excel(name = "购买申请类型")
    private String applyType;

    /** 补货id */
    @ApiModelProperty("补货id")
    private Long replenishId;

    /** 补货编号 */
    @ApiModelProperty("补货编号")
    @Excel(name = "补货编号")
    private String replenishNo;

    /** 申请人 */
    @ApiModelProperty("申请人")
    private String applyUser;

    /** 申请日期 */
    @ApiModelProperty(value="申请日期",example = "2021-09-10 10:20:40")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "申请日期", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date applyTime;

    /** 申请状态 */
    @ApiModelProperty("申请状态")
    @Excel(name = "申请状态", dictType = "apply_status")
    private String applyStatus;

    /** 审核人 */
    @ApiModelProperty("审核人")
    private String auditUser;

    /** 审核日期 */
    @ApiModelProperty(value="审核日期",example = "2021-09-10 10:20:40")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "审核日期", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date auditTime;

    /** 审核状态 */
    @ApiModelProperty("审核状态")
    @Excel(name = "审核状态", dictType = "audit_status")
    private String auditStatus;

    /** 审核意见 */
    @ApiModelProperty("审核意见")
    private String auditComment;

    /** 采购申请明细信息 */
	@ApiModelProperty(hidden = true)
    private List<ScmPurchaseApplyDetail> scmPurchaseApplyDetailList;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getApplyNo() {
        return applyNo;
    }

    public void setApplyNo(String applyNo) {
        this.applyNo = applyNo;
    }

    public Long getPlanId() {
        return planId;
    }

    public void setPlanId(Long planId) {
        this.planId = planId;
    }

    public String getPlanNo() {
        return planNo;
    }

    public void setPlanNo(String planNo) {
        this.planNo = planNo;
    }

    public String getApplyType() {
        return applyType;
    }

    public void setApplyType(String applyType) {
        this.applyType = applyType;
    }

    public Long getReplenishId() {
        return replenishId;
    }

    public void setReplenishId(Long replenishId) {
        this.replenishId = replenishId;
    }

    public String getReplenishNo() {
        return replenishNo;
    }

    public void setReplenishNo(String replenishNo) {
        this.replenishNo = replenishNo;
    }

    public String getApplyUser() {
        return applyUser;
    }

    public void setApplyUser(String applyUser) {
        this.applyUser = applyUser;
    }

    public Date getApplyTime() {
        return applyTime;
    }

    public void setApplyTime(Date applyTime) {
        this.applyTime = applyTime;
    }

    public String getApplyStatus() {
        return applyStatus;
    }

    public void setApplyStatus(String applyStatus) {
        this.applyStatus = applyStatus;
    }

    public String getAuditUser() {
        return auditUser;
    }

    public void setAuditUser(String auditUser) {
        this.auditUser = auditUser;
    }

    public Date getAuditTime() {
        return auditTime;
    }

    public void setAuditTime(Date auditTime) {
        this.auditTime = auditTime;
    }

    public String getAuditStatus() {
        return auditStatus;
    }

    public void setAuditStatus(String auditStatus) {
        this.auditStatus = auditStatus;
    }

    public String getAuditComment() {
        return auditComment;
    }

    public void setAuditComment(String auditComment) {
        this.auditComment = auditComment;
    }

    public List<ScmPurchaseApplyDetail> getScmPurchaseApplyDetailList() {
        return scmPurchaseApplyDetailList;
    }

    public void setScmPurchaseApplyDetailList(List<ScmPurchaseApplyDetail> scmPurchaseApplyDetailList) {
        this.scmPurchaseApplyDetailList = scmPurchaseApplyDetailList;
    }
}
