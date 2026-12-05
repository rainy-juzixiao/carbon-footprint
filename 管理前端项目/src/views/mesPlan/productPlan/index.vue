<template>
    <div class="app-container">
        <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="68px">
            <el-form-item label="项目" prop="projectId">
                <el-select v-model="queryParams.projectId" placeholder="请选择项目" clearable>
                    <el-option v-for="item in projectIdQuery" :key="item.dictValue" :label="item.dictLabel"
                        :value="item.dictValue" />
                </el-select>
            </el-form-item>
            <el-form-item label="计划号" prop="serialNo">
                <el-input v-model="queryParams.serialNo" placeholder="请输入计划号" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="名称" prop="name">
                <el-input v-model="queryParams.name" placeholder="请输入名称" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="交货日期" prop="deliveryDate">
                <el-date-picker clearable v-model="queryParams.deliveryDate" type="date" value-format="YYYY-MM-DD"
                    placeholder="请选择交货日期" />
            </el-form-item>
            <el-form-item label="申请人" prop="applyUser">
                <el-select v-model="queryParams.applyUser" placeholder="请选择申请人" clearable>
                    <el-option v-for="item in applyUserQuery" :key="item.dictValue" :label="item.dictLabel"
                        :value="item.dictValue" />
                </el-select>
            </el-form-item>
            <el-form-item label="申请时间" prop="applyTime">
                <el-date-picker clearable v-model="queryParams.applyTime" type="date" value-format="YYYY-MM-DD"
                    placeholder="请选择申请时间" />
            </el-form-item>
            <el-form-item label="申请状态" prop="applyStatus">
                <el-select v-model="queryParams.applyStatus" placeholder="请选择申请状态" clearable>
                    <el-option v-for="dict in apply_status" :key="dict.value" :label="dict.label" :value="dict.value" />
                </el-select>
            </el-form-item>
            <el-form-item label="审核人" prop="auditUser">
                <el-select v-model="queryParams.auditUser" placeholder="请选择审核人" clearable>
                    <el-option v-for="item in auditUserQuery" :key="item.dictValue" :label="item.dictLabel"
                        :value="item.dictValue" />
                </el-select>
            </el-form-item>
            <el-form-item label="审核时间" prop="auditTime">
                <el-date-picker clearable v-model="queryParams.auditTime" type="date" value-format="YYYY-MM-DD"
                    placeholder="请选择审核时间" />
            </el-form-item>
            <el-form-item>
                <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
                <el-button icon="Refresh" @click="resetQuery">重置</el-button>
            </el-form-item>
        </el-form>

        <el-row :gutter="10" class="mb8">
            <el-col :span="1.5">
                <el-button type="primary" plain icon="Plus" @click="handleAdd"
                    v-hasPermi="['mesPlan:productPlan:add']">新增
                </el-button>
            </el-col>
            <el-col :span="1.5">
                <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate"
                    v-hasPermi="['mesPlan:productPlan:edit']">修改
                </el-button>
            </el-col>
            <el-col :span="1.5">
                <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete"
                    v-hasPermi="['mesPlan:productPlan:remove']">删除
                </el-button>
            </el-col>
            <el-col :span="1.5">
                <el-button type="warning" plain icon="Download" @click="handleExport"
                    v-hasPermi="['mesPlan:productPlan:export']">导出
                </el-button>
            </el-col>
            <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>

        <el-table v-loading="loading" :data="productPlanList" @selection-change="handleSelectionChange">
            <el-table-column type="selection" width="55" align="center" />
            <el-table-column label="编号" align="center" prop="id" />
            <el-table-column label="项目" align="center" prop="projectId" :formatter="projectIdFormat" />
            <el-table-column label="计划号" align="center" prop="serialNo" />
            <el-table-column label="名称" align="center" prop="name" />
            <el-table-column label="交货日期" align="center" prop="deliveryDate" width="180">
                <template #default="scope">
                    <span>{{ parseTime(scope.row.deliveryDate, '{y}-{m}-{d}') }}</span>
                </template>
            </el-table-column>
            <el-table-column label="申请人" align="center" prop="applyUser" :formatter="applyUserFormat" />
            <el-table-column label="申请时间" align="center" prop="applyTime" width="180">
                <template #default="scope">
                    <span>{{ parseTime(scope.row.applyTime, '{y}-{m}-{d}') }}</span>
                </template>
            </el-table-column>
            <el-table-column label="申请状态" align="center" prop="applyStatus">
                <template #default="scope">
                    <dict-tag :options="apply_status" :value="scope.row.applyStatus" />
                </template>
            </el-table-column>
            <el-table-column label="审核人" align="center" prop="auditUser" :formatter="auditUserFormat" />
            <el-table-column label="审核时间" align="center" prop="auditTime" width="180">
                <template #default="scope">
                    <span>{{ parseTime(scope.row.auditTime, '{y}-{m}-{d}') }}</span>
                </template>
            </el-table-column>
            <el-table-column label="审核状态" align="center" prop="auditStatus">
                <template #default="scope">
                    <dict-tag :options="audit_status" :value="scope.row.auditStatus" />
                </template>
            </el-table-column>
            <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
                <template #default="scope">
                    <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)"
                        v-hasPermi="['mesPlan:productPlan:edit']">修改
                    </el-button>
                    <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)"
                        v-hasPermi="['mesPlan:productPlan:remove']">删除
                    </el-button>
                </template>
            </el-table-column>
        </el-table>

        <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
            v-model:limit="queryParams.pageSize" @pagination="getList" />

        <!-- 添加或修改生产计划对话框 -->
        <el-dialog :title="title" v-model="open" width="1000px" append-to-body>
            <el-form ref="productPlanRef" :model="form" :rules="rules" label-width="80px">
                <el-row>
                    <el-form-item label="计划号" prop="serialNo">
                        <el-input v-model="form.serialNo" placeholder="系统自动生成" disabled />
                    </el-form-item>
                    <el-form-item label="项目" prop="projectNo">
                        <el-select v-model="form.projectId" placeholder="请选择项目" clearable
                            :disabled="form.applyStatus !== '0' && isEdit">
                            <el-option v-for="item in projectIdQuery" :key="item.dictValue" :label="item.dictLabel"
                                :value="parseInt(item.dictValue)" />
                        </el-select>
                    </el-form-item>
                    <el-form-item label="订单号" prop="orderId">
                        <el-input v-model="form.orderNo" placeholder="请选择订单号" disabled>
                            <template #append>
                                <el-button v-no-more-click @click="selectOrderSelectOpen()"
                                    :disabled="form.applyStatus !== '0' && isEdit">选择</el-button>
                            </template>
                        </el-input>
                    </el-form-item>
                </el-row>

                <el-row>
                    <el-form-item label="名称" prop="name">
                        <el-input v-model="form.name" placeholder="请输入名称" :disabled="form.applyStatus !== '0' && isEdit" />
                    </el-form-item>
                    <el-form-item label="交货日期" prop="deliveryDate">
                        <el-date-picker clearable v-model="form.deliveryDate" type="date" value-format="YYYY-MM-DD"
                            placeholder="请选择交货日期" :disabled="isEdit" />
                    </el-form-item>
                </el-row>

                <el-row>
                    <el-form-item label="申请人" prop="applyUser">
                        <el-select v-model="form.applyUser" placeholder="请选择申请人" clearable disabled>
                            <el-option v-for="item in applyUserQuery" :key="item.dictValue" :label="item.dictLabel"
                                :value="item.dictValue" />
                        </el-select>
                    </el-form-item>
                    <el-form-item label="申请时间" prop="applyTime">
                        <el-date-picker clearable v-model="form.applyTime" type="date" value-format="YYYY-MM-DD"
                            placeholder="请选择申请时间" disabled />
                    </el-form-item>
                    <el-form-item label="申请状态" prop="applyStatus">
                        <el-select v-model="form.applyStatus" placeholder="请选择申请状态" disabled>
                            <el-option v-for="dict in apply_status" :key="dict.value" :label="dict.label"
                                :value="dict.value"></el-option>
                        </el-select>
                    </el-form-item>
                </el-row>

                <el-row>
                    <el-form-item label="审核人" prop="auditUser">
                        <el-select v-model="form.auditUser" placeholder="请选择审核人" clearable disabled>
                            <el-option v-for="item in auditUserQuery" :key="item.dictValue" :label="item.dictLabel"
                                :value="item.dictValue" />
                        </el-select>
                    </el-form-item>
                    <el-form-item label="审核时间" prop="auditTime">
                        <el-date-picker clearable v-model="form.auditTime" type="date" value-format="YYYY-MM-DD"
                            placeholder="请选择审核时间" disabled />
                    </el-form-item>
                    <el-form-item label="审核状态" prop="auditStatus">
                        <el-select v-model="form.auditStatus" placeholder="请选择审核状态" disabled>
                            <el-option v-for="dict in audit_status" :key="dict.value" :label="dict.label"
                                :value="dict.value"></el-option>
                        </el-select>
                    </el-form-item>
                    <el-form-item label="审核意见">
                        <el-input type="textarea" v-model="form.auditComment" disabled />
                    </el-form-item>
                    <el-form-item label="备注" prop="remark">
                        <el-input type="textarea" v-model="form.remark" placeholder="请输入备注"
                            :disabled="form.applyStatus !== '0' && isEdit" />
                    </el-form-item>
                </el-row>
                <el-divider content-position="center">生产计划明细信息</el-divider>
                <el-table :data="mesProductPlanDetailList" :row-class-name="rowMesProductPlanDetailIndex"
                    @selection-change="handleMesProductPlanDetailSelectionChange" ref="mesProductPlanDetail">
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
                    <el-table-column label="生产数量" prop="quantity" width="150">
                        <template #default="scope">
                            <el-input v-model="scope.row.quantity" placeholder="请输入生产数量"
                                :disabled="form.applyStatus !== '0' && isEdit" />
                        </template>
                    </el-table-column>
                    <el-table-column label="生产日期" prop="productDate" width="240">
                        <template #default="scope">
                            <el-date-picker clearable v-model="scope.row.productDate" type="date"
                                value-format="YYYY-MM-DD" placeholder="请选择生产日期" disabled/>
                        </template>
                    </el-table-column>
                </el-table>
            </el-form>
            <template #footer>
                <div class="dialog-footer">
                    <el-button type="primary" @click="submitForm(false)">保 存</el-button>
                    <el-button type="warning" @click="submitForm(true)">提 交</el-button>
                    <el-button @click="cancel">取 消</el-button>
                </div>
            </template>
        </el-dialog>
        <OrderSelect :open="OrderSelectOpen" @onCancel="handleOrderSelectCancel"
            @onSelected="handleOrderSelectSelected">
        </OrderSelect>
    </div>
</template>

<script setup name="ProductPlan">
import { listProductPlan, getProductPlan, delProductPlan, addProductPlan, updateProductPlan, exportProductPlan, submitProductPlan } from "@/api/mesPlan/productPlan";
import { getOrder } from "@/api/sale/order";
import OrderSelect from '@/components/Sale/OrderSelect.vue';
import { ElMessageBox } from 'element-plus';
const { proxy } = getCurrentInstance();
const orderIdQuery = ref([]);
proxy.getQueryData("query_sale_order").then(res => {
    orderIdQuery.value = res.data;
});
const orderIdFormat = (row, column) => {
    return proxy.selectDictLabel(orderIdQuery.value, row.orderId);
};
const projectIdQuery = ref([]);
proxy.getQueryData("query_project").then(res => {
    projectIdQuery.value = res.data;
});
const projectIdFormat = (row, column) => {
    return proxy.selectDictLabel(projectIdQuery.value, row.projectId);
};
const applyUserQuery = ref([]);
proxy.getQueryData("query_user").then(res => {
    applyUserQuery.value = res.data;
});
const applyUserFormat = (row, column) => {
    return proxy.selectDictLabel(applyUserQuery.value, row.applyUser);
};
const { apply_status } = proxy.useDict('apply_status');
const auditUserQuery = ref([]);
proxy.getQueryData("query_user").then(res => {
    auditUserQuery.value = res.data;
});
const auditUserFormat = (row, column) => {
    return proxy.selectDictLabel(auditUserQuery.value, row.auditUser);
};
const { audit_status } = proxy.useDict('audit_status');

const OrderSelectOpen = ref(false);
const handleOrderSelectCancel = () => {
    OrderSelectOpen.value = false;
};
const selectOrderSelectOpen = () => {
    OrderSelectOpen.value = true;
};
const handleOrderSelectSelected = (row) => {
    let order = row[0];
    let f = form.value;
    getOrder(order.id).then(response => {
        f.orderId = order.id;
        f.orderNo = order.orderNo;

        let scmSaleOrderDetailList = response.data.scmSaleOrderDetailList;
        let list = [];

        scmSaleOrderDetailList.forEach(detail => {
            list.push({
                materialId: detail.materialId,
                materialName: detail.materialName,
                materialModel: detail.materialModel,
                materialSpecification: detail.materialSpecification,
                materialUnit: detail.materialUnit,
                materialCode: detail.materialCode,
            });
        });

        mesProductPlanDetailList.value = list;
        OrderSelectOpen.value = false;
    });
};

const productPlanList = ref([]);
const mesProductPlanDetailList = ref([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
const checkedMesProductPlanDetail = ref([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref("");
const isEdit = ref(false);

const data = reactive({
    form: {},
    queryParams: {
        pageNum: 1,
        pageSize: 10,
        projectId: null,
        serialNo: null,
        name: null,
        deliveryDate: null,
        applyUser: null,
        applyTime: null,
        applyStatus: null,
        auditUser: null,
        auditTime: null,
    },
    rules: {
        orderId: [
            { required: true, message: "订单号不能为空", trigger: "blur" }
        ],
        projectId: [
            { required: true, message: "项目不能为空", trigger: "change" }
        ],
        name: [
            { required: true, message: "名称不能为空", trigger: "blur" }
        ],
        deliveryDate: [
            { required: true, message: "交货日期不能为空", trigger: "blur" }
        ],
    }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询生产计划列表 */
function getList() {
    loading.value = true;
    listProductPlan(queryParams.value).then(response => {
        productPlanList.value = response.rows;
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
        orderId: null,
        projectId: null,
        serialNo: null,
        name: null,
        deliveryDate: null,
        applyUser: null,
        applyTime: null,
        applyStatus: null,
        auditUser: null,
        auditTime: null,
        auditComment: null,
        auditStatus: null,
        remark: null,
    };
    mesProductPlanDetailList.value = [];
    proxy.resetForm("productPlanRef");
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
    isEdit.value = false;
    title.value = "添加生产计划";
}

/** 修改按钮操作 */
function handleUpdate(row) {
    reset();
    const _id = row.id || ids.value
    getProductPlan(_id).then(response => {
        form.value = response.data;
        mesProductPlanDetailList.value = response.data.mesProductPlanDetailList;
        open.value = true;
        isEdit.value = true;
        title.value = "修改生产计划";
    });
}

function submitForm(isSubmit) {
    proxy.$refs["productPlanRef"].validate(valid => {
        if (valid) {
            form.value.mesProductPlanDetailList = mesProductPlanDetailList.value;
            if (isSubmit) {
                submitProductPlan(form.value).then(response => {
                    proxy.$modal.msgSuccess("提交成功");
                    open.value = false;
                    getList();
                });
            } else if (form.value.id != null) {
                updateProductPlan(form.value).then(response => {
                    proxy.$modal.msgSuccess("保存成功");
                    open.value = false;
                    getList();
                });
            } else {
                addProductPlan(form.value).then(response => {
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
    proxy.$modal.confirm('是否确认删除生产计划编号为"' + _ids + '"的数据项？').then(function () {
        return delProductPlan(_ids);
    }).then(() => {
        getList();
        proxy.$modal.msgSuccess("删除成功");
    }).catch(() => { });
}

/** 生产计划明细序号 */
function rowMesProductPlanDetailIndex({ row, rowIndex }) {
    row.index = rowIndex + 1;
}

/** 生产计划明细添加按钮操作 */
function handleAddMesProductPlanDetail() {
    let obj = {};
    obj.materialId = "";
    obj.bomId = "";
    obj.quantity = "";
    obj.productDate = "";
    mesProductPlanDetailList.value.push(obj);
}

/** 生产计划明细删除按钮操作 */
function handleDeleteMesProductPlanDetail() {
    if (checkedMesProductPlanDetail.value.length == 0) {
        proxy.$modal.msgError("请先选择要删除的生产计划明细数据");
    } else {
        const mesProductPlanDetails = mesProductPlanDetailList.value;
        const checkedMesProductPlanDetails = checkedMesProductPlanDetail.value;
        mesProductPlanDetailList.value = mesProductPlanDetails.filter(function (item) {
            return checkedMesProductPlanDetails.indexOf(item.index) == -1
        });
    }
}

/** 复选框选中数据 */
function handleMesProductPlanDetailSelectionChange(selection) {
    checkedMesProductPlanDetail.value = selection.map(item => item.index)
}

/** 导出按钮操作 */
function handleExport() {
    ElMessageBox.confirm('是否确认导出所有生产计划数据项?', "警告", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
    }).then(function () {
        return exportProductPlan(queryParams.value).then(res => {
            proxy.download(res.msg);
        });
    })
}

getList();
</script>
