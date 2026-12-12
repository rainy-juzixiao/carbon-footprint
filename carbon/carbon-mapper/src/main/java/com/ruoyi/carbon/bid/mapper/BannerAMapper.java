package com.ruoyi.carbon.bid.mapper;

import java.util.List;
import com.ruoyi.carbon.bid.domain.BannerA;

/**
 * 招标轮播图Mapper接口
 * 
 * @author neuedu
 * @date 2026-12-12
 */
public interface BannerAMapper 
{
    /**
     * 查询招标轮播图
     * 
     * @param id 招标轮播图ID
     * @return 招标轮播图
     */
    public BannerA selectBannerAById(Long id);

    /**
     * 查询招标轮播图列表
     * 
     * @param bannerA 招标轮播图
     * @return 招标轮播图集合
     */
    public List<BannerA> selectBannerAList(BannerA bannerA);

    /**
     * 新增招标轮播图
     * 
     * @param bannerA 招标轮播图
     * @return 结果
     */
    public int insertBannerA(BannerA bannerA);

    /**
     * 修改招标轮播图
     * 
     * @param bannerA 招标轮播图
     * @return 结果
     */
    public int updateBannerA(BannerA bannerA);

    /**
     * 删除招标轮播图
     * 
     * @param id 招标轮播图ID
     * @return 结果
     */
    public int deleteBannerAById(Long id);

    /**
     * 批量删除招标轮播图
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    public int deleteBannerAByIds(Long[] ids);
}
