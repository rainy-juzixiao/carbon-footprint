package com.ruoyi.carbon.bid.domain;

import java.util.Date;
import java.util.List;

import com.alibaba.fastjson.annotation.JSONField;
import com.alibaba.fastjson.serializer.ToStringSerializer;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 招投标对象 bid_bidding
 * 
 * @author ruoyi
 * @date 2026-12-12
 */
@ApiModel("招投标")
public class BidBidding extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键 */
    @ApiModelProperty("主键")
    @Excel(name = "主键")
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @JSONField(serializeUsing = ToStringSerializer.class)
    private Long id;

    /** 招投标标题 */
    @ApiModelProperty("招投标标题")
    @Excel(name = "招投标标题")
    private String bidTitle;

    /** 招投标内容 */
    @ApiModelProperty("招投标内容")
    @Excel(name = "招投标内容")
    private String bidContent;

    /** 发布时间 */
    @ApiModelProperty(value="发布时间",example = "2021-09-10")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "发布时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date bidPublishDatetime;

    /** 发布者 */
    @ApiModelProperty("发布者")
    @Excel(name = "发布者")
    private String bidPublisher;

    /** 发布分类 */
    @ApiModelProperty("发布分类")
    @Excel(name = "发布分类")
    private Integer category;

    /** 开始时间 */
    @ApiModelProperty(value="开始时间",example = "2021-09-10")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "开始时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date beginDate;

    /** 结束时间 */
    @ApiModelProperty(value="结束时间",example = "2021-09-10")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "结束时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date endDate;

    /** 状态 */
    @ApiModelProperty("状态")
    @Excel(name = "状态")
    private Integer status;

    /** $column.columnComment */
    @ApiModelProperty("状态")
    @Excel(name = "状态")
    private Long viewCount;

    @ApiModelProperty("上传文件")
    private List<BidBiddingFiles> filesList;

    public void setId(Long id) 
    {
        this.id = id;
    }

    public Long getId() 
    {
        return id;
    }
    public void setBidTitle(String bidTitle) 
    {
        this.bidTitle = bidTitle;
    }

    public String getBidTitle() 
    {
        return bidTitle;
    }
    public void setBidContent(String bidContent) 
    {
        this.bidContent = bidContent;
    }

    public String getBidContent() 
    {
        return bidContent;
    }
    public void setBidPublishDatetime(Date bidPublishDatetime) 
    {
        this.bidPublishDatetime = bidPublishDatetime;
    }

    public Date getBidPublishDatetime() 
    {
        return bidPublishDatetime;
    }
    public void setBidPublisher(String bidPublisher) 
    {
        this.bidPublisher = bidPublisher;
    }

    public String getBidPublisher() 
    {
        return bidPublisher;
    }
    public void setCategory(Integer category) 
    {
        this.category = category;
    }

    public Integer getCategory() 
    {
        return category;
    }
    public void setBeginDate(Date beginDate) 
    {
        this.beginDate = beginDate;
    }

    public Date getBeginDate() 
    {
        return beginDate;
    }
    public void setEndDate(Date endDate) 
    {
        this.endDate = endDate;
    }

    public Date getEndDate() 
    {
        return endDate;
    }
    public void setStatus(Integer status) 
    {
        this.status = status;
    }

    public Integer getStatus() 
    {
        return status;
    }
    public void setViewCount(Long viewCount) 
    {
        this.viewCount = viewCount;
    }

    public Long getViewCount() 
    {
        return viewCount;
    }

    public List<BidBiddingFiles> getFilesList() {
        return filesList;
    }

    public void setFilesList(List<BidBiddingFiles> filesList) {
        this.filesList = filesList;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("bidTitle", getBidTitle())
            .append("bidContent", getBidContent())
            .append("bidPublishDatetime", getBidPublishDatetime())
            .append("bidPublisher", getBidPublisher())
            .append("category", getCategory())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .append("beginDate", getBeginDate())
            .append("endDate", getEndDate())
            .append("status", getStatus())
            .append("viewCount", getViewCount())
            .toString();
    }
}
