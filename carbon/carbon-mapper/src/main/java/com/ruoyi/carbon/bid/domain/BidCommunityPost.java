package com.ruoyi.carbon.bid.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 社区投稿对象 bid_community_post
 * 
 * @author ruoyi
 * @date 2026-12-13
 */
@ApiModel("社区投稿")
public class BidCommunityPost extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键 */
    @ApiModelProperty("主键")
    private Long id;

    /** 标题 */
    @ApiModelProperty("标题")
    @Excel(name = "标题")
    private String bidTitle;

    /** 帖子内容 */
    @ApiModelProperty("帖子内容")
    private String bidContent;

    /** 发布时间 */
    @ApiModelProperty(value="发布时间",example = "2021-09-10")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date bidPublishDatetime;

    /** 简介 */
    @ApiModelProperty("简介")
    @Excel(name = "简介")
    private String summary;

    /** 作者 */
    @ApiModelProperty("作者")
    @Excel(name = "作者")
    private String author;

    /** 分类 */
    @ApiModelProperty("分类")
    @Excel(name = "分类")
    private Integer categoryId;

    /** 状态 */
    @ApiModelProperty("状态")
    @Excel(name = "状态")
    private Integer status;

    /** 浏览量 */
    @ApiModelProperty("浏览量")
    @Excel(name = "浏览量")
    private Long likeCount;

    /** 点赞量 */
    @ApiModelProperty("点赞量")
    @Excel(name = "点赞量")
    private Long viewCount;

    /** 排序 */
    @ApiModelProperty("排序")
    private Long sortOrder;

    /** 颜色配置 */
    @ApiModelProperty("颜色配置")
    private String color;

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
    public void setSummary(String summary) 
    {
        this.summary = summary;
    }

    public String getSummary() 
    {
        return summary;
    }
    public void setAuthor(String author) 
    {
        this.author = author;
    }

    public String getAuthor() 
    {
        return author;
    }
    public void setCategoryId(Integer categoryId) 
    {
        this.categoryId = categoryId;
    }

    public Integer getCategoryId() 
    {
        return categoryId;
    }
    public void setStatus(Integer status) 
    {
        this.status = status;
    }

    public Integer getStatus() 
    {
        return status;
    }
    public void setLikeCount(Long likeCount) 
    {
        this.likeCount = likeCount;
    }

    public Long getLikeCount() 
    {
        return likeCount;
    }
    public void setViewCount(Long viewCount) 
    {
        this.viewCount = viewCount;
    }

    public Long getViewCount() 
    {
        return viewCount;
    }
    public void setSortOrder(Long sortOrder) 
    {
        this.sortOrder = sortOrder;
    }

    public Long getSortOrder() 
    {
        return sortOrder;
    }
    public void setColor(String color) 
    {
        this.color = color;
    }

    public String getColor() 
    {
        return color;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("bidTitle", getBidTitle())
            .append("bidContent", getBidContent())
            .append("bidPublishDatetime", getBidPublishDatetime())
            .append("summary", getSummary())
            .append("author", getAuthor())
            .append("categoryId", getCategoryId())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .append("status", getStatus())
            .append("likeCount", getLikeCount())
            .append("viewCount", getViewCount())
            .append("sortOrder", getSortOrder())
            .append("color", getColor())
            .toString();
    }
}
