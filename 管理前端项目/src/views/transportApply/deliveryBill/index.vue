<template>
    <div class="app-container">
        <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="68px">
            <el-form-item label="单据号" prop="serialNo">
                <el-input v-model="queryParams.serialNo" placeholder="请输入单据号" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="车牌号" prop="plateNo">
                <el-input v-model="queryParams.plateNo" placeholder="请输入车牌号" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="配送状态" prop="billStatus">
                <el-select v-model="queryParams.billStatus" placeholder="请选择配送状态" clearable>
                    <el-option v-for="dict in delivery_status" :key="dict.value" :label="dict.label"
                        :value="dict.value" />
                </el-select>
            </el-form-item>
            <el-form-item label="配送时间" style="width: 308px">
                <el-date-picker v-model="daterangeDeliveryTime" value-format="YYYY-MM-DD" type="daterange"
                    range-separator="-" start-placeholder="开始日期" end-placeholder="结束日期"></el-date-picker>
            </el-form-item>
            <el-form-item label="到达时间" style="width: 308px">
                <el-date-picker v-model="daterangeArriveTime" value-format="YYYY-MM-DD" type="daterange"
                    range-separator="-" start-placeholder="开始日期" end-placeholder="结束日期"></el-date-picker>
            </el-form-item>
            <el-form-item label="客户" prop="customerId">
                <el-select v-model="queryParams.customerId" placeholder="请选择客户" clearable>
                    <el-option v-for="item in customerIdQuery" :key="item.dictValue" :label="item.dictLabel"
                        :value="item.dictValue" />
                </el-select>
            </el-form-item>
            <el-form-item>
                <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
                <el-button icon="Refresh" @click="resetQuery">重置</el-button>
            </el-form-item>
        </el-form>

        <el-row :gutter="10" class="mb8">
            <el-col :span="1.5">
                <el-button type="primary" plain icon="Plus" @click="handleAdd"
                    v-hasPermi="['transportApply:deliveryBill:add']">新增
                </el-button>
            </el-col>
            <el-col :span="1.5">
                <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate"
                    v-hasPermi="['transportApply:deliveryBill:edit']">修改
                </el-button>
            </el-col>
            <el-col :span="1.5">
                <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete"
                    v-hasPermi="['transportApply:deliveryBill:remove']">删除
                </el-button>
            </el-col>
            <el-col :span="1.5">
                <el-button type="warning" plain icon="Download" @click="handleExport"
                    v-hasPermi="['transportApply:deliveryBill:export']">导出
                </el-button>
            </el-col>
            <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>

        <el-table v-loading="loading" :data="deliveryBillList" @selection-change="handleSelectionChange">
            <el-table-column type="selection" width="55" align="center" />
            <el-table-column label="编号" align="center" prop="id" />
            <el-table-column label="单据号" align="center" prop="serialNo" />
            <el-table-column label="调度单号" align="center" prop="dispatchBillNo" />
            <el-table-column label="车牌号" align="center" prop="plateNo" />
            <el-table-column label="司机" align="center" prop="driver" />
            <el-table-column label="司机联系电话" align="center" prop="contactTel" />
            <el-table-column label="配送状态" align="center" prop="billStatus">
                <template #default="scope">
                    <dict-tag :options="delivery_status" :value="scope.row.billStatus" />
                </template>
            </el-table-column>
            <el-table-column label="配送时间" align="center" prop="deliveryTime" width="180">
                <template #default="scope">
                    <span>{{ parseTime(scope.row.deliveryTime, '{y}-{m}-{d}') }}</span>
                </template>
            </el-table-column>
            <el-table-column label="到达时间" align="center" prop="arriveTime" width="180">
                <template #default="scope">
                    <span>{{ parseTime(scope.row.arriveTime, '{y}-{m}-{d}') }}</span>
                </template>
            </el-table-column>
            <el-table-column label="客户" align="center" prop="customerId" :formatter="customerIdFormat" />
            <el-table-column label="客户联系人" align="center" prop="customerContact" />
            <el-table-column label="客户联系电话" align="center" prop="customerContactTel" />
            <el-table-column label="配送地址" align="center" prop="deliveryAddress" />
            <el-table-column label="发货地址" align="center" prop="shipAddress" />
            <el-table-column label="操作" align="center" width="250">
                <template #default="scope">
                    <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)"
                        v-hasPermi="['transportApply:deliveryBill:edit']">修改
                    </el-button>
                    <el-button link type="primary" icon="Edit" @click="handleDelivery(scope.row)"
                        v-if="scope.row.billStatus === '0'" v-hasPermi="['transportApply:deliveryBill:edit']">配送
                    </el-button>
                    <el-button link type="primary" icon="Edit" v-if="scope.row.billStatus === '2'"
                        @click="handleReceive(scope.row)" v-hasPermi="['transportApply:deliveryBill:edit']">收货
                    </el-button>
                    <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)"
                        v-hasPermi="['transportApply:deliveryBill:remove']">删除
                    </el-button>
                </template>
            </el-table-column>
        </el-table>

        <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
            v-model:limit="queryParams.pageSize" @pagination="getList" />

        <!-- 添加或修改配送管理对话框 -->
        <el-dialog :title="title" v-model="open" width="1000px" append-to-body>
            <el-form ref="deliveryBillRef" :model="form" :rules="rules" label-width="100px">
                <el-row :gutter="20">
                    <el-form-item label="单据号" prop="serialNo">
                        <el-input v-model="form.serialNo" placeholder="系统自动生成" disabled />
                    </el-form-item>
                    <el-form-item label="调度单号" prop="dispatchBillNo">
                        <el-input v-model="form.dispatchBillNo" placeholder="请选择调度单号" disabled>
                            <template #append>
                                <el-button v-no-more-click @click="selectSelectDispatchBillOpen()">选择</el-button>
                            </template>
                        </el-input>
                    </el-form-item>
                </el-row>
                <el-row :gutter="20">
                    <el-form-item label="车牌号" prop="plateNo">
                        <el-select v-model="form.plateNo" placeholder="请选择车牌号"
                            @change="handlePlateNoChange(form.plateNo)">
                            <el-option v-for="dict in plateOptions" :key="dict.label" :label="dict.label"
                                :value="dict.label"></el-option>
                        </el-select>
                    </el-form-item>
                    <el-form-item label="司机" prop="driver">
                        <el-input v-model="form.driver" placeholder="请输入司机" disabled />
                    </el-form-item>
                    <el-form-item label="司机联系电话" prop="contactTel">
                        <el-input v-model="form.contactTel" placeholder="请输入司机联系电话" disabled />
                    </el-form-item>
                </el-row>
                <el-row>
                    <el-form-item label="配送状态" prop="billStatus">
                        <el-select disabled v-model="form.billStatus" placeholder="请选择配送状态">
                            <el-option v-for="dict in delivery_status" :key="dict.value" :label="dict.label"
                                :value="dict.value"></el-option>
                        </el-select>
                    </el-form-item>
                    <el-form-item label="配送时间" prop="deliveryTime">
                        <el-date-picker disabled clearable v-model="form.deliveryTime" type="date"
                            value-format="YYYY-MM-DD" placeholder="请选择配送时间" />
                    </el-form-item>
                    <el-form-item label="到达时间" prop="arriveTime">
                        <el-date-picker disabled clearable v-model="form.arriveTime" type="date"
                            value-format="YYYY-MM-DD" placeholder="请选择到达时间" />
                    </el-form-item>
                </el-row>
                <el-row>
                    <el-form-item label="客户" prop="customerId">
                        <el-select v-model="form.customerId" placeholder="请选择客户" clearable disabled>
                            <el-option v-for="item in customerIdQuery" :key="item.dictValue" :label="item.dictLabel"
                                :value="parseInt(item.dictValue)" />
                        </el-select>
                    </el-form-item>
                    <el-form-item label="客户联系人" prop="customerContact">
                        <el-input v-model="form.customerContact" placeholder="请输入客户联系人" disabled />
                    </el-form-item>
                    <el-form-item label="客户联系电话" prop="customerContactTel">
                        <el-input v-model="form.customerContactTel" placeholder="请输入客户联系电话" disabled />
                    </el-form-item>
                    <el-form-item label="配送地址" prop="deliveryAddress">
                        <el-input v-model="form.deliveryAddress" placeholder="请输入配送地址" disabled />
                    </el-form-item>
                    <el-form-item label="发货地址" prop="shipAddress">
                        <el-input v-model="form.shipAddress" placeholder="请输入发货地址" disabled />
                    </el-form-item>
                </el-row>
                <el-form-item label="备注" prop="remark">
                    <el-input v-model="form.remark" placeholder="请输入备注" />
                </el-form-item>
                <el-divider content-position="center">配送单明细信息</el-divider>
                <el-table :data="wmsDeliveryBillDetailList" :row-class-name="rowWmsDeliveryBillDetailIndex"
                    @selection-change="handleWmsDeliveryBillDetailSelectionChange" ref="wmsDeliveryBillDetail">
                    <el-table-column type="selection" width="50" align="center" />
                    <el-table-column label="序号" align="center" prop="index" width="50" />
                    <el-table-column label="物料" prop="materialId" width="300">
                        <template #default="scope">
                            <el-form-item :prop="'wmsDeliveryBillDetailList.' + scope.$index + '.materialId'"
                                :rules="rules.materialId">
                                <el-input v-model="scope.row.materialName" placeholder="请选择物料" disabled>
                                    <template #append>
                                        <el-button v-no-more-click
                                            @click="selectWmsDeliveryBillDetailMaterialIdOpen(scope.$index)"
                                            disabled>选择</el-button>
                                    </template>
                                </el-input>
                            </el-form-item>
                        </template>
                    </el-table-column>
                    <el-table-column label="生产批号" prop="batchNo" width="150">
                        <template #default="scope">
                            <el-input v-model="scope.row.batchNo" placeholder="请输入生产批号" />
                        </template>
                    </el-table-column>
                    <el-table-column label="仓库编号" prop="warehouseId" width="180">
                        <template #default="scope">
                            <el-select v-model="scope.row.warehouseId" placeholder="请选择仓库编号" clearable disabled>
                                <el-option v-for="item in warehouseIdQuery" :key="item.dictValue"
                                    :label="item.dictLabel" :value="parseInt(item.dictValue)" />
                            </el-select>
                        </template>
                    </el-table-column>
                    <el-table-column label="库区" prop="whRegionId" width="150">
                        <template #default="scope">
                            <el-select v-model="scope.row.whRegionId" placeholder="请选择库区" filterable disabled
                                @change="handleWhRegionChange(scope.row.whRegionId, scope.$index)">
                                <el-option v-for="dict in scope.row.whRegionOptions" :key="dict.id" :label="dict.name"
                                    :value="dict.id" />
                            </el-select>
                        </template>
                    </el-table-column>
                    <el-table-column label="库位" prop="whLocationId" width="150">
                        <template #default="scope">
                            <el-select v-model="scope.row.whLocationId" placeholder="请选择库位" filterable disabled>
                                <el-option v-for="dict in scope.row.whLocationOptions" :key="dict.id" :label="dict.name"
                                    :value="dict.id" />
                            </el-select>
                        </template>
                    </el-table-column>
                    <el-table-column label="发货数量" prop="deliveryQuantity" width="150">
                        <template #default="scope">
                            <el-input v-model="scope.row.deliveryQuantity" placeholder="请输入发货数量" disabled />
                        </template>
                    </el-table-column>
                    <el-table-column label="单价" prop="price" width="150">
                        <template #default="scope">
                            {{ scope.row.price }}
                        </template>
                    </el-table-column>
                    <el-table-column label="总价" prop="price" width="150">
                        <template #default="scope">
                            {{ scope.row.price * scope.row.deliveryQuantity }}
                        </template>
                    </el-table-column>
                    <el-table-column label="备注" prop="detailRemark" width="150">
                        <template #default="scope">
                            <el-input v-model="scope.row.detailRemark" placeholder="请输入备注" />
                        </template>
                    </el-table-column>
                </el-table>
            </el-form>
            <template #footer>
                <div class="dialog-footer">
                    <el-button type="primary" @click="submitForm">确 定</el-button>
                    <el-button @click="cancel">取 消</el-button>
                </div>
            </template>
        </el-dialog>
        <SelectDispatchBill :open="SelectDispatchBillOpen" @onCancel="handleSelectDispatchBillCancel"
            @onSelected="handleSelectDispatchBillSelected">
        </SelectDispatchBill>
        <MaterialSelect :open="wmsDeliveryBillDetailMaterialIdOpen"
            @onCancel="handleWmsDeliveryBillDetailMaterialIdCancel"
            @onSelected="handleWmsDeliveryBillDetailMaterialIdSelected">
        </MaterialSelect>
    </div>
</template>

<script setup name="DeliveryBill">
import { listDeliveryBill, getDeliveryBill, delDeliveryBill, addDeliveryBill, updateDeliveryBill, exportDeliveryBill, updateDeliveryBillStatus } from "@/api/transportApply/deliveryBill";
import { ElMessageBox } from 'element-plus';
import SelectDispatchBill from "@/components/transportApply/SelectDispatchBill.vue";
import MaterialSelect from "@/components/Material/MaterialSelect";
import { listWarehouseRegion } from "@/api/warehouse/warehouseRegion";
import { listWarehouseLocation } from "@/api/warehouse/warehouseLocation";
import { getCarrierApply } from "@/api/transportApply/carrierApply";
import { getDispatchBill } from "@/api/transportApply/dispatchBill";
const { proxy } = getCurrentInstance();
const { delivery_status } = proxy.useDict('delivery_status');
const customerIdQuery = ref([]);
const plateOptions = ref([]);
proxy.getQueryData("query_customer").then(res => {
    customerIdQuery.value = res.data;
});
const customerIdFormat = (row, column) => {
    return proxy.selectDictLabel(customerIdQuery.value, row.customerId);
};
const warehouseIdQuery = ref([]);
proxy.getQueryData("query_warehouse").then(res => {
    warehouseIdQuery.value = res.data;
});
const SelectDispatchBillOpen = ref(false);
const handleSelectDispatchBillCancel = () => {
    SelectDispatchBillOpen.value = false;
};
const selectSelectDispatchBillOpen = () => {
    SelectDispatchBillOpen.value = true;
};
const handleSelectDispatchBillSelected = (row) => {
    let dispatchBill = row;
    let f = form.value;
    f.dispatchBillId = dispatchBill.id;
    f.dispatchBillNo = dispatchBill.serialNo;
    f.customerId = dispatchBill.customerId;
    f.customerContact = dispatchBill.customerContact;
    f.customerContactTel = dispatchBill.customerContactTel;
    f.deliveryAddress = dispatchBill.address;
    getCarrierApply(dispatchBill.carrierApplyId).then(response => {
        let list = [];
        response.data.wmsCarrierApplyDetailList.forEach(item => {
            list.push({
                batchNo: item.batchNo,
                materialId: item.materialId,
                materialName: item.materialName,
                deliveryQuantity: item.deliveryQuantity,
                warehouseId: item.warehouseId,
                whLocationId: item.whLocationId,
                whRegionId: item.whRegionId,
                price: item.price
            });
        });
        wmsDeliveryBillDetailList.value = list;
    });
    getDispatchBill(f.dispatchBillId).then(response => {
        let list = [];
        let index = 0;
        response.data.wmsDispatchBillDetailList.forEach(item => {
            list.push({
                label: item.plateNo,
                value: index,
                driver: item.driver,
                contactTel: item.contactTel
            });
            ++index;
        });
        plateOptions.value = list;
    });
    SelectDispatchBillOpen.value = false;
};

function handlePlateNoChange(plateNo) {
    let i = plateOptions.value.find(item => plateNo === item.label);
    let f = form.value;
    f.driver = i.driver;
    f.contactTel = i.contactTel;
}

const wmsDeliveryBillDetailMaterialIdOpen = ref(false);
const wmsDeliveryBillDetailMaterialIdIndex = ref(0);
const handleWmsDeliveryBillDetailMaterialIdCancel = () => {
    wmsDeliveryBillDetailMaterialIdOpen.value = false;
};
const selectWmsDeliveryBillDetailMaterialIdOpen = (index) => {
    wmsDeliveryBillDetailMaterialIdIndex.value = index;
    wmsDeliveryBillDetailMaterialIdOpen.value = true;
};
const handleWmsDeliveryBillDetailMaterialIdSelected = (row) => {
    wmsDeliveryBillDetailMaterialIdOpen.value = false;
};

const deliveryBillList = ref([]);
const wmsDeliveryBillDetailList = ref([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
const checkedWmsDeliveryBillDetail = ref([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref("");
const daterangeDeliveryTime = ref([]);
const daterangeArriveTime = ref([]);

const data = reactive({
    form: {},
    queryParams: {
        pageNum: 1,
        pageSize: 10,
        serialNo: null,
        dispatchBillNo: null,
        plateNo: null,
        billStatus: null,
        deliveryTime: null,
        arriveTime: null,
        customerId: null,
    },
    rules: {
        plateNo: [
            { required: true, message: "车牌号不能为空", trigger: "blur" }
        ],
        deliveryTime: [
            { required: true, message: "配送时间不能为空", trigger: "blur" }
        ],
        deliveryAddress: [
            { required: true, message: "配送地址不能为空", trigger: "blur" }
        ],
    }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询配送管理列表 */
function getList() {
    loading.value = true;
    queryParams.value.params = {};
    if (null != daterangeDeliveryTime && '' != daterangeDeliveryTime) {
        queryParams.value.params["beginDeliveryTime"] = daterangeDeliveryTime.value[0];
        queryParams.value.params["endDeliveryTime"] = daterangeDeliveryTime.value[1];
    }
    if (null != daterangeArriveTime && '' != daterangeArriveTime) {
        queryParams.value.params["beginArriveTime"] = daterangeArriveTime.value[0];
        queryParams.value.params["endArriveTime"] = daterangeArriveTime.value[1];
    }
    listDeliveryBill(queryParams.value).then(response => {
        deliveryBillList.value = response.rows;
        total.value = response.total;
        loading.value = false;
    });
}

// 取消按钮
function cancel() {
    open.value = false;
    reset();
}

// 表单重置
function reset() {
    form.value = {
        id: null,
        serialNo: null,
        dispatchBillId: null,
        dispatchBillNo: null,
        plateNo: null,
        driver: null,
        contactTel: null,
        billStatus: null,
        deliveryTime: null,
        arriveTime: null,
        customerId: null,
        customerContact: null,
        customerContactTel: null,
        deliveryAddress: null,
        shipAddress: null,
        remark: null,
    };
    wmsDeliveryBillDetailList.value = [];
    proxy.resetForm("deliveryBillRef");
}

/** 搜索按钮操作 */
function handleQuery() {
    queryParams.value.pageNum = 1;
    getList();
}

/** 重置按钮操作 */
function resetQuery() {
    daterangeDeliveryTime.value = [];
    daterangeArriveTime.value = [];
    proxy.resetForm("queryRef");
    handleQuery();
}

// 多选框选中数据
function handleSelectionChange(selection) {
    ids.value = selection.map(item => item.id);
    single.value = selection.length != 1;
    multiple.value = !selection.length;
}

/** 新增按钮操作 */
function handleAdd() {
    reset();
    open.value = true;
    title.value = "添加配送管理";
}

/** 修改按钮操作 */
function handleUpdate(row) {
    reset();
    const _id = row.id || ids.value
    getDeliveryBill(_id).then(response => {
        form.value = response.data;
        wmsDeliveryBillDetailList.value = response.data.wmsDeliveryBillDetailList;
        wmsDeliveryBillDetailList.value.forEach((item, index) => {
            getWhRegionOpts(item.warehouseId, index);
            getWhLocationOpts(item.whRegionId, index);
        });
        open.value = true;
        title.value = "修改配送管理";
    });
}

function submitForm() {
    proxy.$refs["deliveryBillRef"].validate(valid => {
        if (valid) {
            form.value.wmsDeliveryBillDetailList = wmsDeliveryBillDetailList.value;
            if (form.value.id != null) {
                updateDeliveryBill(form.value).then(response => {
                    proxy.$modal.msgSuccess("修改成功");
                    open.value = false;
                    getList();
                });
            } else {
                addDeliveryBill(form.value).then(response => {
                    proxy.$modal.msgSuccess("新增成功");
                    open.value = false;
                    getList();
                });
            }
        }
    });
}

function handleDelivery(row) {
    const _id = row.id || ids.value;
    updateDeliveryBillStatus({
        id: _id,
        billStatus: '2',
    }).then(() => {
        proxy.$modal.msgSuccess("开始配送");
        getList();
    });
}

function handleReceive(row) {
    const _id = row.id || ids.value;
    updateDeliveryBillStatus({
        id: _id,
        billStatus: '1',
    }).then(() => {
        proxy.$modal.msgSuccess("收货成功");
        getList();
    });
}

//获取库区选项
function getWhRegionOpts(val, index) {
    if (!val) {
        return;
    }
    let queryParams = {
        warehouseId: val,
    }
    listWarehouseRegion(queryParams).then(res => {
        wmsDeliveryBillDetailList.value[index].whRegionOptions = res.rows;
    });
}

//获取库位选项
function getWhLocationOpts(val, index) {
    let queryParams = {
        regionId: val,
    }
    listWarehouseLocation(queryParams).then(res => {
        wmsDeliveryBillDetailList.value[index].whLocationOptions = res.rows;
    })
}

/** 删除按钮操作 */
function handleDelete(row) {
    const _ids = row.id || ids.value;
    proxy.$modal.confirm('是否确认删除配送管理编号为"' + _ids + '"的数据项？').then(function () {
        return delDeliveryBill(_ids);
    }).then(() => {
        getList();
        proxy.$modal.msgSuccess("删除成功");
    }).catch(() => { });
}

/** 配送单明细序号 */
function rowWmsDeliveryBillDetailIndex({ row, rowIndex }) {
    row.index = rowIndex + 1;
}

/** 复选框选中数据 */
function handleWmsDeliveryBillDetailSelectionChange(selection) {
    checkedWmsDeliveryBillDetail.value = selection.map(item => item.index)
}

/** 导出按钮操作 */
function handleExport() {
    ElMessageBox.confirm('是否确认导出所有配送管理数据项?', "警告", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
    }).then(function () {
        return exportDeliveryBill(queryParams.value).then(res => {
            proxy.download(res.msg);
        });
    })
}

getList();
</script>
