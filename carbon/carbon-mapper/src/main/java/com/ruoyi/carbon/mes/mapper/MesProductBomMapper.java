package com.ruoyi.carbon.mes.mapper;

import java.util.List;
import com.ruoyi.carbon.mes.domain.MesProductBom;
import com.ruoyi.carbon.mes.domain.MesProductBomDetail;

/**
 * 产品BOM单Mapper接口
 * 
 * @author ruoyi
 * @date 2026-12-04
 */
public interface MesProductBomMapper 
{
    /**
     * 查询产品BOM单
     * 
     * @param id 产品BOM单ID
     * @return 产品BOM单
     */
    public MesProductBom selectMesProductBomById(Long id);

    /**
     * 查询产品BOM单列表
     * 
     * @param mesProductBom 产品BOM单
     * @return 产品BOM单集合
     */
    public List<MesProductBom> selectMesProductBomList(MesProductBom mesProductBom);

    /**
     * 新增产品BOM单
     * 
     * @param mesProductBom 产品BOM单
     * @return 结果
     */
    public int insertMesProductBom(MesProductBom mesProductBom);

    /**
     * 修改产品BOM单
     * 
     * @param mesProductBom 产品BOM单
     * @return 结果
     */
    public int updateMesProductBom(MesProductBom mesProductBom);

    /**
     * 删除产品BOM单
     * 
     * @param id 产品BOM单ID
     * @return 结果
     */
    public int deleteMesProductBomById(Long id);

    /**
     * 批量删除产品BOM单
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    public int deleteMesProductBomByIds(Long[] ids);

    /**
     * 批量删除BOM单明细
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    public int deleteMesProductBomDetailByBomIds(Long[] ids);
    
    /**
     * 批量新增BOM单明细
     * 
     * @param mesProductBomDetailList BOM单明细列表
     * @return 结果
     */
    public int batchMesProductBomDetail(List<MesProductBomDetail> mesProductBomDetailList);
    

    /**
     * 通过产品BOM单ID删除BOM单明细信息
     * 
     * @param id 需要删除的数据ID
     * @return 结果
     */
    public int deleteMesProductBomDetailByBomId(Long id);
}
