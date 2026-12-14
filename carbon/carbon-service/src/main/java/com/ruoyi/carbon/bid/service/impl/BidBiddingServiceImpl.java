package com.ruoyi.carbon.bid.service.impl;

import java.util.List;
import java.util.Objects;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.IdUtil;
import com.ruoyi.carbon.bid.domain.BidBiddingFiles;
import com.ruoyi.carbon.bid.domain.BidEnterpriseBidding;
import com.ruoyi.carbon.bid.service.IBidBiddingFilesService;
import com.ruoyi.carbon.bid.service.IBidEnterpriseBiddingService;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.carbon.bid.mapper.BidBiddingMapper;
import com.ruoyi.carbon.bid.domain.BidBidding;
import com.ruoyi.carbon.bid.service.IBidBiddingService;

/**
 * 招投标Service业务层处理
 * 
 * @author ruoyi
 * @date 2026-12-12
 */
@Service
public class BidBiddingServiceImpl implements IBidBiddingService 
{
    @Autowired
    private BidBiddingMapper bidBiddingMapper;

    @Autowired
    private IBidBiddingFilesService bidBiddingFilesService;

    @Autowired
    private IBidEnterpriseBiddingService enterpriseBiddingService;

    private static final int bidCategory = 2;

    /**
     * 查询最新招投标
     *
     * @return 招投标
     */
    public BidBidding selectNewestBidBidding(){
        return bidBiddingMapper.selectNewestBidBidding();
    }

    /**
     * 查询招投标
     * 
     * @param id 招投标ID
     * @return 招投标
     */
    @Override
    public BidBidding selectBidBiddingById(Long id)
    {
        BidBidding bidBidding = bidBiddingMapper.selectBidBiddingById(id);

        BidBiddingFiles query = new BidBiddingFiles();
        if (bidBidding != null) {
            query.setBidId(bidBidding.getId());
            List<BidBiddingFiles> filesList = bidBiddingFilesService.selectBidBiddingFilesList(query);
            bidBidding.setFilesList(filesList);
        }
        return bidBidding;
    }

    /**
     * 查询招投标列表
     * 
     * @param bidBidding 招投标
     * @return 招投标
     */
    @Override
    public List<BidBidding> selectBidBiddingList(BidBidding bidBidding)
    {
        return bidBiddingMapper.selectBidBiddingList(bidBidding);
    }

    /**
     * 查询可投标的列表
     * 
     * @param bidBidding 招投标
     * @return 招投标集合
     */
    @Override
    public List<BidBidding> selectNoSignUpBidBiddingList(BidBidding bidBidding)
    {
        return bidBiddingMapper.selectNoSignUpBidBiddingList(bidBidding);
    }

    /**
     * 新增招投标
     * 
     * @param bidBidding 招投标
     * @return 结果
     */
    @Override
    public int insertBidBidding(BidBidding bidBidding)
    {
        bidBidding.setCreateTime(DateUtils.getNowDate());

        bidBidding.setId(IdUtil.getSnowflake(1, 1).nextId());
        int result = bidBiddingMapper.insertBidBidding(bidBidding);
        saveFiles(bidBidding);
        return result;
    }

    /**
     * 修改招投标
     * 
     * @param bidBidding 招投标
     * @return 结果
     */
    @Override
    public int updateBidBidding(BidBidding bidBidding)
    {
        bidBidding.setUpdateTime(DateUtils.getNowDate());
        saveFiles(bidBidding);
        // 当更新的是当前标段类目且状态非空时，同步将该项目下所有企业投标的状态更新为与标段一致（若存在状态不一致的企业投标）
        if (bidBidding.getCategory() == bidCategory && bidBidding.getStatus() != null) {
            List<BidEnterpriseBidding> list = enterpriseBiddingService
                    .selectBidEnterpriseBiddingList(new BidEnterpriseBidding());
            if (list.stream().noneMatch(x -> Objects.equals(x.getStatus(), bidBidding.getStatus()))) {
                list.forEach(x -> {
                    x.setStatus(bidBidding.getStatus());
                    enterpriseBiddingService.updateBidEnterpriseBidding(x);
                });
            }
        }
        return bidBiddingMapper.updateBidBidding(bidBidding);
    }

    /**
     * 批量删除招投标
     * 
     * @param ids 需要删除的招投标ID
     * @return 结果
     */
    @Override
    public int deleteBidBiddingByIds(Long[] ids)
    {
        return bidBiddingMapper.deleteBidBiddingByIds(ids);
    }

    /**
     * 删除招投标信息
     * 
     * @param id 招投标ID
     * @return 结果
     */
    @Override
    public int deleteBidBiddingById(Long id)
    {
        return bidBiddingMapper.deleteBidBiddingById(id);
    }

    /**
     * 保存文件
     */
    public void saveFiles(BidBidding bidBidding) {
        bidBiddingFilesService.deleteBidBiddingFilesByPId(bidBidding.getId());
        if (CollectionUtil.isNotEmpty(bidBidding.getFilesList())) {
            bidBidding.getFilesList().forEach(item -> {
                item.setId(IdUtil.getSnowflake(1, 1).nextId());
                item.setCreateTime(DateUtils.getNowDate());
                item.setBidId(bidBidding.getId());
                bidBiddingFilesService.insertBidBiddingFiles(item);
            });
        }
    }
}
