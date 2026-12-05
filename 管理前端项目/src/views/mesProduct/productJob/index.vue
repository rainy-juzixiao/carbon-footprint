<template>
    <div class="app-container">
        <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="68px">
            <el-form-item label="作业名称" prop="name">
                <el-input v-model="queryParams.name" placeholder="请输入作业名称" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="开始时间" style="width: 308px">
                <el-date-picker v-model="daterangeStartTime" value-format="YYYY-MM-DD" type="daterange"
                    range-separator="-" start-placeholder="开始日期" end-placeholder="结束日期"></el-date-picker>
            </el-form-item>
            <el-form-item label="结束时间" style="width: 308px">
                <el-date-picker v-model="daterangeEndTime" value-format="YYYY-MM-DD" type="daterange"
                    range-separator="-" start-placeholder="开始日期" end-placeholder="结束日期"></el-date-picker>
            </el-form-item>
            <el-form-item label="作业状态" prop="status">
                <el-select v-model="queryParams.status" placeholder="请选择作业状态" clearable>
                    <el-option v-for="dict in product_job_status" :key="dict.value" :label="dict.label"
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
                    v-hasPermi="['mesProduct:productJob:add']">新增
                </el-button>
            </el-col>
            <el-col :span="1.5">
                <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate"
                    v-hasPermi="['mesProduct:productJob:edit']">修改
                </el-button>
            </el-col>
            <el-col :span="1.5">
                <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete"
                    v-hasPermi="['mesProduct:productJob:remove']">删除
                </el-button>
            </el-col>
            <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>

        <el-table v-loading="loading" :data="productJobList" @selection-change="handleSelectionChange">
            <el-table-column type="selection" width="55" align="center" />
            <el-table-column label="编号" align="center" prop="id" />
            <el-table-column label="作业名称" align="center" prop="name" />
            <el-table-column label="生产计划" align="center" prop="planNo" />
            <el-table-column label="计划排产" align="center" prop="scheduleNo" />
            <el-table-column label="产品" align="center" prop="productName" />
            <el-table-column label="型号" align="center" prop="materialModel" />
            <el-table-column label="规格" align="center" prop="materialSpecification" />
            <el-table-column label="单位" align="center" prop="materialUnit" />
            <el-table-column label="编码" align="center" prop="materialCode" />
            <el-table-column label="开始时间" align="center" prop="startTime" width="180">
                <template #default="scope">
                    <span>{{ parseTime(scope.row.startTime, '{y}-{m}-{d}') }}</span>
                </template>
            </el-table-column>
            <el-table-column label="结束时间" align="center" prop="endTime" width="180">
                <template #default="scope">
                    <span>{{ parseTime(scope.row.endTime, '{y}-{m}-{d}') }}</span>
                </template>
            </el-table-column>
            <el-table-column label="作业状态" align="center" prop="status">
                <template #default="scope">
                    <dict-tag :options="product_job_status" :value="scope.row.status" />
                </template>
            </el-table-column>
            <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
                <template #default="scope">
                    <el-button v-if="scope.row.status === '0'" link type="primary" @click="handleExecute(scope.row)"
                        v-hasPermi="['mesProduct:productJob:edit']">执行
                    </el-button>
                    <el-button v-if="scope.row.status === '1'" link type="primary" @click="handleFinish(scope.row)"
                        v-hasPermi="['mesProduct:productJob:edit']">完成
                    </el-button>
                    <el-button link type="primary" @click="handleUpdate(scope.row)"
                        v-hasPermi="['mesProduct:productJob:edit']">修改
                    </el-button>
                    <el-button v-if="scope.row.status === '0'" link type="primary"
                        @click="handleDelete(scope.row)" v-hasPermi="['mesProduct:productJob:remove']">删除
                    </el-button>
                </template>
            </el-table-column>
        </el-table>

        <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
            v-model:limit="queryParams.pageSize" @pagination="getList" />

        <!-- 添加或修改作业装配对话框 -->
        <el-dialog :title="title" v-model="open" width="1000px" append-to-body>
            <el-form ref="productJobRef" :model="form" :rules="rules" label-width="80px">
                <el-row>
                    <el-form-item label="作业名称" prop="name">
                        <el-input v-model="form.name" placeholder="请输入作业名称" />
                    </el-form-item>
                    <el-form-item label="生产计划" prop="planId">
                        <el-input v-model="form.planNo" placeholder="请选择生产计划" disabled>
                            <template #append>
                                <el-button v-no-more-click @click="selectProductScheduleSelectOpen()">选择</el-button>
                            </template>
                        </el-input>
                    </el-form-item>
                </el-row>
                <el-row>
                    <el-form-item label="产品" prop="productName">
                        <el-input v-model="form.productName" placeholder="请选择生产计划" disabled />
                    </el-form-item>
                    <el-form-item label="型号" prop="materialModel">
                        <el-input v-model="form.materialModel" placeholder="请选择生产计划" disabled />
                    </el-form-item>
                    <el-form-item label="规格" prop="materialSpecification">
                        <el-input v-model="form.materialSpecification" placeholder="请选择生产计划" disabled />
                    </el-form-item>
                    <el-form-item label="单位" prop="materialUnit">
                        <el-input v-model="form.materialUnit" placeholder="请选择生产计划" disabled />
                    </el-form-item>
                    <el-form-item label="编码" prop="materialCode">
                        <el-input v-model="form.materialCode" placeholder="请选择生产计划" disabled />
                    </el-form-item>
                </el-row>
                <el-row>
                    <el-form-item label="排产时间" prop="productDate">
                        <el-date-picker clearable v-model="form.productDate" type="date"
                            value-format="YYYY-MM-DD HH:MM:ss" placeholder="请选择生产计划" disabled />
                    </el-form-item>
                    <el-form-item label="开始时间" prop="startTime">
                        <el-date-picker clearable v-model="form.startTime" type="date"
                            value-format="YYYY-MM-DD HH:MM:ss" placeholder="请选择开始时间" />
                    </el-form-item>
                    <el-form-item label="结束时间" prop="endTime">
                        <el-date-picker clearable v-model="form.endTime" type="date" value-format="YYYY-MM-DD HH:MM:ss"
                            placeholder="请选择结束时间" />
                    </el-form-item>
                </el-row>
                <el-row>
                    <el-form-item label="生产数量" prop="productQuantity">
                        <el-input v-model="form.productQuantity" placeholder="请输入生产数量" />
                    </el-form-item>
                    <el-form-item label="作业状态" prop="status">
                        <el-select v-model="form.status" placeholder="请选择作业状态" disabled>
                            <el-option v-for="dict in product_job_status" :key="dict.value" :label="dict.label"
                                :value="dict.value"></el-option>
                        </el-select>
                    </el-form-item>

                    <el-form-item label="备注" prop="remark">
                        <el-input v-model="form.remark" type="textarea" placeholder="请输入备注" />
                    </el-form-item>
                </el-row>

                <el-divider content-position="center">生产作业物料信息</el-divider>
                <el-table :data="mesProductJobMaterialList" :row-class-name="rowMesProductJobMaterialIndex"
                    @selection-change="handleMesProductJobMaterialSelectionChange" ref="mesProductJobMaterial">
                    <el-table-column type="selection" width="50" align="center" />
                    <el-table-column label="序号" align="center" prop="index" width="50" />
                    <el-table-column label="物料" prop="materialName" width="200">
                        <template #default="scope">
                            <el-input v-model="scope.row.materialName" placeholder="请选择物料" disabled />
                        </template>
                    </el-table-column>
                    <el-table-column label="型号" prop="materialModel" width="150">
                        <template #default="scope">
                            <el-input v-model="scope.row.materialModel" placeholder="请选择物料" disabled />
                        </template>
                    </el-table-column>
                    <el-table-column label="规格" prop="materialSpecification" width="150">
                        <template #default="scope">
                            <el-input v-model="scope.row.materialSpecification" placeholder="请选择物料" disabled />
                        </template>
                    </el-table-column>
                    <el-table-column label="单位" prop="materialUnit" width="150">
                        <template #default="scope">
                            <el-input v-model="scope.row.materialUnit" placeholder="请选择物料" disabled />
                        </template>
                    </el-table-column>
                    <el-table-column label="编码" prop="materialCode" width="150">
                        <template #default="scope">
                            <el-input v-model="scope.row.materialCode" placeholder="请选择物料" disabled />
                        </template>
                    </el-table-column>
                    <el-table-column label="消耗数量" prop="usageQuantity" width="150">
                        <template #default="scope">
                            <el-input v-model="scope.row.usageQuantity" placeholder="请输入消耗数量" />
                        </template>
                    </el-table-column>
                    <el-table-column label="生产作业物料信息" prop="detailRemark" width="150">
                        <template #default="scope">
                            <el-input v-model="scope.row.detailRemark" placeholder="请输入生产作业物料信息" />
                        </template>
                    </el-table-column>
                </el-table>
            </el-form>
            <template #footer>
                <div class="dialog-footer">
                    <!-- 在状态为未执行时才可显示修改按钮 -->
                    <el-button type="primary" @click="submitForm" v-if="form.status === '0'">确 定</el-button>
                    <el-button @click="cancel">取 消</el-button>
                </div>
            </template>
        </el-dialog>
        <ProductScheduleSelect :open="ProductScheduleSelectOpen" @onCancel="handleProductScheduleSelectCancel"
            @onSelected="handleProductScheduleSelectSelected">
        </ProductScheduleSelect>
    </div>
</template>

<script setup name="ProductJob">
import { listProductJob, getProductJob, delProductJob, addProductJob, updateProductJob, updateProductJobStatus } from "@/api/mesProduct/productJob";
import { getProductSchedule } from '@/api/mesPlan/productSchedule'
import ProductScheduleSelect from '@/components/product/ProductScheduleSelect.vue';
const { proxy } = getCurrentInstance();
const { product_job_status } = proxy.useDict('product_job_status');
const ProductScheduleSelectOpen = ref(false);
const handleProductScheduleSelectCancel = () => {
    ProductScheduleSelectOpen.value = false;
};
const selectProductScheduleSelectOpen = () => {
    ProductScheduleSelectOpen.value = true;
};
const handleProductScheduleSelectSelected = (row) => {
    let schedule = row;
    let f = form.value;
    f.productId = schedule.materialId;
    f.productName = schedule.materialName;
    f.materialModel = schedule.materialModel;
    f.materialSpecification = schedule.materialSpecification;
    f.materialUnit = schedule.materialUnit;
    f.materialCode = schedule.materialCode;
    f.planId = schedule.planId;
    f.planNo = schedule.planNo;
    f.productDate = schedule.productDate;

    getProductSchedule(schedule.id).then(response => {
        console.log(response);

        let materialList = response.data.mesProductScheduleMaterialList;

        let list = [];

        materialList.forEach(material => {
            list.push({
                materialId: material.id,
                materialName: material.materialName,
                materialUnit: material.materialUnit,
                materialSpecification: material.materialSpecification,
                materialModel: material.materialModel,
                materialCode: material.materialCode
            });
        });

        mesProductJobMaterialList.value = list;
    });

    ProductScheduleSelectOpen.value = false;
};

const productJobList = ref([]);
const mesProductJobMaterialList = ref([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
const checkedMesProductJobMaterial = ref([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref("");
const daterangeStartTime = ref([]);
const daterangeEndTime = ref([]);

const data = reactive({
    form: {},
    queryParams: {
        pageNum: 1,
        pageSize: 10,
        name: null,
        startTime: null,
        endTime: null,
        status: null,
    },
    rules: {
        name: [
            { required: true, message: "作业名称不能为空", trigger: "blur" }
        ],
        productQuantity: [
            { required: true, message: "生产数量不能为空", trigger: "blur" }
        ],
    }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询作业装配列表 */
function getList() {
    loading.value = true;
    queryParams.value.params = {};
    if (null != daterangeStartTime && '' != daterangeStartTime) {
        queryParams.value.params["beginStartTime"] = daterangeStartTime.value[0];
        queryParams.value.params["endStartTime"] = daterangeStartTime.value[1];
    }
    if (null != daterangeEndTime && '' != daterangeEndTime) {
        queryParams.value.params["beginEndTime"] = daterangeEndTime.value[0];
        queryParams.value.params["endEndTime"] = daterangeEndTime.value[1];
    }
    listProductJob(queryParams.value).then(response => {
        productJobList.value = response.rows;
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
        name: null,
        planId: null,
        scheduleId: null,
        productId: null,
        startTime: null,
        endTime: null,
        productQuantity: null,
        status: null,
        remark: null,
    };
    mesProductJobMaterialList.value = [];
    proxy.resetForm("productJobRef");
}

/** 搜索按钮操作 */
function handleQuery() {
    queryParams.value.pageNum = 1;
    getList();
}

/** 重置按钮操作 */
function resetQuery() {
    daterangeStartTime.value = [];
    daterangeEndTime.value = [];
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
    title.value = "添加作业装配";
}

/** 执行按钮操作 */
function handleExecute(row) {
    row.status = '1';
    updateProductJobStatus(row).then(() => {
        proxy.$modal.msgSuccess("提交完成");
        getList();
    });
}

/** 完成按钮操作 */
function handleFinish(row) {
    row.status = '2';
    updateProductJobStatus(row).then(() => {
        proxy.$modal.msgSuccess("提交完成");
        getList();
    });
}

/** 修改按钮操作 */
function handleUpdate(row) {
    reset();
    const _id = row.id || ids.value;
    getProductJob(_id).then(response => {
        form.value = response.data;
        let f = form.value;
        getProductSchedule(f.scheduleId).then(response => {
            // 通过计划排产获取物料信息
            let schedule = response.data;
            let materialList = response.data.mesProductScheduleMaterialList;

            f.productDate = schedule.productDate;

            let list = [];

            materialList.forEach(material => {
                list.push({
                    materialId: material.id,
                    materialName: material.materialName,
                    materialUnit: material.materialUnit,
                    materialSpecification: material.materialSpecification,
                    materialModel: material.materialModel,
                    materialCode: material.materialCode
                });
            });

            mesProductJobMaterialList.value = list;
            open.value = true;
            title.value = "修改作业装配";
        });
    });
}

function submitForm() {
    proxy.$refs["productJobRef"].validate(valid => {
        if (valid) {
            form.value.mesProductJobMaterialList = mesProductJobMaterialList.value;
            if (form.value.id != null) {
                updateProductJob(form.value).then(response => {
                    proxy.$modal.msgSuccess("修改成功");
                    open.value = false;
                    getList();
                });
            } else {
                addProductJob(form.value).then(response => {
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
    proxy.$modal.confirm('是否确认删除作业装配编号为"' + _ids + '"的数据项？').then(function () {
        return delProductJob(_ids);
    }).then(() => {
        getList();
        proxy.$modal.msgSuccess("删除成功");
    }).catch(() => { });
}

/** 生产作业物料序号 */
function rowMesProductJobMaterialIndex({ row, rowIndex }) {
    row.index = rowIndex + 1;
}

/** 复选框选中数据 */
function handleMesProductJobMaterialSelectionChange(selection) {
    checkedMesProductJobMaterial.value = selection.map(item => item.index)
}

getList();
</script>
