<template>
    <div class="app-container">
        <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="92px">
            <el-form-item label="供应商名称" prop="name">
                <el-input v-model="queryParams.name" placeholder="请输入供应商名称" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="联系人" prop="contact">
                <el-input v-model="queryParams.contact" placeholder="请输入联系人" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="申请人" prop="applyUser">
                <el-select v-model="queryParams.applyUser" placeholder="请选择申请人" clearable>
                    <el-option v-for="item in applyUserQuery" :key="item.dictValue" :label="item.dictLabel"
                        :value="item.dictValue" />
                </el-select>
            </el-form-item>
            <el-form-item label="申请时间" style="width: 308px">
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

        <el-table v-loading="loading" :data="supplierList">
            <el-table-column label="编号" align="center" prop="id" />
            <el-table-column label="供应商名称" align="center" prop="name" />
            <el-table-column label="简称" align="center" prop="shortName" />
            <el-table-column label="公司地址" align="center" prop="addr" />
            <el-table-column label="联系人" align="center" prop="contact" />
            <el-table-column label="联系电话" align="center" prop="contactTel" />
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
                        v-hasPermi="['purchase:supplier:edit']">详细
                    </el-button>
                </template>
            </el-table-column>
        </el-table>

        <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
            v-model:limit="queryParams.pageSize" @pagination="getList" />

        <!-- 添加或审核入库申请对话框 -->
        <el-dialog :title="title" v-model="open" width="1000px" append-to-body>
            <el-form ref="supplierRef" :model="form" :rules="rules" label-width="92px">
                <el-row>
                    <el-form-item label="供应商编号" prop="supplierNo">
                        <el-input v-model="form.supplierNo" placeholder="请输入供应商编号" disabled/>
                    </el-form-item>
                    <el-form-item label="供应商名称" prop="name">
                        <el-input v-model="form.name" placeholder="请输入供应商名称" disabled/>
                    </el-form-item>
                    <el-form-item label="简称" prop="shortName">
                        <el-input v-model="form.shortName" placeholder="请输入简称" disabled/>
                    </el-form-item>
                    <el-form-item label="公司地址" prop="addr">
                        <el-input v-model="form.addr" placeholder="请输入公司地址" disabled/>
                    </el-form-item>
                    <el-form-item label="电话" prop="tel">
                        <el-input v-model="form.tel" placeholder="请输入电话" disabled/>
                    </el-form-item>
                    <el-form-item label="开户银行" prop="bank">
                        <el-input v-model="form.bank" placeholder="请输入开户银行" disabled/>
                    </el-form-item>
                    <el-form-item label="银行账号" prop="account">
                        <el-input v-model="form.account" placeholder="请输入银行账号" disabled/>
                    </el-form-item>
                    <el-form-item label="税号" prop="taxNo">
                        <el-input v-model="form.taxNo" placeholder="请输入税号" disabled/>
                    </el-form-item>
                    <el-form-item label="联系人" prop="contact">
                        <el-input v-model="form.contact" placeholder="请输入联系人" disabled/>
                    </el-form-item>
                    <el-form-item label="联系电话" prop="contactTel">
                        <el-input v-model="form.contactTel" placeholder="请输入联系电话" disabled/>
                    </el-form-item>
                </el-row>

                <el-row>
                    <el-form-item label="供应商分类" prop="type">
                        <el-select v-model="form.type" placeholder="请选择供应商分类" disabled>
                            <el-option v-for="dict in scm_supplier_type" :key="dict.value" :label="dict.label"
                                :value="dict.value"></el-option>
                        </el-select>
                    </el-form-item>
                    <el-form-item label="供应商等级" prop="level">
                        <el-select v-model="form.level" placeholder="请选择供应商等级" disabled>
                            <el-option v-for="dict in scm_supplier_level" :key="dict.value" :label="dict.label"
                                :value="dict.value"></el-option>
                        </el-select>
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
                </el-row>

                <el-form-item label="审核意见">
                    <editor v-model="form.auditComment" :min-height="192" />
                </el-form-item>
                <el-form-item label="备注" prop="remark">
                    <el-input v-model="form.remark" type="textarea" placeholder="请输入内容" disabled />
                </el-form-item>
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

<script setup name="Supplier">
import { listSupplier4Audit, getSupplier, auditSupplier } from "@/api/purchase/supplier";
import { ElMessageBox } from 'element-plus';
const { proxy } = getCurrentInstance();
const { scm_supplier_type } = proxy.useDict('scm_supplier_type');
const { scm_supplier_level } = proxy.useDict('scm_supplier_level');
const { sys_status_test } = proxy.useDict('sys_status_test');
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

const supplierList = ref([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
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
        name: null,
        contact: null,
        applyUser: null,
        applyTime: null,
        applyStatus: null,
        auditUser: null,
        auditTime: null,
        auditStatus: null,
    },
    rules: {}
});

const { queryParams, form, rules } = toRefs(data);

/** 查询供应商列表 */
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
    listSupplier4Audit(queryParams.value).then(response => {
        supplierList.value = response.rows;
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
        supplierNo: null,
        name: null,
        shortName: null,
        addr: null,
        tel: null,
        bank: null,
        account: null,
        taxNo: null,
        contact: null,
        contactTel: null,
        type: null,
        level: null,
        status: null,
        applyUser: null,
        applyTime: null,
        applyStatus: null,
        auditUser: null,
        auditTime: null,
        auditStatus: null,
        auditComment: null,
        remark: null,
    };
    proxy.resetForm("supplierRef");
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

/** 修改按钮操作 */
function handleUpdate(row) {
    reset();
    const _id = row.id || ids.value
    getSupplier(_id).then(response => {
        form.value = response.data;
        open.value = true;
        title.value = "审核入库申请";
    });
}

function submitForm(pass) {
    form.value.auditStatus = pass;
    proxy.$refs["supplierRef"].validate(valid => {
        if (valid) {
            if (form.value.id != null) {
                auditSupplier(form.value).then(response => {
                    proxy.$modal.msgSuccess("已审核");
                    open.value = false;
                    getList();
                });
            }
        }
    });
}

getList();
</script>
