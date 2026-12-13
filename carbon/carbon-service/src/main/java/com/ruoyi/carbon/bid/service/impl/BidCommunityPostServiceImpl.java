package com.ruoyi.carbon.bid.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.carbon.bid.mapper.BidCommunityPostMapper;
import com.ruoyi.carbon.bid.domain.BidCommunityPost;
import com.ruoyi.carbon.bid.service.IBidCommunityPostService;

/**
 * 社区投稿Service业务层处理
 * 
 * @author ruoyi
 * @date 2026-12-13
 */
@Service
public class BidCommunityPostServiceImpl implements IBidCommunityPostService 
{
    @Autowired
    private BidCommunityPostMapper bidCommunityPostMapper;

    /**
     * 查询社区投稿
     * 
     * @param id 社区投稿ID
     * @return 社区投稿
     */
    @Override
    public BidCommunityPost selectBidCommunityPostById(Long id)
    {
        return bidCommunityPostMapper.selectBidCommunityPostById(id);
    }

    /**
     * 查询社区投稿列表
     * 
     * @param bidCommunityPost 社区投稿
     * @return 社区投稿
     */
    @Override
    public List<BidCommunityPost> selectBidCommunityPostList(BidCommunityPost bidCommunityPost)
    {
        return bidCommunityPostMapper.selectBidCommunityPostList(bidCommunityPost);
    }

    /**
     * 新增社区投稿
     * 
     * @param bidCommunityPost 社区投稿
     * @return 结果
     */
    @Override
    public int insertBidCommunityPost(BidCommunityPost bidCommunityPost)
    {
        bidCommunityPost.setCreateTime(DateUtils.getNowDate());
        return bidCommunityPostMapper.insertBidCommunityPost(bidCommunityPost);
    }

    /**
     * 修改社区投稿
     * 
     * @param bidCommunityPost 社区投稿
     * @return 结果
     */
    @Override
    public int updateBidCommunityPost(BidCommunityPost bidCommunityPost)
    {
        bidCommunityPost.setUpdateTime(DateUtils.getNowDate());
        return bidCommunityPostMapper.updateBidCommunityPost(bidCommunityPost);
    }

    /**
     * 批量删除社区投稿
     * 
     * @param ids 需要删除的社区投稿ID
     * @return 结果
     */
    @Override
    public int deleteBidCommunityPostByIds(Long[] ids)
    {
        return bidCommunityPostMapper.deleteBidCommunityPostByIds(ids);
    }

    /**
     * 删除社区投稿信息
     * 
     * @param id 社区投稿ID
     * @return 结果
     */
    @Override
    public int deleteBidCommunityPostById(Long id)
    {
        return bidCommunityPostMapper.deleteBidCommunityPostById(id);
    }
}
