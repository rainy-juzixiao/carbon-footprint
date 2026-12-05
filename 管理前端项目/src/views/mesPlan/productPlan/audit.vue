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

        <el-table v-loading="loading" :data="productPlanList">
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
                        v-hasPermi="['mesPlan:productPlan:edit']">详情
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
                        <el-select v-model="form.projectId" placeholder="请选择项目" clearable disabled>
                            <el-option v-for="item in projectIdQuery" :key="item.dictValue" :label="item.dictLabel"
                                :value="parseInt(item.dictValue)" />
                        </el-select>
                    </el-form-item>
                    <el-form-item label="订单号" prop="orderId">
                        <el-input v-model="form.orderNo" placeholder="请选择订单号" disabled>
                            <template #append>
                                <el-button v-no-more-click disabled>选择</el-button>
                            </template>
                        </el-input>
                    </el-form-item>
                </el-row>

                <el-row>
                    <el-form-item label="名称" prop="name">
                        <el-input v-model="form.name" placeholder="请输入名称" disabled />
                    </el-form-item>
                    <el-form-item label="交货日期" prop="deliveryDate">
                        <el-date-picker clearable v-model="form.deliveryDate" type="date" value-format="YYYY-MM-DD"
                            placeholder="请选择交货日期" disabled />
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
                        <el-input type="textarea" v-model="form.remark" placeholder="请输入备注" disabled />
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
                            <el-input v-model="scope.row.quantity" placeholder="请输入生产数量" disabled />
                        </template>
                    </el-table-column>
                    <el-table-column label="生产日期" prop="productDate" width="240">
                        <template #default="scope">
                            <el-date-picker clearable v-model="scope.row.productDate" type="date"
                                value-format="YYYY-MM-DD" placeholder="请选择生产日期" disabled />
                        </template>
                    </el-table-column>
                </el-table>
            </el-form>
            <template #footer>
                <div class="dialog-footer">
                    <el-button type="primary" @click="submitForm('0')">驳 回</el-button>
                    <el-button type="warning" @click="submitForm('1')">通 过</el-button>
                    <el-button @click="cancel">取 消</el-button>
                </div>
            </template>
        </el-dialog>
    </div>
</template>

<script setup name="ProductPlan">
import { listProductPlan4Audit, getProductPlan, delProductPlan, addProductPlan, auditProductPlan, exportProductPlan, submitProductPlan } from "@/api/mesPlan/productPlan";
import { getOrder } from "@/api/sale/order";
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
    }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询生产计划列表 */
function getList() {
    loading.value = true;
    listProductPlan4Audit(queryParams.value).then(response => {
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

function submitForm(pass) {
    form.value.auditStatus = pass;
    proxy.$refs["productPlanRef"].validate(valid => {
        if (valid) {
            form.value.mesProductPlanDetailList = mesProductPlanDetailList.value;
            if (form.value.id != null) {
                auditProductPlan(form.value).then(response => {
                    proxy.$modal.msgSuccess("已审核");
                    open.value = false;
                    getList();
                });
            }
        }
    });
}

/** 生产计划明细序号 */
function rowMesProductPlanDetailIndex({ row, rowIndex }) {
    row.index = rowIndex + 1;
}

getList();
</script>
