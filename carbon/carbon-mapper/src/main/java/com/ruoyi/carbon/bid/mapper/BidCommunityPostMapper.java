package com.ruoyi.carbon.bid.mapper;

import java.util.List;
import com.ruoyi.carbon.bid.domain.BidCommunityPost;

/**
 * 社区投稿Mapper接口
 * 
 * @author ruoyi
 * @date 2026-12-13
 */
public interface BidCommunityPostMapper 
{
    /**
     * 查询社区投稿
     * 
     * @param id 社区投稿ID
     * @return 社区投稿
     */
    public BidCommunityPost selectBidCommunityPostById(Long id);

    /**
     * 查询社区投稿列表
     * 
     * @param bidCommunityPost 社区投稿
     * @return 社区投稿集合
     */
    public List<BidCommunityPost> selectBidCommunityPostList(BidCommunityPost bidCommunityPost);

    /**
     * 新增社区投稿
     * 
     * @param bidCommunityPost 社区投稿
     * @return 结果
     */
    public int insertBidCommunityPost(BidCommunityPost bidCommunityPost);

    /**
     * 修改社区投稿
     * 
     * @param bidCommunityPost 社区投稿
     * @return 结果
     */
    public int updateBidCommunityPost(BidCommunityPost bidCommunityPost);

    /**
     * 删除社区投稿
     * 
     * @param id 社区投稿ID
     * @return 结果
     */
    public int deleteBidCommunityPostById(Long id);

    /**
     * 批量删除社区投稿
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    public int deleteBidCommunityPostByIds(Long[] ids);
}
