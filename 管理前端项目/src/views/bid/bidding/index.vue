<template>
    <div class="app-container">
        <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="92px">
            <el-form-item label="投招标标题" prop="bidTitle">
                <el-input v-model="queryParams.bidTitle" placeholder="请输入投招标标题" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="发布者" prop="bidPublisher">
                <el-input v-model="queryParams.bidPublisher" placeholder="请输入发布者" clearable
                    @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="发布分类" prop="category">
                <el-select v-model="queryParams.category" placeholder="请选择发布分类" clearable>
                    <el-option v-for="dict in bid_category" :key="dict.value" :label="dict.label" :value="dict.value" />
                </el-select>
            </el-form-item>
            <el-form-item label="开始时间" style="width: 308px">
                <el-date-picker v-model="daterangeBeginDate" value-format="YYYY-MM-DD" type="daterange"
                    range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期"></el-date-picker>
            </el-form-item>
            <el-form-item>
                <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
                <el-button icon="Refresh" @click="resetQuery">重置</el-button>
            </el-form-item>
        </el-form>

        <el-row :gutter="10" class="mb8">
            <el-col :span="1.5">
                <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['bid:bidding:add']">新增
                </el-button>
            </el-col>
            <el-col :span="1.5">
                <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate"
                    v-hasPermi="['bid:bidding:edit']">修改
                </el-button>
            </el-col>
            <el-col :span="1.5">
                <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete"
                    v-hasPermi="['bid:bidding:remove']">删除
                </el-button>
            </el-col>
            <el-col :span="1.5">
                <el-button type="warning" plain icon="Download" @click="handleExport"
                    v-hasPermi="['bid:bidding:export']">导出
                </el-button>
            </el-col>
            <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>

        <el-table v-loading="loading" :data="biddingList" @selection-change="handleSelectionChange">
            <el-table-column type="selection" width="55" align="center" />
            <el-table-column label="No." align="center" type="index" />
            <el-table-column label="投招标标题" align="center" prop="bidTitle" />
            <el-table-column label="发布时间" align="center" prop="bidPublishDatetime" width="180">
                <template #default="scope">
                    <span>{{ parseTime(scope.row.bidPublishDatetime, '{y}-{m}-{d}') }}</span>
                </template>
            </el-table-column>
            <el-table-column label="发布者" align="center" prop="bidPublisher" />
            <el-table-column label="发布分类" align="center" prop="category">
                <template #default="scope">
                    <dict-tag :options="bid_category" :value="parseInt(scope.row.category)" />
                </template>
            </el-table-column>
            <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
                <template #default="scope">
                    <el-button link type="primary" @click="showBiddingEnterprise(scope.row)"
                        v-hasPermi="['bid:bidding:edit']">查看投标企业
                    </el-button>
                    <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)"
                        v-hasPermi="['bid:bidding:edit']">修改
                    </el-button>
                    <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)"
                        v-hasPermi="['bid:bidding:remove']">删除
                    </el-button>
                </template>
            </el-table-column>
        </el-table>

        <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
            v-model:limit="queryParams.pageSize" @pagination="getList" />

        <!-- 添加或修改招投标对话框 -->
        <el-dialog :title="title" v-model="open" width="1000px" append-to-body>
            <el-form ref="biddingRef" :model="form" :rules="rules" label-width="92px">
                <el-form-item label="标题" prop="bidTitle">
                    <el-input v-model="form.bidTitle" placeholder="请输入标题" />
                </el-form-item>
                <el-form-item label="发布者" prop="bidPublisher">
                    <el-input v-model="form.bidPublisher" placeholder="请输入发布者" />
                </el-form-item>
                <el-form-item label="发布分类" prop="category">
                    <el-select v-model="form.category" placeholder="请选择发布分类">
                        <el-option v-for="dict in bid_category" :key="dict.value" :label="dict.label"
                            :value="parseInt(dict.value)"></el-option>
                    </el-select>
                </el-form-item>
                <el-form-item label="招投标内容">
                    <editor v-model="form.bidContent" :min-height="192" />
                </el-form-item>

                <el-form-item label="发布时间" prop="bidPublishDatetime">
                    <el-date-picker clearable v-model="form.bidPublishDatetime" type="date" value-format="YYYY-MM-DD"
                        placeholder="请选择发布时间" />
                </el-form-item>

                <el-row>
                    <el-form-item label="开始时间" prop="beginDate">
                        <el-date-picker clearable v-model="form.beginDate" type="date" value-format="YYYY-MM-DD"
                            placeholder="请选择开始时间" />
                    </el-form-item>
                    <el-form-item label="结束时间" prop="endDate">
                        <el-date-picker clearable v-model="form.endDate" type="date" value-format="YYYY-MM-DD"
                            placeholder="请选择结束时间" />
                    </el-form-item>
                </el-row>
                <el-form-item label="状态" prop="status">
                    <el-select v-model="form.status" placeholder="请选择状态">
                        <el-option v-for="dict in enterprisebidding_status" :key="dict.value" :label="dict.label"
                            :value="parseInt(dict.value)"></el-option>
                    </el-select>
                </el-form-item>

                <el-form-item label="联系方式" prop="remark">
                    <el-input v-model="form.remark" placeholder="请输入联系方式" />
                </el-form-item>
                <el-form-item label="上传文件">
                    <file-upload @update:modelValue="handleFileListChange"
                        :fileType="['pdf', 'zip', 'rar', 'png', 'jpeg']" :fileSize="100" />
                </el-form-item>
            </el-form>
            <template #footer>
                <div class="dialog-footer">
                    <el-button type="primary" @click="submitForm">确 定</el-button>
                    <el-button @click="cancel">取 消</el-button>
                </div>
            </template>
        </el-dialog>

        <el-dialog v-model="showEnterpriseBiddings" width="1000px">
            <el-table :data="enterpriseBiddings">
                <el-table-column label="No." type="index" width="200"></el-table-column>
                <el-table-column label="企业名称" align="center" prop="enterpriseName" width="200" />
                <el-table-column label="招标项目" align="center" prop="bidTitle" width="200" />
                <el-table-column label="状态" align="center" prop="status" width="200">
                    <template #default="scope">
                        <dict-tag :options="bid_status" :value="parseInt(scope.row.status)" />
                    </template>
                </el-table-column>
                <el-table-column label="身份证签名" align="center" width="140">
                    <template #default="scope">
                        <image-preview v-if="scope.row.idCard" :src="scope.row.idCard" :width="70" :height="46" />
                        <span v-else>暂无</span>
                    </template>
                </el-table-column>
                <el-table-column label="投标文件" align="center" width="200">
                    <template #default="scope">
                        <div v-if="scope.row.filesList && scope.row.filesList.length">
                            <div v-for="file in scope.row.filesList" :key="file.id" style="line-height: 24px">
                                <el-button link type="primary" @click="previewFile(file)">预览</el-button>
                                <span>{{ file.fileName }}</span>
                            </div>
                        </div>
                        <span v-else>未提交</span>
                    </template>
                </el-table-column>
            </el-table>
        </el-dialog>
    </div>
</template>

<script setup name="Bidding">
import { listBidding, getBidding, delBidding, addBidding, updateBidding, exportBidding } from "@/api/bid/bidding";

import { ElMessageBox } from 'element-plus';
const { proxy } = getCurrentInstance();
const { bid_category } = proxy.useDict('bid_category');
const { bid_status } = proxy.useDict('bid_status');
const { enterprisebidding_status } = proxy.useDict('enterprisebidding_status');
import { listEnterpriseBidding } from "@/api/bid/enterpriseBidding";

const biddingList = ref([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref("");
const daterangeBeginDate = ref([]);
const daterangeEndDate = ref([]);
const enterpriseBiddings = ref([]);
const showEnterpriseBiddings = ref(false);
const filesList = ref('');

function getFilePath(path) {
    return import.meta.env.VITE_APP_BASE_API + path;
}

/** 新页面在线查看标书 */
function previewFile(file) {
    window.open(getFilePath(file.filePath), "_blank");
}

const data = reactive({
    form: {},
    queryParams: {
        pageNum: 1,
        pageSize: 10,
        bidTitle: null,
        bidPublisher: null,
        category: null,
        bidPublishDatetime: null,
        beginDate: null,
    },
    rules: {
    }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询招投标列表 */
function getList() {
    loading.value = true;
    queryParams.value.params = {};
    if (null != daterangeBeginDate && '' != daterangeBeginDate) {
        queryParams.value.params["beginBeginDate"] = daterangeBeginDate.value[0];
        queryParams.value.params["endBeginDate"] = daterangeBeginDate.value[1];
    }
    if (null != daterangeEndDate && '' != daterangeEndDate) {
        queryParams.value.params["beginEndDate"] = daterangeEndDate.value[0];
        queryParams.value.params["endEndDate"] = daterangeEndDate.value[1];
    }
    listBidding(queryParams.value).then(response => {
        biddingList.value = response.rows;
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
        bidTitle: null,
        bidContent: null,
        bidPublishDatetime: null,
        bidPublisher: null,
        viewCount: null,
        category: null,
        createBy: null,
        createTime: null,
        updateBy: null,
        updateTime: null,
        remark: null,
        beginDate: null,
        endDate: null,
        status: null,
    };
    filesList.value = '';
    proxy.resetForm("biddingRef");
}

/** 搜索按钮操作 */
function handleQuery() {
    queryParams.value.pageNum = 1;
    getList();
}

/** 重置按钮操作 */
function resetQuery() {
    daterangeBeginDate.value = [];
    daterangeEndDate.value = [];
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
    title.value = "添加招投标";
}

/** 修改按钮操作 */
function handleUpdate(row) {
    reset();
    const _id = row.id || ids.value
    getBidding(_id).then(response => {
        form.value = response.data;
        filesList.value = (form.value.filesList || []).map(item => ({
            name: item.fileName || item.filePath.split('/').pop(),
            url: item.filePath
        }));
        open.value = true;
        title.value = "修改招投标";
    });
}

function handleFileListChange(list) {
    filesList.value = list.split(',')
        .filter(Boolean)
        .map(path => ({
            fileName: path.split('/').pop(),
            filePath: path
        }));
}

function submitForm() {
    // 传入文件列表
    let f = form.value;
    let list = filesList.value;
    if (list) {
        f.filesList = list;
    }
    proxy.$refs["biddingRef"].validate(valid => {
        if (valid) {
            if (form.value.id != null) {
                updateBidding(form.value).then(response => {
                    proxy.$modal.msgSuccess("修改成功");
                    open.value = false;
                    getList();
                });
            } else {
                addBidding(form.value).then(response => {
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
    proxy.$modal.confirm('是否确认删除招投标编号为"' + _ids + '"的数据项？').then(function () {
        return delBidding(_ids);
    }).then(() => {
        getList();
        proxy.$modal.msgSuccess("删除成功");
    }).catch(() => { });
}


/** 导出按钮操作 */
function handleExport() {
    ElMessageBox.confirm('是否确认导出所有招投标数据项?', "警告", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
    }).then(function () {
        return exportBidding(queryParams.value).then(res => {
            proxy.download(res.msg);
        });
    })
}

async function showBiddingEnterprise(row) {
    const tempEnterpriseBiddings = (await listEnterpriseBidding({ bidId: row.id })).rows
    enterpriseBiddings.value = [...tempEnterpriseBiddings.filter(it => it.filesList.length > 0), ...tempEnterpriseBiddings.filter(it => it.filesList.length === 0)]
    showEnterpriseBiddings.value = true;
}

getList();
</script>
