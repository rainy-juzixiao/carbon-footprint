package com.ruoyi.carbon.bid.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.carbon.bid.mapper.BidCommunityCategoryMapper;
import com.ruoyi.carbon.bid.domain.BidCommunityCategory;
import com.ruoyi.carbon.bid.service.IBidCommunityCategoryService;

/**
 * 社区分类Service业务层处理
 * 
 * @author ruoyi
 * @date 2026-12-13
 */
@Service
public class BidCommunityCategoryServiceImpl implements IBidCommunityCategoryService 
{
    @Autowired
    private BidCommunityCategoryMapper bidCommunityCategoryMapper;

    /**
     * 查询社区分类
     * 
     * @param id 社区分类ID
     * @return 社区分类
     */
    @Override
    public BidCommunityCategory selectBidCommunityCategoryById(Long id)
    {
        return bidCommunityCategoryMapper.selectBidCommunityCategoryById(id);
    }

    /**
     * 查询社区分类列表
     * 
     * @param bidCommunityCategory 社区分类
     * @return 社区分类
     */
    @Override
    public List<BidCommunityCategory> selectBidCommunityCategoryList(BidCommunityCategory bidCommunityCategory)
    {
        return bidCommunityCategoryMapper.selectBidCommunityCategoryList(bidCommunityCategory);
    }

    /**
     * 新增社区分类
     * 
     * @param bidCommunityCategory 社区分类
     * @return 结果
     */
    @Override
    public int insertBidCommunityCategory(BidCommunityCategory bidCommunityCategory)
    {
        bidCommunityCategory.setCreateTime(DateUtils.getNowDate());
        return bidCommunityCategoryMapper.insertBidCommunityCategory(bidCommunityCategory);
    }

    /**
     * 修改社区分类
     * 
     * @param bidCommunityCategory 社区分类
     * @return 结果
     */
    @Override
    public int updateBidCommunityCategory(BidCommunityCategory bidCommunityCategory)
    {
        bidCommunityCategory.setUpdateTime(DateUtils.getNowDate());
        return bidCommunityCategoryMapper.updateBidCommunityCategory(bidCommunityCategory);
    }

    /**
     * 批量删除社区分类
     * 
     * @param ids 需要删除的社区分类ID
     * @return 结果
     */
    @Override
    public int deleteBidCommunityCategoryByIds(Long[] ids)
    {
        return bidCommunityCategoryMapper.deleteBidCommunityCategoryByIds(ids);
    }

    /**
     * 删除社区分类信息
     * 
     * @param id 社区分类ID
     * @return 结果
     */
    @Override
    public int deleteBidCommunityCategoryById(Long id)
    {
        return bidCommunityCategoryMapper.deleteBidCommunityCategoryById(id);
    }
}
