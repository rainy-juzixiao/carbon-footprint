package com.ruoyi.carbon.bid.domain;

import com.alibaba.fastjson.annotation.JSONField;
import com.alibaba.fastjson.serializer.ToStringSerializer;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.Date;
import java.util.List;

/**
 * 企业投标对象 bid_enterprise_bidding
 *
 * @author ruoyi
 * @date 2023-04-21
 */
@ApiModel("企业投标")
public class BidEnterpriseBidding extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @ApiModelProperty("主键")
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @JSONField(serializeUsing = ToStringSerializer.class)
    private Long id;

    /**
     * 企业主键
     */
    @ApiModelProperty("企业主键")
    @Excel(name = "企业主键")
    private Long enterpriseId;

    /**
     * 招标主键
     */
    @ApiModelProperty("招标主键")
    @Excel(name = "招标主键")
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @JSONField(serializeUsing = ToStringSerializer.class)
    private Long bidId;

    @ApiModelProperty("身份证图片 url")
    @Excel(name = "身份证图片 url")
    private String idCard;

    /**
     * 状态 待开标 0 资质审核 1 已过期 2 开标结果 3
     */
    @ApiModelProperty("状态 待开标 0 资质审核 1 已过期 2 开标结果 3")
    @Excel(name = "状态 待开标 0 资质审核 1 已过期 2 开标结果 3")
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @JSONField(serializeUsing = ToStringSerializer.class)
    private Integer status;

    /**
     * 投标企业
     */
    @ApiModelProperty(hidden = true)
    private BidEnterprise enterprise;

    /**
     *
     */
    @ApiModelProperty(value = "企业名称")
    private String enterpriseName;
    /**
     *
     */
    @ApiModelProperty(value = "投标标题")
    private String bidTitle;

    @ApiModelProperty(value = "投标结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date endDate;


    /**
     * 投标文件
     */
    @ApiModelProperty(hidden = true)
    private List<BidEnterpriseBidfile> filesList;

    public String getEnterpriseName() {
        if (enterprise != null) {
            return enterprise.getName();
        }
        return enterpriseName;
    }

    public void setEnterpriseName(String enterpriseName) {
        this.enterpriseName = enterpriseName;
    }

    public String getBidTitle() {
        return bidTitle;
    }

    public void setBidTitle(String bidTitle) {
        this.bidTitle = bidTitle;
    }

    public Date getEndDate() {
        return endDate;
    }

    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public void setEnterpriseId(Long enterpriseId) {
        this.enterpriseId = enterpriseId;
    }

    public Long getEnterpriseId() {
        return enterpriseId;
    }

    public void setBidId(Long bidId) {
        this.bidId = bidId;
    }

    public Long getBidId() {
        return bidId;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getStatus() {
        return status;
    }


    public BidEnterprise getEnterprise() {
        return enterprise;
    }

    public void setEnterprise(BidEnterprise enterprise) {
        this.enterprise = enterprise;
    }


    public List<BidEnterpriseBidfile> getFilesList() {
        return filesList;
    }

    public void setFilesList(List<BidEnterpriseBidfile> filesList) {
        this.filesList = filesList;
    }


    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("id", getId())
                .append("enterpriseId", getEnterpriseId())
                .append("bidId", getBidId())
                .append("createBy", getCreateBy())
                .append("createTime", getCreateTime())
                .append("updateBy", getUpdateBy())
                .append("updateTime", getUpdateTime())
                .append("remark", getRemark())
                .append("status", getStatus())
                .toString();
    }


    public String getIdCard() {
        return idCard;
    }

    public void setIdCard(String idCard) {
        this.idCard = idCard;
    }
}
