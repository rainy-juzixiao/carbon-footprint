<template>
    <div class="app-container">
        <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="68px">
            <el-form-item label="流水号" prop="planNo">
                <el-input v-model="queryParams.serialNo" placeholder="请输入流水号" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="计划号" prop="planNo">
                <el-input v-model="queryParams.planNo" placeholder="请输入计划号" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="物料" prop="materialId">
                <el-input v-model="queryParams.materialName" placeholder="请输入物料" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="BOM" prop="bomId">
                <el-select v-model="queryParams.bomId" placeholder="请选择BOM" clearable>
                    <el-option v-for="item in bomIdQuery" :key="item.dictValue" :label="item.dictLabel"
                        :value="item.dictValue" />
                </el-select>
            </el-form-item>
            <el-form-item label="生产线" prop="productLineId">
                <el-select v-model="queryParams.productLineId" placeholder="请选择生产线" clearable>
                    <el-option v-for="item in productLineIdQuery" :key="item.dictValue" :label="item.dictLabel"
                        :value="item.dictValue" />
                </el-select>
            </el-form-item>
            <el-form-item label="工艺" prop="processId">
                <el-select v-model="queryParams.processId" placeholder="请选择工艺" clearable>
                    <el-option v-for="item in processIdQuery" :key="item.dictValue" :label="item.dictLabel"
                        :value="item.dictValue" />
                </el-select>
            </el-form-item>
            <el-form-item label="项目" prop="projectId">
                <el-select v-model="queryParams.projectId" placeholder="请选择项目" clearable>
                    <el-option v-for="item in projectIdQuery" :key="item.dictValue" :label="item.dictLabel"
                        :value="item.dictValue" />
                </el-select>
            </el-form-item>
            <el-form-item label="生产日期" style="width: 308px">
                <el-date-picker v-model="daterangeProductDate" value-format="YYYY-MM-DD" type="daterange"
                    range-separator="-" start-placeholder="开始日期" end-placeholder="结束日期"></el-date-picker>
            </el-form-item>
            <el-form-item label="交货日期" style="width: 308px">
                <el-date-picker v-model="daterangeDeliveryDate" value-format="YYYY-MM-DD" type="daterange"
                    range-separator="-" start-placeholder="开始日期" end-placeholder="结束日期"></el-date-picker>
            </el-form-item>
            <el-form-item label="状态" prop="status">
                <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
                    <el-option v-for="dict in product_schedule_status" :key="dict.value" :label="dict.label"
                        :value="dict.value" />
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
                    v-hasPermi="['mesPlan:productSchedule:add']">新增
                </el-button>
            </el-col>
            <el-col :span="1.5">
                <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate"
                    v-hasPermi="['mesPlan:productSchedule:edit']">修改
                </el-button>
            </el-col>
            <el-col :span="1.5">
                <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete"
                    v-hasPermi="['mesPlan:productSchedule:remove']">删除
                </el-button>
            </el-col>
            <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>

        <el-table v-loading="loading" :data="productScheduleList" @selection-change="handleSelectionChange">
            <el-table-column type="selection" width="55" align="center" />
            <el-table-column label="编号" align="center" prop="id" />
            <el-table-column label="流水号" align="center" prop="serialNo" />
            <el-table-column label="计划号" align="center" prop="planNo" />
            <el-table-column label="产品" align="center" prop="materialName" />
            <el-table-column label="型号" align="center" prop="materialModel" />
            <el-table-column label="规格" align="center" prop="materialSpecification" />
            <el-table-column label="单位" align="center" prop="materialUnit" />
            <el-table-column label="编码" align="center" prop="materialCode" />
            <el-table-column label="BOM" align="center" prop="bomId" :formatter="bomIdFormat" />
            <el-table-column label="生产线" align="center" prop="productLineId" :formatter="productLineIdFormat" />
            <el-table-column label="工艺" align="center" prop="processId" :formatter="processIdFormat" />
            <el-table-column label="项目" align="center" prop="projectId" :formatter="projectIdFormat" />
            <el-table-column label="待产数量" align="center" prop="requireQuantity" />
            <el-table-column label="已产数量" align="center" prop="productQuantity" />
            <el-table-column label="生产日期" align="center" prop="productDate" width="180">
                <template #default="scope">
                    <span>{{ parseTime(scope.row.productDate, '{y}-{m}-{d}') }}</span>
                </template>
            </el-table-column>
            <el-table-column label="交货日期" align="center" prop="deliveryDate" width="180">
                <template #default="scope">
                    <span>{{ parseTime(scope.row.deliveryDate, '{y}-{m}-{d}') }}</span>
                </template>
            </el-table-column>
            <el-table-column label="发布状态" align="center" prop="status">
                <template #default="scope">
                    <dict-tag :options="product_schedule_status" :value="scope.row.status" />
                </template>
            </el-table-column>
            <el-table-column label="领料状态" align="center" prop="receiveStatus">
                <template #default="scope">
                    <dict-tag :options="schedule_requisition_status" :value="scope.row.receiveStatus" />
                </template>
            </el-table-column>
            <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
                <template #default="scope">
                    <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)"
                        v-hasPermi="['mesPlan:productSchedule:edit']">修改
                    </el-button>
                    <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)"
                        v-hasPermi="['mesPlan:productSchedule:remove']" v-if="scope.row.status === '0'">删除
                    </el-button>
                </template>
            </el-table-column>
        </el-table>

        <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
            v-model:limit="queryParams.pageSize" @pagination="getList" />

        <!-- 添加或修改计划排产对话框 -->
        <el-dialog :title="title" v-model="open" width="1000px" append-to-body>
            <el-form ref="productScheduleRef" :model="form" :rules="rules" label-width="80px">
                <!-- 状态为已下发时，不可编辑；状态为未发布时，只可编辑计划号、BOM、生产线、工艺、生产日期、备注。 -->
                <el-row>
                    <el-form-item label="流水号" prop="serialNo">
                        <el-input v-model="form.serialNo" placeholder="系统自动生成" disabled />
                    </el-form-item>
                    <el-form-item label="计划号" prop="planNo">
                        <el-input v-model="form.planNo" placeholder="请选择计划号" disabled>
                            <template #append>
                                <el-button v-no-more-click @click="selectProductPlanSelectOpen()">选择</el-button>
                            </template>
                        </el-input>
                    </el-form-item>
                    <el-form-item label="项目" prop="projectId">
                        <el-select v-model="form.projectId" placeholder="请选择项目" clearable disabled>
                            <el-option v-for="item in projectIdQuery" :key="item.dictValue" :label="item.dictLabel"
                                :value="parseInt(item.dictValue)" />
                        </el-select>
                    </el-form-item>
                </el-row>
                <el-row>
                    <el-form-item label="产品" prop="materialName">
                        <el-input v-model="form.materialName" placeholder="请选择计划" disabled />
                    </el-form-item>
                    <el-form-item label="型号" prop="materialModel">
                        <el-input v-model="form.materialModel" placeholder="请选择计划" disabled />
                    </el-form-item>
                    <el-form-item label="规格" prop="materialSpecification">
                        <el-input v-model="form.materialSpecification" placeholder="请选择计划" disabled />
                    </el-form-item>
                    <el-form-item label="单位" prop="materialUnit">
                        <el-input v-model="form.materialUnit" placeholder="请选择计划" disabled />
                    </el-form-item>
                    <el-form-item label="编码" prop="materialCode">
                        <el-input v-model="form.materialCode" placeholder="请选择计划" disabled />
                    </el-form-item>
                </el-row>
                <el-row>
                    <el-form-item label="BOM" prop="bomId">
                        <el-select v-model="form.bomId" placeholder="请选择BOM" clearable @change="handleBomChange">
                            <el-option v-for="item in form.bomOptions" :key="item.dictValue" :label="item.dictLabel"
                                :value="parseInt(item.dictValue)" />
                        </el-select>
                    </el-form-item>
                    <el-form-item label="生产线" prop="productLineId">
                        <el-select v-model="form.productLineId" placeholder="请选择生产线" clearable>
                            <el-option v-for="item in form.productLineOptions" :key="item.dictValue"
                                :label="item.dictLabel" :value="item.dictValue" />
                        </el-select>
                    </el-form-item>
                    <el-form-item label="工艺" prop="processId">
                        <el-select v-model="form.processId" placeholder="请选择工艺" clearable>
                            <el-option v-for="item in form.processOptions" :key="item.dictValue" :label="item.dictLabel"
                                :value="item.dictValue" />
                        </el-select>
                    </el-form-item>
                </el-row>
                <el-row>
                    <el-form-item label="待产数量" prop="requireQuantity">
                        <el-input v-model="form.requireQuantity" placeholder="请输入待产数量" disabled />
                    </el-form-item>
                    <el-form-item label="已产数量" prop="productQuantity">
                        <el-input v-model="form.productQuantity" placeholder="请输入已产数量" disabled />
                    </el-form-item>
                </el-row>
                <el-row>
                    <el-form-item label="生产日期" prop="productDate">
                        <el-date-picker clearable v-model="form.productDate" type="date" value-format="YYYY-MM-DD"
                            placeholder="请选择生产日期" />
                    </el-form-item>
                    <el-form-item label="交货日期" prop="deliveryDate">
                        <el-date-picker clearable v-model="form.deliveryDate" type="date" value-format="YYYY-MM-DD"
                            placeholder="请选择交货日期" disabled />
                    </el-form-item>
                    <el-form-item label="备注" prop="remark">
                        <el-input type="textarea" v-model="form.remark" placeholder="请输入备注" />
                    </el-form-item>
                    <el-form-item label="发布状态" prop="status">
                        <el-select v-model="form.status" placeholder="请选择发布状态" disabled>
                            <el-option v-for="dict in product_schedule_status" :key="dict.value" :label="dict.label"
                                :value="dict.value"></el-option>
                        </el-select>
                    </el-form-item>
                </el-row>
                <el-divider content-position="center">排产物料详细信息</el-divider>
                <el-table :data="mesProductScheduleMaterialList" :row-class-name="rowMesProductScheduleMaterialIndex"
                    @selection-change="handleMesProductScheduleMaterialSelectionChange"
                    ref="mesProductScheduleMaterial">
                    <el-table-column type="selection" width="50" align="center" />
                    <el-table-column label="序号" align="center" prop="index" width="50" />
                    <el-table-column label="物料" prop="materialId" width="150">
                        <template #default="scope">
                            <el-input v-model="scope.row.materialName" placeholder="请输入物料" disabled />
                        </template>
                    </el-table-column>
                    <el-table-column label="型号" prop="materialModel" width="150">
                        <template #default="scope">
                            <el-input v-model="scope.row.materialModel" placeholder="请输入物料" disabled />
                        </template>
                    </el-table-column>
                    <el-table-column label="规格" prop="materialSpecification" width="150">
                        <template #default="scope">
                            <el-input v-model="scope.row.materialSpecification" placeholder="请输入物料" disabled />
                        </template>
                    </el-table-column>
                    <el-table-column label="单位" prop="materialUnit" width="150">
                        <template #default="scope">
                            <el-input v-model="scope.row.materialUnit" placeholder="请输入物料" disabled />
                        </template>
                    </el-table-column>
                    <el-table-column label="编码" prop="materialCode" width="150">
                        <template #default="scope">
                            <el-input v-model="scope.row.materialCode" placeholder="请输入物料" disabled />
                        </template>
                    </el-table-column>
                    <el-table-column label="需求数量" prop="requireQuantity" width="150">
                        <template #default="scope">
                            <el-input v-model="scope.row.requireQuantity" placeholder="请输入需求数量" disabled />
                        </template>
                    </el-table-column>
                    <el-table-column label="已用数量" prop="usageQuantity" width="150">
                        <template #default="scope">
                            <el-input v-model="scope.row.usageQuantity" placeholder="请输入已用数量" disabled />
                        </template>
                    </el-table-column>
                    <el-table-column label="剩余数量" prop="leftQuantity" width="150">
                        <template #default="scope">
                            <el-input v-model="scope.row.leftQuantity" placeholder="请输入剩余数量" disabled />
                        </template>
                    </el-table-column>
                    <el-table-column label="备注" prop="remark" width="150">
                        <template #default="scope">
                            <el-input v-model="scope.row.remark" placeholder="请输入备注" :disabled="form.status != 0" />
                        </template>
                    </el-table-column>
                </el-table>
            </el-form>
            <template #footer>
                <div class="dialog-footer">
                    <el-button type="primary" @click="submitForm(false)" v-if="form.status != 1">保 存</el-button>
                    <el-button type="warning" @click="submitForm(true)" v-if="form.status == 0">提 交</el-button>
                    <el-button @click="cancel">取 消</el-button>
                </div>
            </template>
        </el-dialog>
        <ProductPlanSelect :open="ProductPlanSelectOpen" @onCancel="handleProductPlanSelectCancel"
            @onSelected="handleProductPlanSelectSelected">
        </ProductPlanSelect>
    </div>
</template>

<script setup name="ProductSchedule">
import { listProductSchedule, getProductSchedule, delProductSchedule, addProductSchedule, updateProductSchedule, publishProductSchedule } from "@/api/mesPlan/productSchedule";
import { listMesBom, getMesBom } from "@/api/mesPlan/mesBom";
import { listFactoryModel } from "@/api/mesModel/factoryModel"; // 工厂建模可用作生产线查询
import { listProcessModel } from "@/api/mesModel/processModel";
import { ElMessageBox } from 'element-plus';
import ProductPlanSelect from '@/components/product/ProductPlanSelect.vue';
const { proxy } = getCurrentInstance();
const bomIdQuery = ref([]);
proxy.getQueryData("query_bom").then(res => {
    bomIdQuery.value = res.data;
});
const bomIdFormat = (row, column) => {
    return proxy.selectDictLabel(bomIdQuery.value, row.bomId);
};
const productLineIdQuery = ref([]);
proxy.getQueryData("query_product_line").then(res => {
    productLineIdQuery.value = res.data;
});
const productLineIdFormat = (row, column) => {
    return proxy.selectDictLabel(productLineIdQuery.value, row.productLineId);
};
const processIdQuery = ref([]);
proxy.getQueryData("process_query").then(res => {
    processIdQuery.value = res.data;
});
const processIdFormat = (row, column) => {
    return proxy.selectDictLabel(processIdQuery.value, row.processId);
};
const projectIdQuery = ref([]);
proxy.getQueryData("query_project").then(res => {
    projectIdQuery.value = res.data;
});
const projectIdFormat = (row, column) => {
    return proxy.selectDictLabel(projectIdQuery.value, row.projectId);
};
const { product_schedule_status } = proxy.useDict('product_schedule_status');
const { schedule_requisition_status } = proxy.useDict('schedule_requisition_status');
const ProductPlanSelectOpen = ref(false);
const handleProductPlanSelectCancel = () => {
    ProductPlanSelectOpen.value = false;
};
const selectProductPlanSelectOpen = () => {
    ProductPlanSelectOpen.value = true;
};

const editable = computed(() => {
    return title.value === "修改计划排产" && form.value.status === '0';
});

const handleProductPlanSelectSelected = (row) => {
    let plan = row;
    let f = form.value;

    // 设置物料信息
    f.materialId = plan.materialId;
    f.materialName = plan.materialName;
    f.materialSpecification = plan.materialSpecification;
    f.materialModel = plan.materialModel;
    f.materialCode = plan.materialCode;
    f.materialUnit = plan.materialUnit;

    // 设置计划信息
    f.planId = plan.id;
    f.planNo = plan.planNo;
    f.productQuantity = plan.quantity;

    // 设置项目
    f.requireQuantity = plan.projectId;

    // 设置交货和生产时间
    f.productDate = plan.productDate;
    f.deliveryDate = plan.productDate;

    // 更新选项
    getBomOptions(f.materialId);
    getProductLineOptions(f.materialId);
    getProcessOptions(f.materialId);

    ProductPlanSelectOpen.value = false;
};

const handleBomChange = () => {
    let f = form.value;

    getMesBom(f.bomId).then(response => {
        let list = [];
        let bomDetailList = response.data.mesProductBomDetailList;

        bomDetailList.forEach(detail => {
            list.push({
                materialId: detail.materialId,
                materialName: detail.materialName,
                materialModel: detail.materialModel,
                materialSpecification: detail.materialSpecification,
                materialUnit: detail.materialUnit,
                materialCode: detail.materialCode,
                requireQuantity: detail.usage * f.requireQuantity
            });
        });

        mesProductScheduleMaterialList.value = list;
    });
}

const productScheduleList = ref([]);
const mesProductScheduleMaterialList = ref([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
const checkedMesProductScheduleMaterial = ref([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref("");
const daterangeProductDate = ref([]);
const daterangeDeliveryDate = ref([]);

const data = reactive({
    form: {},
    queryParams: {
        pageNum: 1,
        pageSize: 10,
        planId: null,
        materialId: null,
        bomId: null,
        productLineId: null,
        processId: null,
        projectId: null,
        productDate: null,
        deliveryDate: null,
        status: null,
        serialNo: null,
    },
    rules: {
        planId: [
            { required: true, message: "计划号不能为空", trigger: "blur" }
        ],
        bomId: [
            { required: true, message: "BOM不能为空", trigger: "change" }
        ],
        productLineId: [
            { required: true, message: "生产线不能为空", trigger: "change" }
        ],
        processId: [
            { required: true, message: "工艺不能为空", trigger: "change" }
        ],
        requireQuantity: [
            { required: true, message: "待产数量不能为空", trigger: "blur" }
        ],
    }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询计划排产列表 */
function getList() {
    loading.value = true;
    queryParams.value.params = {};
    if (null != daterangeProductDate && '' != daterangeProductDate) {
        queryParams.value.params["beginProductDate"] = daterangeProductDate.value[0];
        queryParams.value.params["endProductDate"] = daterangeProductDate.value[1];
    }
    if (null != daterangeDeliveryDate && '' != daterangeDeliveryDate) {
        queryParams.value.params["beginDeliveryDate"] = daterangeDeliveryDate.value[0];
        queryParams.value.params["endDeliveryDate"] = daterangeDeliveryDate.value[1];
    }
    listProductSchedule(queryParams.value).then(response => {
        productScheduleList.value = response.rows;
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
        planId: null,
        orderId: null,
        materialId: null,
        bomId: null,
        productLineId: null,
        processId: null,
        projectId: null,
        requireQuantity: null,
        productQuantity: null,
        productDate: null,
        deliveryDate: null,
        remark: null,
        status: null,
        receiveStatus: null,
        serialNo: null,
    };
    mesProductScheduleMaterialList.value = [];
    proxy.resetForm("productScheduleRef");
}

/** 搜索按钮操作 */
function handleQuery() {
    queryParams.value.pageNum = 1;
    getList();
}

/** 重置按钮操作 */
function resetQuery() {
    daterangeProductDate.value = [];
    daterangeDeliveryDate.value = [];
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
    title.value = "添加计划排产";
}

/** 获取生产BOM选项 */
function getBomOptions(productId) {
    let queryParams = {
        productId: productId
    };
    listMesBom(queryParams).then(response => {
        form.value.bomOptions = response.rows.map(item => {
            return {
                dictLabel: item.name,
                dictValue: item.id
            }
        });
    });
}

/** 获取生产线选项 */
function getProductLineOptions(materialId) {
    let queryParams = {
        materialId: materialId
    };
    listFactoryModel(queryParams).then(response => {
        form.value.productLineOptions = response.rows.map(item => {
            return {
                dictLabel: item.productLineName,
                dictValue: item.id
            }
        });
    });
}

/** 获取工艺选项 */
function getProcessOptions(materialId) {
    let queryParams = {
        materialId: materialId
    };
    listProcessModel(queryParams).then(response => {
        form.value.processOptions = response.rows.map(item => {
            return {
                dictLabel: item.processName,
                dictValue: item.id
            }
        });
    });
}

/** 修改按钮操作 */
function handleUpdate(row) {
    reset();
    const _id = row.id || ids.value
    getProductSchedule(_id).then(response => {
        let schedule = response.data;
        form.value = schedule;
        mesProductScheduleMaterialList.value = response.data.mesProductScheduleMaterialList;

        getBomOptions(schedule.materialId);
        getProductLineOptions(schedule.materialId);
        getProcessOptions(schedule.materialId);

        open.value = true;
        title.value = "修改计划排产";
    });
}

function submitForm(isSubmit) {
    proxy.$refs["productScheduleRef"].validate(valid => {
        if (valid) {
            form.value.mesProductScheduleMaterialList = mesProductScheduleMaterialList.value;
            if (isSubmit) {
                publishProductSchedule(form.value).then(response => {
                    proxy.$modal.msgSuccess("发布成功");
                    open.value = false;
                    getList();
                });
            } else if (form.value.id != null) {
                updateProductSchedule(form.value).then(response => {
                    proxy.$modal.msgSuccess("修改成功");
                    open.value = false;
                    getList();
                });
            } else {
                addProductSchedule(form.value).then(response => {
                    proxy.$modal.msgSuccess("新增成功");
                    open.value = false;
                    getList();
                });
            }
        }
    });
}

/** 删除按钮操作 */
function handleDelete(row) {
    const _ids = row.id || ids.value;
    proxy.$modal.confirm('是否确认删除计划排产编号为"' + _ids + '"的数据项？').then(function () {
        return delProductSchedule(_ids);
    }).then(() => {
        getList();
        proxy.$modal.msgSuccess("删除成功");
    }).catch(() => { });
}

/** 排产物料信息序号 */
function rowMesProductScheduleMaterialIndex({ row, rowIndex }) {
    row.index = rowIndex + 1;
}

getList();
</script>
