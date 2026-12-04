<template>
    <div class="app-container">
        <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="68px">
            <el-form-item label="生产批号" prop="batchNo">
                <el-input v-model="queryParams.batchNo" placeholder="请输入生产批号" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="仓库" prop="whId">
                <el-select v-model="queryParams.whId" placeholder="请选择仓库" clearable
                    @change="handleWarehouseChange(queryParams.whId)">
                    <el-option v-for="item in whIdQuery" :key="item.dictValue" :label="item.dictLabel"
                        :value="item.dictValue" />
                </el-select>
            </el-form-item>
            <el-form-item label="库区" prop="whRegionId">
                <el-select v-model="queryParams.whRegionId" placeholder="请选择库区" filterable
                    @change="handleWhRegionChange(queryParams.whRegionId)">
                    <el-option v-for="dict in whRegionOptions" :key="dict.id" :label="dict.name" :value="dict.id" />
                </el-select>
            </el-form-item>
            <el-form-item label="库位" prop="whLocationId">
                <el-select v-model="queryParams.whLocationId" placeholder="请选择库位" filterable>
                    <el-option v-for="dict in whLocationOptions" :key="dict.id" :label="dict.name" :value="dict.id" />
                </el-select>
            </el-form-item>
            <el-form-item label="物料名称" prop="materialName">
                <el-input v-model="queryParams.materialName" placeholder="请输入物料名称" clearable
                    @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="型号" prop="materialModel">
                <el-input v-model="queryParams.materialModel" placeholder="请输入型号" clearable
                    @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="规格" prop="materialSpecification">
                <el-input v-model="queryParams.materialSpecification" placeholder="请输入规格" clearable
                    @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="单位" prop="materialUnit">
                <el-input v-model="queryParams.materialUnit" placeholder="请输入单位" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item>
                <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
                <el-button icon="Refresh" @click="resetQuery">重置</el-button>
            </el-form-item>
        </el-form>

        <el-row :gutter="10" class="mb8">
            <el-col :span="1.5">
                <el-button type="warning" plain icon="Download" @click="handleExport"
                    v-hasPermi="['wmsReport:inWarehouseDetailReport:export']">导出
                </el-button>
            </el-col>
            <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>

        <el-table v-loading="loading" :data="inWarehouseDetailReportList" @selection-change="handleSelectionChange">
            <el-table-column type="selection" width="55" align="center" />
            <el-table-column label="生产批号" align="center" prop="batchNo" />
            <el-table-column label="入库数量" align="center" prop="inQuantity" />
            <el-table-column label="物料名称" align="center" prop="materialName" />
            <el-table-column label="型号" align="center" prop="materialModel" />
            <el-table-column label="规格" align="center" prop="materialSpecification" />
            <el-table-column label="单位" align="center" prop="materialUnit" />
            <el-table-column label="仓库名" align="center" prop="whName" />
            <el-table-column label="库区名称" align="center" prop="whRegionName" />
            <el-table-column label="库区名称" align="center" prop="whLocationName" />
        </el-table>

        <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
            v-model:limit="queryParams.pageSize" @pagination="getList" />
    </div>
</template>

<script setup name="InWarehouseDetailReport">
import { listInWarehouseDetailReport, exportInWarehouseDetailReport } from "@/api/wmsReport/inWarehouseDetailReport";
import { listWarehouseRegion } from "@/api/warehouse/warehouseRegion";
import { listWarehouseLocation } from "@/api/warehouse/warehouseLocation";
import { ElMessageBox } from 'element-plus';
const { proxy } = getCurrentInstance();

const inWarehouseDetailReportList = ref([]);
const loading = ref(true);
const showSearch = ref(true);
const total = ref(0);

const data = reactive({
    form: {},
    queryParams: {
        pageNum: 1,
        pageSize: 10,
        batchNo: null,
        whId: null,
        whRegionId: null,
        whLocationId: null,
        materialName: null,
        materialModel: null,
        materialSpecification: null,
        materialUnit: null,
    },
    rules: {
    }
});

const whIdQuery = ref([]);
proxy.getQueryData("query_warehouse").then(res => {
    whIdQuery.value = res.data;
});
const whIdFormat = (row, column) => {
    return proxy.selectDictLabel(whIdQuery.value, row.whId);
};
const whRegionOptions = ref([]);
const whLocationOptions = ref([]);
const { queryParams, form, rules } = toRefs(data);

/** 查询入库申请明细报表列表 */
function getList() {
    loading.value = true;
    listInWarehouseDetailReport(queryParams.value).then(response => {
        inWarehouseDetailReportList.value = response.rows;
        total.value = response.total;
        loading.value = false;
    });
}

// 表单重置
function reset() {
    form.value = {
        materialId: null,
        batchNo: null,
        inQuantity: null,
        whId: null,
        whRegionId: null,
        whLocationId: null,
        bizType: null,
        inWhDate: null,
        materialName: null,
        materialModel: null,
        materialSpecification: null,
        materialUnit: null,
        whName: null,
        whRegionName: null,
        whLocationName: null,
    };
    proxy.resetForm("inWarehouseDetailReportRef");
}

/** 搜索按钮操作 */
function handleQuery() {
    queryParams.value.pageNum = 1;
    getList();
}

/** 重置按钮操作 */
function resetQuery() {
    proxy.resetForm("queryRef");
    handleQuery();
}

/** 导出按钮操作 */
function handleExport() {
    ElMessageBox.confirm('是否确认导出所有入库申请明细报表数据项?', "警告", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
    }).then(function () {
        return exportInWarehouseDetailReport(queryParams.value).then(res => {
            proxy.download(res.msg);
        });
    })
}

// 获取库区选项
function getWhRegionOpts(val) {
    if (!val) {
        return;
    }
    let queryParams = {
        warehouseId: val
    }
    listWarehouseRegion(queryParams).then(res => {
        whRegionOptions.value = res.rows;
    });
}

// 获取库位选项
function getWhLocationOpts(val) {
    let queryParams = {
        regionId: val,
    }
    listWarehouseLocation(queryParams).then(res => {
        whLocationOptions.value = res.rows;
    })
}

function handleWarehouseChange(warehouseId) {
    getWhRegionOpts(warehouseId);
}

function handleWhRegionChange(regionId) {
    getWhLocationOpts(regionId);
}

getList();
</script>
