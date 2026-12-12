package com.ruoyi.carbon.bid.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.carbon.bid.mapper.BannerAMapper;
import com.ruoyi.carbon.bid.domain.BannerA;
import com.ruoyi.carbon.bid.service.IBannerAService;

/**
 * 招标轮播图Service业务层处理
 * 
 * @author neuedu
 * @date 2026-12-12
 */
@Service
public class BannerAServiceImpl implements IBannerAService 
{
    @Autowired
    private BannerAMapper bannerAMapper;

    /**
     * 查询招标轮播图
     * 
     * @param id 招标轮播图ID
     * @return 招标轮播图
     */
    @Override
    public BannerA selectBannerAById(Long id)
    {
        return bannerAMapper.selectBannerAById(id);
    }

    /**
     * 查询招标轮播图列表
     * 
     * @param bannerA 招标轮播图
     * @return 招标轮播图
     */
    @Override
    public List<BannerA> selectBannerAList(BannerA bannerA)
    {
        return bannerAMapper.selectBannerAList(bannerA);
    }

    /**
     * 新增招标轮播图
     * 
     * @param bannerA 招标轮播图
     * @return 结果
     */
    @Override
    public int insertBannerA(BannerA bannerA)
    {
        return bannerAMapper.insertBannerA(bannerA);
    }

    /**
     * 修改招标轮播图
     * 
     * @param bannerA 招标轮播图
     * @return 结果
     */
    @Override
    public int updateBannerA(BannerA bannerA)
    {
        return bannerAMapper.updateBannerA(bannerA);
    }

    /**
     * 批量删除招标轮播图
     * 
     * @param ids 需要删除的招标轮播图ID
     * @return 结果
     */
    @Override
    public int deleteBannerAByIds(Long[] ids)
    {
        return bannerAMapper.deleteBannerAByIds(ids);
    }

    /**
     * 删除招标轮播图信息
     * 
     * @param id 招标轮播图ID
     * @return 结果
     */
    @Override
    public int deleteBannerAById(Long id)
    {
        return bannerAMapper.deleteBannerAById(id);
    }
}
