<template>
    <div class="app-container">
        <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="68px">
            <el-form-item label="申请单号" prop="applyNo">
                <el-input v-model="queryParams.applyNo" placeholder="请输入申请单号" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="计划单号" prop="planNo">
                <el-input v-model="queryParams.planNo" placeholder="请输入计划单号" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="申请类型" prop="applyType">
                <el-select v-model="queryParams.applyType" placeholder="请选择申请类型" clearable>
                    <el-option v-for="dict in wms_apply_type" :key="dict.value" :label="dict.label"
                        :value="dict.value" />
                </el-select>
            </el-form-item>
            <el-form-item label="申请人" prop="applyUser">
                <el-select v-model="queryParams.applyUser" placeholder="请选择申请人" clearable>
                    <el-option v-for="item in applyUserQuery" :key="item.dictValue" :label="item.dictLabel"
                        :value="item.dictValue" />
                </el-select>
            </el-form-item>
            <el-form-item label="申请日期" style="width: 308px">
                <el-date-picker v-model="daterangeApplyTime" value-format="YYYY-MM-DD" type="daterange"
                    range-separator="-" start-placeholder="开始日期" end-placeholder="结束日期"></el-date-picker>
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
            <el-form-item label="审核时间" style="width: 308px">
                <el-date-picker v-model="daterangeAuditTime" value-format="YYYY-MM-DD" type="daterange"
                    range-separator="-" start-placeholder="开始日期" end-placeholder="结束日期"></el-date-picker>
            </el-form-item>
            <el-form-item label="审核状态" prop="auditStatus">
                <el-select v-model="queryParams.auditStatus" placeholder="请选择审核状态" clearable>
                    <el-option v-for="dict in audit_status" :key="dict.value" :label="dict.label" :value="dict.value" />
                </el-select>
            </el-form-item>
            <el-form-item>
                <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
                <el-button icon="Refresh" @click="resetQuery">重置</el-button>
            </el-form-item>
        </el-form>

        <el-table v-loading="loading" :data="applyList" @selection-change="handleSelectionChange">
            <el-table-column type="selection" width="55" align="center" />
            <el-table-column label="编号" align="center" prop="id" />
            <el-table-column label="申请单号" align="center" prop="applyNo" />
            <el-table-column label="计划单号" align="center" prop="planNo" />
            <el-table-column label="申请类型" align="center" prop="applyType">
                <template #default="scope">
                    <dict-tag :options="wms_apply_type" :value="scope.row.applyType" />
                </template>
            </el-table-column>
            <el-table-column label="补货单号" align="center" prop="replenishNo" />
            <el-table-column label="申请人" align="center" prop="applyUser" :formatter="applyUserFormat" />
            <el-table-column label="申请日期" align="center" prop="applyTime" width="180">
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
                        v-hasPermi="['purchase:apply:edit']">详细
                    </el-button>
                </template>
            </el-table-column>
        </el-table>

        <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
            v-model:limit="queryParams.pageSize" @pagination="getList" />

        <!-- 添加或修改采购申请对话框 -->
        <el-dialog :title="title" v-model="open" width="1000px" append-to-body>
            <el-form ref="applyRef" :model="form" :rules="rules" label-width="80px">
                <el-row>
                    <el-form-item label="申请单号" prop="applyNo">
                        <el-input v-model="form.applyNo" placeholder="请输入申请单号" disabled />
                    </el-form-item>
                    <el-form-item label="申请类型" prop="applyType">
                        <el-select v-model="form.applyType" placeholder="请选择申请类型" disabled>
                            <el-option v-for="dict in wms_apply_type" :key="dict.value" :label="dict.label"
                                :value="dict.value"></el-option>
                        </el-select>
                    </el-form-item>
                </el-row>
                <el-row>
                    <el-form-item label="计划单号" prop="planNo">
                        <el-input v-model="form.planNo" placeholder="请输入计划单号" disabled />
                    </el-form-item>
                    <el-form-item label="补货单号" prop="replenishNo">
                        <el-input v-model="form.replenishNo" placeholder="请输入补货单号" disabled />
                    </el-form-item>
                </el-row>
                <el-row>
                    <el-form-item label="申请人" prop="applyUser">
                        <el-select v-model="form.applyUser" placeholder="请选择申请人" clearable disabled>
                            <el-option v-for="item in applyUserQuery" :key="item.dictValue" :label="item.dictLabel"
                                :value="item.dictValue" />
                        </el-select>
                    </el-form-item>
                    <el-form-item label="申请日期" prop="applyTime">
                        <el-date-picker clearable v-model="form.applyTime" type="date" value-format="YYYY-MM-DD"
                            placeholder="请选择申请日期" disabled />
                    </el-form-item>
                    <el-form-item label="申请状态" prop="applyStatus">
                        <el-select v-model="form.applyStatus" placeholder="请选择申请状态" disabled>
                            <el-option v-for="dict in apply_status" :key="dict.value" :label="dict.label"
                                :value="dict.value"></el-option>
                        </el-select>
                    </el-form-item>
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
                </el-row>
                <el-form-item label="审核意见">
                    <editor v-model="form.auditComment" :min-height="192" />
                </el-form-item>
                <el-form-item label="备注" prop="remark">
                    <el-input v-model="form.remark" placeholder="请输入备注" disabled />
                </el-form-item>
                <el-divider content-position="center">采购申请明细信息</el-divider>
                <el-table :data="scmPurchaseApplyDetailList" :row-class-name="rowScmPurchaseApplyDetailIndex"
                    @selection-change="handleScmPurchaseApplyDetailSelectionChange" ref="scmPurchaseApplyDetail">
                    <el-table-column type="selection" width="50" align="center" />
                    <el-table-column label="序号" align="center" prop="index" width="50" />
                    <el-table-column label="物料" prop="materialId" width="300">
                        <template #default="scope">
                            <el-form-item :prop="'scmPurchaseApplyDetailList.' + scope.$index + '.materialId'"
                                :rules="rules.materialId">
                                <el-input v-model="scope.row.materialName" placeholder="请选择物料" disabled>
                                    <template #append>
                                        <el-button v-no-more-click disabled
                                            @click="selectScmPurchaseApplyDetailMaterialIdOpen(scope.$index)">选择</el-button>
                                    </template>
                                </el-input>
                            </el-form-item>
                        </template>
                    </el-table-column>
                    <el-table-column label="物料规格" prop="price" width="150">
                        <template #default="scope">
                            <el-input v-model="scope.row.materialSpecification" placeholder="请输入物料规格" disabled />
                        </template>
                    </el-table-column>
                    <el-table-column label="物料型号" prop="price" width="150">
                        <template #default="scope">
                            <el-input v-model="scope.row.materialModel" placeholder="请输入物料型号" disabled />
                        </template>
                    </el-table-column>
                    <el-table-column label="物料单位" prop="price" width="150">
                        <template #default="scope">
                            <el-input v-model="scope.row.materialUnit" placeholder="请输入物料单位" disabled />
                        </template>
                    </el-table-column>
                    <el-table-column label="物料编码" prop="price" width="150">
                        <template #default="scope">
                            <el-input v-model="scope.row.materialCode" placeholder="请输入物料编码" disabled />
                        </template>
                    </el-table-column>
                    <el-table-column label="单价" prop="price" width="150">
                        <template #default="scope">
                            <el-input v-model="scope.row.price" placeholder="请输入单价" disabled />
                        </template>
                    </el-table-column>
                    <el-table-column label="采购数量" prop="quantity" width="150">
                        <template #default="scope">
                            <el-input v-model="scope.row.quantity" placeholder="请输入采购数量" disabled />
                        </template>
                    </el-table-column>
                    <el-table-column label="需求数量" prop="requireQuantity" width="150">
                        <template #default="scope">
                            <el-input v-model="scope.row.requireQuantity" placeholder="请输入需求数量" disabled />
                        </template>
                    </el-table-column>
                    <el-table-column label="需求日期" prop="requireDate" width="240">
                        <template #default="scope">
                            <el-date-picker clearable v-model="scope.row.requireDate" type="date"
                                value-format="YYYY-MM-DD" placeholder="请选择需求日期" disabled />
                        </template>
                    </el-table-column>
                    <el-table-column label="备注" prop="detailRemark" width="150">
                        <template #default="scope">
                            <el-input v-model="scope.row.detailRemark" placeholder="请输入备注" disabled />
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
        <MaterialSelect :open="scmPurchaseApplyDetailMaterialIdOpen"
            @onCancel="handleScmPurchaseApplyDetailMaterialIdCancel"
            @onSelected="handleScmPurchaseApplyDetailMaterialIdSelected">
        </MaterialSelect>
    </div>
</template>

<script setup name="Apply">
import { listApply4Audit, getApply, auditApply } from "@/api/purchase/apply";
import MaterialSelect from "@/components/Material/MaterialSelect";
const { proxy } = getCurrentInstance();
const { wms_apply_type } = proxy.useDict('wms_apply_type');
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
const scmPurchaseApplyDetailMaterialIdOpen = ref(false);
const scmPurchaseApplyDetailMaterialIdIndex = ref(0);
const handleScmPurchaseApplyDetailMaterialIdCancel = () => {
    scmPurchaseApplyDetailMaterialIdOpen.value = false;
};
const selectScmPurchaseApplyDetailMaterialIdOpen = (index) => {
    scmPurchaseApplyDetailMaterialIdIndex.value = index;
    scmPurchaseApplyDetailMaterialIdOpen.value = true;
};
const handleScmPurchaseApplyDetailMaterialIdSelected = (row) => {
    scmPurchaseApplyDetailMaterialIdOpen.value = false;
};

const applyList = ref([]);
const scmPurchaseApplyDetailList = ref([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
const checkedScmPurchaseApplyDetail = ref([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref("");
const daterangeApplyTime = ref([]);
const daterangeAuditTime = ref([]);

const data = reactive({
    form: {},
    queryParams: {
        pageNum: 1,
        pageSize: 10,
        applyNo: null,
        planNo: null,
        applyType: null,
        applyUser: null,
        applyTime: null,
        applyStatus: null,
        auditUser: null,
        auditTime: null,
        auditStatus: null,
    },
    rules: {
    }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询采购申请列表 */
function getList() {
    loading.value = true;
    queryParams.value.params = {};
    if (null != daterangeApplyTime && '' != daterangeApplyTime) {
        queryParams.value.params["beginApplyTime"] = daterangeApplyTime.value[0];
        queryParams.value.params["endApplyTime"] = daterangeApplyTime.value[1];
    }
    if (null != daterangeAuditTime && '' != daterangeAuditTime) {
        queryParams.value.params["beginAuditTime"] = daterangeAuditTime.value[0];
        queryParams.value.params["endAuditTime"] = daterangeAuditTime.value[1];
    }
    listApply4Audit(queryParams.value).then(response => {
        applyList.value = response.rows;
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
        applyNo: null,
        planId: null,
        planNo: null,
        applyType: null,
        replenishId: null,
        replenishNo: null,
        applyUser: null,
        applyTime: null,
        applyStatus: null,
        auditUser: null,
        auditTime: null,
        auditStatus: null,
        auditComment: null,
        remark: null,
    };
    scmPurchaseApplyDetailList.value = [];
    proxy.resetForm("applyRef");
}

/** 搜索按钮操作 */
function handleQuery() {
    queryParams.value.pageNum = 1;
    getList();
}

/** 重置按钮操作 */
function resetQuery() {
    daterangeApplyTime.value = [];
    daterangeAuditTime.value = [];
    proxy.resetForm("queryRef");
    handleQuery();
}

// 多选框选中数据
function handleSelectionChange(selection) {
    ids.value = selection.map(item => item.id);
    single.value = selection.length != 1;
    multiple.value = !selection.length;
}

/** 修改按钮操作 */
function handleUpdate(row) {
    reset();
    const _id = row.id || ids.value
    getApply(_id).then(response => {
        form.value = response.data;
        scmPurchaseApplyDetailList.value = response.data.scmPurchaseApplyDetailList;
        open.value = true;
        title.value = "修改采购申请";
    });
}

function submitForm(pass) {
    form.value.auditStatus = pass;
    proxy.$refs["applyRef"].validate(valid => {
        if (valid) {
            form.value.scmPurchaseApplyDetailList = scmPurchaseApplyDetailList.value;
            if (form.value.id != null) {
                auditApply(form.value).then(() => {
                    proxy.$modal.msgSuccess("已审核");
                    open.value = false;
                    getList();
                });
            }
        }
    });
}

/** 采购申请明细序号 */
function rowScmPurchaseApplyDetailIndex({ row, rowIndex }) {
    row.index = rowIndex + 1;
}

/** 复选框选中数据 */
function handleScmPurchaseApplyDetailSelectionChange(selection) {
    checkedScmPurchaseApplyDetail.value = selection.map(item => item.index)
}

getList();
</script>
