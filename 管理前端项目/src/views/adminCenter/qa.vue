<template>
    <div class="app-container">
        <el-row :gutter="10" class="mb8">
            <el-col :span="1.5">
                <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['AdminCenter:qa:add']">新增
                </el-button>
            </el-col>
            <el-col :span="1.5">
                <el-button type="info" plain icon="Upload" @click="openImport">导入</el-button>
            </el-col>
            <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>

        <el-table v-loading="loading" :data="qaList" @selection-change="handleSelectionChange">
            <el-table-column type="selection" width="55" align="center" />
            <el-table-column label="编号" align="center" prop="id" />
            <el-table-column label="问题" align="center" prop="question" />
            <el-table-column label="回答内容" align="center" prop="answer" />
            <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
                <template #default="scope">
                    <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)"
                        v-hasPermi="['AdminCenter:qa:edit']">修改
                    </el-button>
                    <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)"
                        v-hasPermi="['AdminCenter:qa:remove']">删除
                    </el-button>
                </template>
            </el-table-column>
        </el-table>

        <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
            v-model:limit="queryParams.pageSize" @pagination="getList" />

        <!-- 添加或修改问答管理对话框 -->
        <el-dialog :title="title" v-model="open" width="600px" append-to-body>
            <el-form ref="qaRef" :model="form" :rules="rules" label-width="80px">
                <el-form-item label="问题" prop="question">
                    <el-input v-model="form.question" placeholder="请输入问题" />
                </el-form-item>
                <el-form-item label="回答内容" prop="answer">
                    <el-input v-model="form.answer" type="textarea" placeholder="请输入内容" />
                </el-form-item>
            </el-form>
            <template #footer>
                <div class="dialog-footer">
                    <el-button type="primary" @click="submitForm">确 定</el-button>
                    <el-button @click="cancel">取 消</el-button>
                </div>
            </template>
        </el-dialog>


        <el-dialog v-model="importOpen" title="问答批量导入" width="460px" :close-on-click-modal="false"
            :close-on-press-escape="!importing" :show-close="!importing" @closed="files = []">
            <el-upload v-model:file-list="files" drag accept=".xls,.xlsx" :limit="1" :auto-upload="false"
                :disabled="importing">
                将文件拖到此处，或 <em>点击上传</em>
            </el-upload>

            <el-button link type="info" @click="downloadTemplate">下载模板</el-button>
            <div style="color: var(--el-color-danger)">
                仅允许导入'xls'和'xlsx'格式文件
            </div>

            <template #footer>
                <el-button :disabled="importing" @click="importOpen = false">取消</el-button>
                <el-button type="primary" :loading="importing" @click="submitImport">
                    确定
                </el-button>
            </template>
        </el-dialog>
    </div>
</template>

<script setup name="Qa">
import { listQa, getQa, delQa, addQa, updateQa } from "@/api/chat/qa";
import { ElMessageBox } from 'element-plus';
import { importQa, importTemplate } from '@/api/chat/qa'

const { proxy } = getCurrentInstance();

const qaList = ref([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref("");
const importOpen = ref(false)
const importing = ref(false)
const files = ref([])

const data = reactive({
    form: {},
    queryParams: {
        pageNum: 1,
        pageSize: 10,
    },
    rules: {
    }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询问答管理列表 */
function getList() {
    loading.value = true;
    listQa(queryParams.value).then(response => {
        qaList.value = response.rows;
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
        question: null,
        answer: null,
    };
    proxy.resetForm("qaRef");
}

/** 新增按钮操作 */
function handleAdd() {
    reset();
    open.value = true;
    title.value = "添加问答管理";
}

/** 修改按钮操作 */
function handleUpdate(row) {
    reset();
    const _id = row.id || ids.value
    getQa(_id).then(response => {
        form.value = response.data;
        open.value = true;
        title.value = "修改问答管理";
    });
}

function submitForm() {
    proxy.$refs["qaRef"].validate(valid => {
        if (valid) {
            if (form.value.id != null) {
                updateQa(form.value).then(response => {
                    proxy.$modal.msgSuccess("修改成功");
                    open.value = false;
                    getList();
                });
            } else {
                addQa(form.value).then(response => {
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
    proxy.$modal.confirm('是否确认删除问答管理编号为"' + _ids + '"的数据项？').then(function () {
        return delQa(_ids);
    }).then(() => {
        getList();
        proxy.$modal.msgSuccess("删除成功");
    }).catch(() => { });
}

function submitImport() {
    if (importing.value) {
        return
    }
    const file = files.value[0]?.raw;
    const fileName = file?.name?.toLowerCase() || '';
    const isValidType = fileName.endsWith('.xls') || fileName.endsWith('.xlsx');
    if (!file || !isValidType) {
        ElMessage.warning('请选择 xls 或 xlsx 格式的文件')
        return
    }
    importing.value = true
    importQa(file).then(() => {
        importOpen.value = false
        ElMessage.success('导入成功')
        getList()
    });
}

function openImport() {
    importOpen.value = true;
}

function downloadTemplate() {
  importTemplate().then(res => {
    proxy.download(res.msg, '问答模板.xlsx')
  });
}

getList();
</script>
