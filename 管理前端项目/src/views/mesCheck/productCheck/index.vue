<template>
    <div class="app-container">
        <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="68px">
            <el-form-item label="流水号" prop="serialNo">
                <el-input v-model="queryParams.serialNo" placeholder="请输入流水号" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="完工单号" prop="productFinishNo">
                <el-input v-model="queryParams.productFinishNo" placeholder="请输入完工单号" clearable
                    @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="计划编号" prop="productPlanId">
                <el-select v-model="queryParams.productPlanId" placeholder="请选择计划编号" clearable>
                    <el-option v-for="item in productPlanIdQuery" :key="item.dictValue" :label="item.dictLabel"
                        :value="item.dictValue" />
                </el-select>
            </el-form-item>
            <el-form-item label="作业名称" prop="productJobId">
                <el-input v-model="queryParams.productJobName" placeholder="请输入作业名称" clearable
                    @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="产品名称" prop="materialId">
                <el-select v-model="queryParams.materialId" placeholder="请选择产品名称" clearable>
                    <el-option v-for="item in materialIdQuery" :key="item.dictValue" :label="item.dictLabel"
                        :value="item.dictValue" />
                </el-select>
            </el-form-item>
            <el-form-item label="检验批次" prop="materialBatchNo">
                <el-input v-model="queryParams.materialBatchNo" placeholder="请输入检验批次" clearable
                    @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="生产日期" style="width: 308px">
                <el-date-picker v-model="daterangeProductDate" value-format="YYYY-MM-DD" type="daterange"
                    range-separator="-" start-placeholder="开始日期" end-placeholder="结束日期"></el-date-picker>
            </el-form-item>
            <el-form-item label="检验结果" prop="checkResult">
                <el-select v-model="queryParams.checkResult" placeholder="请选择检验结果" clearable>
                    <el-option v-for="dict in mes_check_result" :key="dict.value" :label="dict.label"
                        :value="dict.value" />
                </el-select>
            </el-form-item>
            <el-form-item label="检验人" prop="checkUser">
                <el-select v-model="queryParams.checkUser" placeholder="请选择检验人" clearable>
                    <el-option v-for="item in checkUserQuery" :key="item.dictValue" :label="item.dictLabel"
                        :value="item.dictValue" />
                </el-select>
            </el-form-item>
            <el-form-item label="检验时间" style="width: 308px">
                <el-date-picker v-model="daterangeCheckDate" value-format="YYYY-MM-DD" type="daterange"
                    range-separator="-" start-placeholder="开始日期" end-placeholder="结束日期"></el-date-picker>
            </el-form-item>
            <el-form-item>
                <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
                <el-button icon="Refresh" @click="resetQuery">重置</el-button>
            </el-form-item>
        </el-form>

        <el-row :gutter="10" class="mb8">
            <el-col :span="1.5">
                <el-button type="primary" plain icon="Plus" @click="handleAdd"
                    v-hasPermi="['mesCheck:productCheck:add']">新增
                </el-button>
            </el-col>
            <el-col :span="1.5">
                <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate"
                    v-hasPermi="['mesCheck:productCheck:edit']">修改
                </el-button>
            </el-col>
            <el-col :span="1.5">
                <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete"
                    v-hasPermi="['mesCheck:productCheck:remove']">删除
                </el-button>
            </el-col>
            <el-col :span="1.5">
                <el-button type="warning" plain icon="Download" @click="handleExport"
                    v-hasPermi="['mesCheck:productCheck:export']">导出
                </el-button>
            </el-col>
            <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>

        <el-table v-loading="loading" :data="productCheckList" @selection-change="handleSelectionChange">
            <el-table-column type="selection" width="55" align="center" />
            <el-table-column label="编号" align="center" prop="id" />
            <el-table-column label="流水号" align="center" prop="serialNo" />
            <el-table-column label="完工单号" align="center" prop="productFinishNo" />
            <el-table-column label="计划编号" align="center" prop="productPlanId" :formatter="productPlanIdFormat" />
            <el-table-column label="产线名称" align="center" prop="productLineId" :formatter="productLineIdFormat" />
            <el-table-column label="作业名称" align="center" prop="productJobName" />
            <el-table-column label="产品名称" align="center" prop="materialId" :formatter="materialIdFormat" />
            <el-table-column label="检验批次" align="center" prop="materialBatchNo" />
            <el-table-column label="生产日期" align="center" prop="productDate" width="180">
                <template #default="scope">
                    <span>{{ parseTime(scope.row.productDate, '{y}-{m}-{d}') }}</span>
                </template>
            </el-table-column>
            <el-table-column label="生产数量" align="center" prop="productQuantity" />
            <el-table-column label="检验项" align="center" prop="checkItemName" />
            <el-table-column label="抽检数量" align="center" prop="checkQuantity" />
            <el-table-column label="检验值" align="center" prop="checkValue" />
            <el-table-column label="阈值上限" align="center" prop="maxValue" />
            <el-table-column label="阈值下限" align="center" prop="minValue" />
            <el-table-column label="检验结果" align="center" prop="checkResult">
                <template #default="scope">
                    <dict-tag :options="mes_check_result" :value="scope.row.checkResult" />
                </template>
            </el-table-column>
            <el-table-column label="检验人" align="center" prop="checkUser" :formatter="checkUserFormat" />
            <el-table-column label="检验时间" align="center" prop="checkDate" width="180">
                <template #default="scope">
                    <span>{{ parseTime(scope.row.checkDate, '{y}-{m}-{d}') }}</span>
                </template>
            </el-table-column>
            <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
                <template #default="scope">
                    <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)"
                        v-hasPermi="['mesCheck:productCheck:edit']">修改
                    </el-button>
                    <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)"
                        v-hasPermi="['mesCheck:productCheck:remove']">删除
                    </el-button>
                </template>
            </el-table-column>
        </el-table>

        <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
            v-model:limit="queryParams.pageSize" @pagination="getList" />

        <!-- 添加或修改产品检验单对话框 -->
        <el-dialog :title="title" v-model="open" width="1000px" append-to-body>
            <el-form ref="productCheckRef" :model="form" :rules="rules" label-width="80px">
                <el-row>
                    <el-form-item label="流水号" prop="serialNo">
                        <el-input v-model="form.serialNo" placeholder="系统自动生成" disabled />
                    </el-form-item>

                    <el-form-item label="完工单号" prop="productFinishNo">
                        <el-input v-model="form.productFinishNo" placeholder="请选择完工单" disabled>
                            <template #append>
                                <el-button v-no-more-click @click="selectProductFinishSelectOpen()">选择</el-button>
                            </template>
                        </el-input>
                    </el-form-item>
                </el-row>

                <el-row>
                    <el-form-item label="作业名称" prop="productJobId">
                        <el-input v-model="form.productJobName" placeholder="请选择完工单" disabled />
                    </el-form-item>

                    <el-form-item label="产品名称" prop="materialId">
                        <el-input v-model="form.materialName" placeholder="请选择完工单" disabled />
                    </el-form-item>

                    <el-form-item label="产品型号" prop="materialModel">
                        <el-input v-model="form.materialModel" placeholder="请选择完工单" disabled />
                    </el-form-item>

                    <el-form-item label="产品规格" prop="materialSpecification">
                        <el-input v-model="form.materialSpecification" placeholder="请选择完工单" disabled />
                    </el-form-item>

                    <el-form-item label="产品单位" prop="materialUnit">
                        <el-input v-model="form.materialUnit" placeholder="请选择完工单" disabled />
                    </el-form-item>

                    <el-form-item label="检验批次" prop="materialBatchNo">
                        <el-input v-model="form.materialBatchNo" placeholder="请输入检验批次" disabled />
                    </el-form-item>
                </el-row>

                <el-row>
                    <el-form-item label="生产日期" prop="productDate">
                        <el-date-picker clearable v-model="form.productDate" type="date" value-format="YYYY-MM-DD"
                            placeholder="请选择生产日期" disabled />
                    </el-form-item>
                    <el-form-item label="生产数量" prop="productQuantity">
                        <el-input v-model="form.productQuantity" placeholder="请输入生产数量" disabled />
                    </el-form-item>
                    <el-form-item label="检验项" prop="checkStandardId">
                        <el-input v-model="form.checkItemName" placeholder="请选择检验项" disabled>
                            <template #append>
                                <el-button v-no-more-click @click="selectStandardSelectOpen()">选择</el-button>
                            </template>
                        </el-input>
                    </el-form-item>
                </el-row>

                <el-row>
                    <el-form-item label="抽检数量" prop="checkQuantity">
                        <el-input v-model="form.checkQuantity" placeholder="请输入抽检数量" />
                    </el-form-item>

                    <el-form-item label="阈值上限" prop="maxValue">
                        <el-input v-model="form.maxValue" placeholder="请输入阈值上限" disabled />
                    </el-form-item>
                    <el-form-item label="阈值下限" prop="minValue">
                        <el-input v-model="form.minValue" placeholder="请输入阈值下限" disabled />
                    </el-form-item>

                    <el-form-item label="检验值" prop="checkValue">
                        <el-input v-model="form.checkValue" placeholder="请输入检验值" />
                    </el-form-item>
                    <el-form-item label="检验结果" prop="checkResult">
                        <el-select v-model="form.checkResult" placeholder="请选择检验结果">
                            <el-option v-for="dict in mes_check_result" :key="dict.value" :label="dict.label"
                                :value="dict.value"></el-option>
                        </el-select>
                    </el-form-item>

                    <el-form-item label="备注" prop="remark">
                        <el-input type="textarea" v-model="form.remark" placeholder="请输入备注" disabled />
                    </el-form-item>
                </el-row>
            </el-form>
            <template #footer>
                <div class="dialog-footer">
                    <el-button type="primary" @click="submitForm">确 定</el-button>
                    <el-button @click="cancel">取 消</el-button>
                </div>
            </template>
        </el-dialog>

        <ProductFinishSelect :open="productFinishSelectOpen" @onCancel="handleProductFinishSelectCancel"
            @onSelected="handleProductFinishSelectSelected">
        </ProductFinishSelect>
        <StandardSelect :open="StandardSelectOpen" @onStandardCancel="handleStandardSelectCancel"
            @onStandardSelected="handleStandardSelectSelected" :materialId="form.materialId" :checkType="2">
        </StandardSelect>
    </div>
</template>

<script setup name="ProductCheck">
import { listProductCheck, getProductCheck, delProductCheck, addProductCheck, updateProductCheck, exportProductCheck } from "@/api/mesCheck/productCheck";
import { ElMessageBox } from 'element-plus';
import { getProductSchedule } from '@/api/mesPlan/productSchedule';

import ProductFinishSelect from "@/components/product/ProductFinishSelect";
import StandardSelect from '@/components/MesCheck/StandardSelect.vue';
const { proxy } = getCurrentInstance();
const productPlanIdQuery = ref([]);
proxy.getQueryData("query_plan").then(res => {
    productPlanIdQuery.value = res.data;
});
const productPlanIdFormat = (row, column) => {
    return proxy.selectDictLabel(productPlanIdQuery.value, row.productPlanId);
};
const productLineIdQuery = ref([]);
proxy.getQueryData("query_product_line").then(res => {
    productLineIdQuery.value = res.data;
});
const productLineIdFormat = (row, column) => {
    return proxy.selectDictLabel(productLineIdQuery.value, row.productLineId);
};
const materialIdQuery = ref([]);
proxy.getQueryData("query_material").then(res => {
    materialIdQuery.value = res.data;
});
const materialIdFormat = (row, column) => {
    return proxy.selectDictLabel(materialIdQuery.value, row.materialId);
};
const { mes_check_result } = proxy.useDict('mes_check_result');
const checkUserQuery = ref([]);
proxy.getQueryData("query_user").then(res => {
    checkUserQuery.value = res.data;
});
const checkUserFormat = (row, column) => {
    return proxy.selectDictLabel(checkUserQuery.value, row.checkUser);
};
const StandardSelectOpen = ref(false);
const handleStandardSelectCancel = () => {
    StandardSelectOpen.value = false;
};
const selectStandardSelectOpen = () => {
    StandardSelectOpen.value = true;
};
const handleStandardSelectSelected = (row) => {
    let standard = row[0];
    let f = form.value;

    f.checkStandardId = standard.id;
    f.checkItemName = standard.checkItemName;
    f.minValue = standard.minValue;
    f.maxValue = standard.maxValue;

    StandardSelectOpen.value = false;
};

const productFinishSelectOpen = ref(false);

const selectProductFinishSelectOpen = () => {
    productFinishSelectOpen.value = true;
};

const handleProductFinishSelectSelected = (row) => {
    let finish = row;
    let f = form.value;

    // 设置物料
    f.materialId = finish.materialId;
    f.materialName = finish.materialName;
    f.materialModel = finish.materialModel;
    f.materialSpecification = finish.materialSpecification;
    f.materialUnit = finish.materialUnit;

    // 设置完工单号
    f.productFinishId = finish.id;
    f.productFinishNo = finish.serialNo;
    f.materialBatchNo = finish.batchNo;

    getProductSchedule(finish.scheduleId).then(response => {
        let schedule = response.data;
        f.productDate = schedule.productDate;
        f.productQuantity = schedule.productQuantity;

        f.productPlanId = schedule.planId;
        f.productLineId = schedule.productLineId;
    });

    productFinishSelectOpen.value = false;
}

const handleProductFinishSelectCancel = () => {
    productFinishSelectOpen.value = false;
};
const productCheckList = ref([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref("");
const daterangeProductDate = ref([]);
const daterangeCheckDate = ref([]);

const data = reactive({
    form: {},
    queryParams: {
        pageNum: 1,
        pageSize: 10,
        serialNo: null,
        productFinishNo: null,
        productPlanId: null,
        productJobId: null,
        materialId: null,
        materialBatchNo: null,
        productDate: null,
        checkStandardId: null,
        checkResult: null,
        checkUser: null,
        checkDate: null,
    },
    rules: {
        productFinishNo: [
            { required: true, message: "完工单号不能为空", trigger: "blur" }
        ],
        checkStandardId: [
            { required: true, message: "检验项不能为空", trigger: "blur" }
        ],
        checkQuantity: [
            { required: true, message: "抽检数量不能为空", trigger: "blur" }
        ],
        checkValue: [
            { required: true, message: "检验值不能为空", trigger: "blur" }
        ],
        checkResult: [
            { required: true, message: "检验结果不能为空", trigger: "change" }
        ],
    }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询产品检验单列表 */
function getList() {
    loading.value = true;
    queryParams.value.params = {};
    if (null != daterangeProductDate && '' != daterangeProductDate) {
        queryParams.value.params["beginProductDate"] = daterangeProductDate.value[0];
        queryParams.value.params["endProductDate"] = daterangeProductDate.value[1];
    }
    if (null != daterangeCheckDate && '' != daterangeCheckDate) {
        queryParams.value.params["beginCheckDate"] = daterangeCheckDate.value[0];
        queryParams.value.params["endCheckDate"] = daterangeCheckDate.value[1];
    }
    listProductCheck(queryParams.value).then(response => {
        productCheckList.value = response.rows;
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
        productFinishId: null,
        productFinishNo: null,
        productPlanId: null,
        productScheduleId: null,
        productLineId: null,
        productJobId: null,
        materialId: null,
        materialBatchNo: null,
        productDate: null,
        productQuantity: null,
        checkStandardId: null,
        checkQuantity: null,
        checkValue: null,
        maxValue: null,
        minValue: null,
        checkResult: null,
        remark: null,
        checkUser: null,
        checkDate: null,
    };
    proxy.resetForm("productCheckRef");
}

/** 搜索按钮操作 */
function handleQuery() {
    queryParams.value.pageNum = 1;
    getList();
}

/** 重置按钮操作 */
function resetQuery() {
    daterangeProductDate.value = [];
    daterangeCheckDate.value = [];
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
    title.value = "添加产品检验单";
}

/** 修改按钮操作 */
function handleUpdate(row) {
    reset();
    const _id = row.id || ids.value
    getProductCheck(_id).then(response => {
        form.value = response.data;
        open.value = true;
        title.value = "修改产品检验单";
    });
}

function submitForm() {
    proxy.$refs["productCheckRef"].validate(valid => {
        if (valid) {
            if (form.value.id != null) {
                updateProductCheck(form.value).then(response => {
                    proxy.$modal.msgSuccess("修改成功");
                    open.value = false;
                    getList();
                });
            } else {
                addProductCheck(form.value).then(response => {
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
    proxy.$modal.confirm('是否确认删除产品检验单编号为"' + _ids + '"的数据项？').then(function () {
        return delProductCheck(_ids);
    }).then(() => {
        getList();
        proxy.$modal.msgSuccess("删除成功");
    }).catch(() => { });
}


/** 导出按钮操作 */
function handleExport() {
    ElMessageBox.confirm('是否确认导出所有产品检验单数据项?', "警告", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
    }).then(function () {
        return exportProductCheck(queryParams.value).then(res => {
            proxy.download(res.msg);
        });
    })
}

getList();
</script>
