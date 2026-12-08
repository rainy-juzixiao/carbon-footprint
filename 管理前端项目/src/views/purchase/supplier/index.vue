<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="92px">
      <el-form-item label="供应商名称" prop="name">
        <el-input v-model="queryParams.name" placeholder="请输入供应商名称" clearable @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="联系人" prop="contact">
        <el-input v-model="queryParams.contact" placeholder="请输入联系人" clearable @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['purchase:supplier:add']">新增
        </el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate"
          v-hasPermi="['purchase:supplier:edit']">修改
        </el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="supplierList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="编号" align="center" prop="id" />
      <el-table-column label="供应商名称" align="center" prop="name" />
      <el-table-column label="公司地址" align="center" prop="addr" />
      <el-table-column label="联系人" align="center" prop="contact" />
      <el-table-column label="联系电话" align="center" prop="contactTel" />
      <el-table-column label="申请人" align="center" prop="applyUser" :formatter="applyUserFormat" />
      <el-table-column label="申请状态" align="center" prop="applyStatus">
        <template #default="scope">
          <dict-tag :options="apply_status" :value="scope.row.applyStatus" />
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" prop="status" width="200">
        <template #default="scope">
          <el-switch v-model="scope.row.status" active-value="1" inactive-value="0"
            @change="handleStatusChange(scope.row)"></el-switch>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template #default="scope">
          <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)"
            v-hasPermi="['purchase:supplier:edit']">修改
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize" @pagination="getList" />

    <!-- 添加或修改供应商对话框 -->
    <el-dialog :title="title" v-model="open" width="700px" append-to-body>
      <el-form ref="supplierRef" :model="form" :rules="rules" label-width="92px">
        <!-- 
        
        对话框中可修改内容包括：
            供应商名称（必填项）、简称、
            公司地址、公司电话、
            联系人（必填项）、联系电话（必填项）、
            开户银行、银行账号、
            税号、供应商分类下拉选（分类包括：核心供应商、普通供应商）、
            供应商等级下拉选（等级包括：优质、良好、一般、较差）、
            备注

        -->
        <el-row>
          <el-form-item label="供应商名称" prop="name">
            <el-input v-model="form.name" placeholder="请输入供应商名称" />
          </el-form-item>

          <el-form-item label="简称" prop="shortName">
            <el-input v-model="form.shortName" placeholder="请输入简称" />
          </el-form-item>
        </el-row>

        <el-row>
          <el-form-item label="公司地址" prop="addr">
            <el-input v-model="form.addr" placeholder="请输入公司地址" />
          </el-form-item>

          <el-form-item label="公司电话" prop="tel">
            <el-input v-model="form.tel" placeholder="请输入公司电话" />
          </el-form-item>

          <el-form-item label="开户银行" prop="bank">
            <el-input v-model="form.bank" placeholder="请输入开户银行" />
          </el-form-item>

          <el-form-item label="银行账号" prop="account">
            <el-input v-model="form.account" placeholder="请输入银行账号" />
          </el-form-item>

          <el-form-item label="税号" prop="taxNo">
            <el-input v-model="form.taxNo" placeholder="请输入税号" />
          </el-form-item>
        </el-row>

        <el-row>
          <el-form-item label="联系人" prop="contact">
            <el-input v-model="form.contact" placeholder="请输入联系人" />
          </el-form-item>

          <el-form-item label="联系电话" prop="contactTel">
            <el-input v-model="form.contactTel" placeholder="请输入联系电话" />
          </el-form-item>
        </el-row>

        <el-row>
          <el-form-item label="供应商分类" prop="type">
            <el-select v-model="form.type" placeholder="请选择供应商分类">
              <el-option v-for="dict in scm_supplier_type" :key="dict.value" :label="dict.label"
                :value="dict.value"></el-option>
            </el-select>
          </el-form-item>

          <el-form-item label="供应商等级" prop="level">
            <el-select v-model="form.level" placeholder="请选择供应商等级">
              <el-option v-for="dict in scm_supplier_level" :key="dict.value" :label="dict.label"
                :value="dict.value"></el-option>
            </el-select>
          </el-form-item>

          <el-form-item label="备注" prop="remark">
            <el-input v-model="form.remark" type="textarea" placeholder="请输入内容" disabled />
          </el-form-item>
        </el-row>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm(false)">保 存</el-button>
          <el-button type="warning" @click="submitForm(true)">提 交</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="Supplier">
import { listSupplier, getSupplier, addSupplier, updateSupplier, submitSupplier } from "@/api/purchase/supplier";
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

const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    name: null,
    contact: null,
  },
  rules: {
    name: [
      { required: true, message: "供应商名称不能为空", trigger: "blur" }
    ],
    contact: [
      { required: true, message: "联系人不能为空", trigger: "blur" }
    ],
    contactTel: [
      { required: true, message: "联系电话不能为空", trigger: "blur" }
    ],
  }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询供应商列表 */
function getList() {
  loading.value = true;
  listSupplier(queryParams.value).then(response => {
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
  title.value = "添加供应商";
}

/** 修改按钮操作 */
function handleUpdate(row) {
  reset();
  const _id = row.id || ids.value
  getSupplier(_id).then(response => {
    form.value = response.data;
    open.value = true;
    title.value = "修改供应商";
  });
}

function submitForm(isSubmit) {
  proxy.$refs["supplierRef"].validate(valid => {
    if (valid) {
      if (isSubmit) {
        submitSupplier(form.value).then(response => {
          proxy.$modal.msgSuccess("提交成功");
          open.value = false;
          getList();
        });
      } else if (form.value.id != null) {
        updateSupplier(form.value).then(response => {
          proxy.$modal.msgSuccess("保存成功");
          open.value = false;
          getList();
        });
      } else {
        addSupplier(form.value).then(response => {
          proxy.$modal.msgSuccess("新增成功");
          open.value = false;
          getList();
        });
      }
    }
  });
}

/** 启用按钮控件处理函数 */
function handleStatusChange(row) {
  let text = row.status === "1" ? "启用" : "停用";
  ElMessageBox.confirm('确认要"' + text + '""' + row.name + '"用户吗?', "警告", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "warning"
  }).then(function () {
    return updateSupplier({
      id: row.id,
      status: row.status
    });
  }).then(() => {
    proxy.$modal.msgSuccess(text + "成功");
  }).catch(function () {
    row.status = row.status === "0" ? "1" : "0";
  });
}

getList();
</script>
