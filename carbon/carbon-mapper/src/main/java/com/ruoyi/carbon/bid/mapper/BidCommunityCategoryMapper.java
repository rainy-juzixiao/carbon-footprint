package com.ruoyi.carbon.bid.mapper;

import java.util.List;
import com.ruoyi.carbon.bid.domain.BidCommunityCategory;

/**
 * 社区分类Mapper接口
 * 
 * @author ruoyi
 * @date 2026-12-13
 */
public interface BidCommunityCategoryMapper 
{
    /**
     * 查询社区分类
     * 
     * @param id 社区分类ID
     * @return 社区分类
     */
    public BidCommunityCategory selectBidCommunityCategoryById(Long id);

    /**
     * 查询社区分类列表
     * 
     * @param bidCommunityCategory 社区分类
     * @return 社区分类集合
     */
    public List<BidCommunityCategory> selectBidCommunityCategoryList(BidCommunityCategory bidCommunityCategory);

    /**
     * 新增社区分类
     * 
     * @param bidCommunityCategory 社区分类
     * @return 结果
     */
    public int insertBidCommunityCategory(BidCommunityCategory bidCommunityCategory);

    /**
     * 修改社区分类
     * 
     * @param bidCommunityCategory 社区分类
     * @return 结果
     */
    public int updateBidCommunityCategory(BidCommunityCategory bidCommunityCategory);

    /**
     * 删除社区分类
     * 
     * @param id 社区分类ID
     * @return 结果
     */
    public int deleteBidCommunityCategoryById(Long id);

    /**
     * 批量删除社区分类
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    public int deleteBidCommunityCategoryByIds(Long[] ids);
}
