<template>
    <div class="app-container">
        <el-form :model="queryParams" ref="queryFormRef" :inline="true" v-show="showSearch" label-width="68px">
            <el-form-item label="流水号" prop="serialNo">
                <el-input v-model="queryParams.serialNo" placeholder="请输入流水号" clearable
                    @keyup.enter.native="handleQuery" />
            </el-form-item>
            <el-form-item label="领料单号" prop="materialRequisitionNo">
                <el-input v-model="queryParams.materialRequisitionNo" placeholder="请输入领料单号" clearable
                    @keyup.enter.native="handleQuery" />
            </el-form-item>
            <el-form-item label="物料名称" prop="materialName">
                <el-input v-model="queryParams.materialName" placeholder="请输入物料物料名称" clearable
                    @keyup.enter.native="handleQuery" />
            </el-form-item>
            <el-form-item label="检验人" prop="checkUser">
                <el-select v-model="queryParams.checkUser" placeholder="请选择检验人" clearable filterable>
                    <el-option v-for="dict in checkUserOptions" :key="dict.dictValue" :label="dict.dictLabel"
                        :value="dict.dictValue" />
                </el-select>
            </el-form-item>
            <el-form-item label="检验时间">
                <el-date-picker v-model="daterangeCheckDate" style="width: 240px" value-format="yyyy-MM-dd"
                    type="daterange" range-separator="-" start-placeholder="开始日期"
                    end-placeholder="结束日期"></el-date-picker>
            </el-form-item>
            <el-form-item>
                <el-button type="primary" @click="handleQuery">搜索</el-button>
                <el-button @click="resetQuery">重置</el-button>
            </el-form-item>
        </el-form>

        <el-row :gutter="10" class="mb8">
            <el-col :span="1.5">
                <el-button type="primary" plain @click="handleAdd"
                    v-hasPermi="['mesCheck:materialCheck:add']">新增</el-button>
            </el-col>
            <el-col :span="1.5">
                <el-button type="success" plain :disabled="single" @click="handleUpdate"
                    v-hasPermi="['mesCheck:materialCheck:edit']">修改</el-button>
            </el-col>
            <el-col :span="1.5">
                <el-button type="danger" plain :disabled="multiple" @click="handleDelete"
                    v-hasPermi="['mesCheck:materialCheck:remove']">删除</el-button>
            </el-col>
        </el-row>

        <el-table v-loading="loading" :data="materialCheckList" @selection-change="handleSelectionChange">
            <el-table-column type="selection" align="center" />
            <el-table-column label="编号" align="center" prop="id" />
            <el-table-column label="流水号" align="center" prop="serialNo" />
            <el-table-column label="领料单号" align="center" prop="materialRequisitionNo" />
            <el-table-column label="物料名称" align="center" prop="materialName" />
            <el-table-column label="规格" align="center" prop="materialSpecification" />
            <el-table-column label="型号" align="center" prop="materialModel" />
            <el-table-column label="单位" align="center" prop="materialUnit" />
            <el-table-column label="需求数量" align="center" prop="requireQuantity" />
            <el-table-column label="已领数量" align="center" prop="receiveQuantity" />
            <el-table-column label="抽检数量" align="center" prop="checkQuantity" />
            <el-table-column label="检验项" align="center" prop="checkItemName" />
            <el-table-column label="标准值上限" align="center" prop="maxValue" />
            <el-table-column label="标准值下限" align="center" prop="minValue" />
            <el-table-column label="检验值" align="center" prop="checkValue" />
            <el-table-column label="检验结果" align="center" prop="checkResult" :formatter="checkResultFormat" />
            <el-table-column label="检验人" align="center" prop="checkUser" :formatter="checkUserFormat" />
            <el-table-column label="检验时间" align="center" prop="checkDate">
                <template #default="scope">
                    <span>{{ proxy.parseTime(scope.row.checkDate, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
                </template>
            </el-table-column>
            <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
                <template #default="scope">
                    <el-button type="text" @click="handleUpdate(scope.row)"
                        v-hasPermi="['mesCheck:materialCheck:edit']">修改</el-button>
                    <el-button type="text" @click="handleDelete(scope.row)"
                        v-hasPermi="['mesCheck:materialCheck:remove']">删除</el-button>
                </template>
            </el-table-column>
        </el-table>

        <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
            v-model:limit="queryParams.pageSize" @pagination="getList" />

        <!-- 添加或修改物料检验单对话框 -->
        <el-dialog :title="title" :model-value="open" width="800px" append-to-body>
            <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
                <el-form-item label="流水号" prop="serialNo">
                    <el-input v-model="form.serialNo" placeholder="-系统自动生成" disabled />
                </el-form-item>
                <el-form-item label="领料编号" prop="materialRequisitionNo">
                    <el-input v-model="form.materialRequisitionNo" readonly>
                        <template #append>
                            <el-button @click="handleSelectRequisition">选择</el-button></template>
                    </el-input>
                </el-form-item>
                <el-form-item label="物料名称" prop="materialId">
                    <el-select v-model="form.materialId" filterable placeholder="请选择" @change="handleChangeMaterial">
                        <el-option v-for="item in materialOpts" :key="item.value" :label="item.label"
                            :value="item.value">
                        </el-option>
                    </el-select>
                </el-form-item>
                <el-form-item label="需求数量" prop="requireQuantity">
                    <el-input v-model="form.requireQuantity" placeholder="" readonly />
                </el-form-item>
                <el-form-item label="已领数量" prop="receiveQuantity">
                    <el-input v-model="form.receiveQuantity" placeholder="" readonly />
                </el-form-item>
                <el-form-item label="抽检数量" prop="checkQuantity">
                    <el-input v-model.number="form.checkQuantity" placeholder="请输入抽检数量" />
                </el-form-item>
                <el-form-item label="检验标准" prop="checkItemName">
                    <el-input v-model="form.checkItemName" readonly>
                        <template #append><el-button slot="append"
                                @click="handleSelectStandard">选择</el-button></template>
                    </el-input>
                </el-form-item>
                <el-row>
                    <el-col :span="12">
                        <el-form-item label="阈值上限" prop="maxValue">
                            <el-input v-model="form.maxValue" placeholder="" disabled />
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="阈值下限" prop="minValue">
                            <el-input v-model="form.minValue" placeholder="" disabled />
                        </el-form-item>
                    </el-col>
                </el-row>
                <el-row>
                    <el-col :span="12">
                        <el-form-item label="检验值" prop="checkValue">
                            <el-input v-model="form.checkValue" placeholder="请输入检验值" />
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="检验结果" prop="checkResult">
                            <el-select v-model="form.checkResult" placeholder="请选择检验结果" clearable filterable>
                                <el-option v-for="dict in checkResultOptions" :key="dict.dictValue"
                                    :label="dict.dictLabel" :value="dict.dictValue"></el-option>
                            </el-select>
                        </el-form-item>
                    </el-col>
                </el-row>
                <el-form-item label="备注" prop="remark">
                    <el-input v-model="form.remark" type="textarea" placeholder="请输入内容" />
                </el-form-item>
            </el-form>
            <template #footer class="dialog-footer">
                <el-button type="primary" @click="submitForm">确 定</el-button>
                <el-button @click="cancel">取 消</el-button>
            </template>
        </el-dialog>

        <!--选择已领料未检验的领料单-->
        <RequisitionSelect status="2" :open="requisitionSelectOpen" @onSelected="handleRequisitionSelected"
            @onCancel="handleRequisitionCancel"></RequisitionSelect>
        <!--选择检测标准 checkType="1" 来料检查-->
        <StandardSelect :open="standardSelectOpen" :materialId="materialId" checkType="1"
            @onStandardCancel="handleStandardCancel" @onStandardSelected="handleStandardSelected" v-if="materialId">
        </StandardSelect>
    </div>
</template>

<script setup name="MaterialCheck">
import { listMaterialCheck, getMaterialCheck, delMaterialCheck, addMaterialCheck, updateMaterialCheck, exportMaterialCheck } from "@/api/mesCheck/materialCheck";
import { listStandard } from "@/api/mesCheck/standard";
import { getRequisitionApply } from "@/api/mesProduct/requisitionApply";
import StandardSelect from "@/components/MesCheck/StandardSelect";
import RequisitionSelect from "@/components/product/RequisitionSelect";

const { proxy } = getCurrentInstance();

const queryFormRef = ref(null);
const formRef = ref(null);

const materialRequisitionDetailList = ref([]);
const materialOpts = ref([]);
const requisitionSelectOpen = ref(false);
const materialRequisitionId = ref(null);
const standardSelectOpen = ref(false);
const standard = ref(null);
const materialId = ref(null);
const standardOpts = ref([]);
const loading = ref(true);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const showSearch = ref(true);
const total = ref(0);
const materialCheckList = ref([]);
const title = ref("");
const open = ref(false);
const checkResultOptions = ref([]);
const checkUserOptions = ref([]);
const daterangeCheckDate = ref([]);

const queryParams = ref({
    pageNum: 1,
    pageSize: 10,
    serialNo: null,
    materialRequisitionId: null,
    materialRequisitionNo: null,
    materialId: null,
    checkStandardId: null,
    requireQuantity: null,
    receiveQuantity: null,
    checkQuantity: null,
    checkValue: null,
    maxValue: null,
    minValue: null,
    checkResult: null,
    checkUser: null,
    checkDate: null
});

const form = ref({});

const rules = {
    materialRequisitionNo: [
        { required: true, message: "领料单号不能为空", trigger: "blur" }
    ],
    materialId: [
        { required: true, message: "物料名称不能为空", trigger: "blur" }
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
};

/** 选择领料单回调函数 */
const handleRequisitionSelected = (row) => {
    let f = form.value;

    // 设置物料信息
    f.materialRequisitionId = row.id;
    f.materialRequisitionNo = row.serialNo;
    materialRequisitionId.value = row.id;
    getMaterialOptions();
    requisitionSelectOpen.value = false;
};

/** 选择领料单按钮 */
const handleSelectRequisition = () => {
    requisitionSelectOpen.value = true;
};

/** 取消选择 */
const handleRequisitionCancel = () => {
    requisitionSelectOpen.value = false;
};

const getMaterialOptions = () => {
    getRequisitionApply(materialRequisitionId.value).then(res => {
        let list = res.data.mesMaterialRequisitionDetailList;
        materialRequisitionDetailList.value = res.data.mesMaterialRequisitionDetailList;
        materialOpts.value = [];
        list.forEach(element => {
            materialOpts.value.push({
                value: element.materialId,
                label: element.materialName,
            });
        });
    });
};

const handleChangeMaterial = (materialIdVal) => {
    if (materialIdVal) {
        materialId.value = materialIdVal;
        form.value.materialId = materialIdVal;
        for (let item of materialRequisitionDetailList.value) {
            if (item.materialId == materialIdVal) {
                form.value.requireQuantity = item.requireQuantity;
                form.value.receiveQuantity = item.receiveQuantity;
                break;
            }
        }
    }
};

/** 选择检测标准函数 */
const handleSelectStandard = () => {
    if (materialId.value) {
        standardSelectOpen.value = true;
    }
};

/** 取消选择检测标准函数 */
const handleStandardCancel = () => {
    standardSelectOpen.value = false;
};

/** 选择检测标准回调函数 */
const handleStandardSelected = (list) => {
    if (list && list.length > 0) {
        let standardVal = list[0];
        form.value.maxValue = standardVal.maxValue;
        form.value.minValue = standardVal.minValue;
        form.value.checkStandardId = standardVal.id;
        form.value.checkItemName = standardVal.checkItemName;
    }
    standardSelectOpen.value = false;
};

/** 查询物料检验标准列表 */
const getStandardOpts = (materialIdVal) => {
    listStandard({
        materialId: materialIdVal
    }).then(res => {
        let list = res.data;
        standardOpts.value = [];
        list.forEach(element => {
            standardOpts.value.push({
                value: element.id,
                label: element.title,
            });
        });
    });
};

/** 查询物料检验单列表 */
const getList = () => {
    loading.value = true;
    queryParams.value.params = {};
    if (null != daterangeCheckDate.value && '' != daterangeCheckDate.value) {
        queryParams.value.params["beginCheckDate"] = daterangeCheckDate.value[0];
        queryParams.value.params["endCheckDate"] = daterangeCheckDate.value[1];
    }
    listMaterialCheck(queryParams.value).then(response => {
        materialCheckList.value = response.rows;
        total.value = response.total;
        loading.value = false;
    });
};

proxy.getDicts("mes_check_result").then(response => {
    checkResultOptions.value = response.data;
});

proxy.getQueryData("query_user").then(res => {
    checkUserOptions.value = res.data;
});

const checkResultFormat = (row, column) => {
    return proxy.selectDictLabel(checkResultOptions.value, row.checkResult);
};

const checkUserFormat = (row, column) => {
    return proxy.selectDictLabel(checkUserOptions.value, row.checkUser);
};

/** 取消按钮 */
const cancel = () => {
    open.value = false;
    reset();
};

/** 表单重置 */
const reset = () => {
    form.value = {
        id: null,
        serialNo: null,
        materialRequisitionId: null,
        materialRequisitionNo: null,
        materialId: null,
        checkItemName: null,
        checkStandardId: null,
        requireQuantity: null,
        receiveQuantity: null,
        checkQuantity: null,
        checkValue: null,
        maxValue: null,
        minValue: null,
        checkResult: null,
        remark: null,
        checkUser: null,
        checkDate: null,
    };
    proxy.resetForm("formRef");
};

/** 搜索按钮操作 */
const handleQuery = () => {
    queryParams.value.pageNum = 1;
    getList();
};

/** 重置按钮操作 */
const resetQuery = () => {
    daterangeCheckDate.value = [];
    proxy.resetForm("queryFormRef");
    handleQuery();
};

/** 多选框选中数据 */
const handleSelectionChange = (selection) => {
    ids.value = selection.map(item => item.id);
    single.value = selection.length !== 1;
    multiple.value = !selection.length;
};

/** 新增按钮操作 */
const handleAdd = () => {
    reset();
    open.value = true;
    title.value = "添加物料检验单";
};

/** 修改按钮操作 */
const handleUpdate = (row) => {
    reset();
    const id = row.id || ids.value;
    getMaterialCheck(id).then(response => {
        form.value = response.data;
        materialRequisitionId.value = response.data.materialRequisitionId;
        getMaterialOptions();
        open.value = true;
        title.value = "修改物料检验单";
    });
};

/** 提交按钮 */
const submitForm = () => {
    proxy.$refs["formRef"].validate(valid => {
        if (valid) {
            if (form.value.id != null) {
                updateMaterialCheck(form.value).then(response => {
                    proxy.$modal.msgSuccess("修改成功");
                    open.value = false;
                    getList();
                });
            } else {
                addMaterialCheck(form.value).then(response => {
                    proxy.$modal.msgSuccess("新增成功");
                    open.value = false;
                    getList();
                });
            }
        }
    });
};

/** 删除按钮操作 */
const handleDelete = (row) => {
    const delIds = row.id || ids.value;
    proxy.$modal.confirm('是否确认删除物料检验单编号为"' + delIds + '"的数据项?').then(function () {
        return delMaterialCheck(delIds);
    }).then(() => {
        getList();
        proxy.$modal.msgSuccess("删除成功");
    }).catch(() => { });
};

/** 导出按钮操作 */
const handleExport = () => {
    const queryParamsVal = queryParams.value;
    proxy.$modal.confirm('是否确认导出所有物料检验单数据项?').then(function () {
        return exportMaterialCheck(queryParamsVal);
    }).then(response => {
        proxy.download(response.msg);
    }).catch(() => { });
};

getList();

</script>