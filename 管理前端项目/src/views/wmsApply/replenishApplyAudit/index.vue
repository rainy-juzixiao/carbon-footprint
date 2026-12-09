<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="单据号" prop="serialNo">
        <el-input v-model="queryParams.serialNo" placeholder="请输入单据号" clearable @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
          <el-option v-for="dict in in_warehouse_status" :key="dict.value" :label="dict.label" :value="dict.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="申请人" prop="applyUser">
        <el-select v-model="queryParams.applyUser" placeholder="请选择申请人" clearable>
          <el-option v-for="item in applyUserQuery" :key="item.dictValue" :label="item.dictLabel"
            :value="item.dictValue" />
        </el-select>
      </el-form-item>
      <el-form-item label="申请日期" prop="applyTime">
        <el-date-picker clearable v-model="queryParams.applyTime" type="date" value-format="YYYY-MM-DD"
          placeholder="请选择申请日期" />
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
      <el-form-item label="审核日期" prop="auditTime">
        <el-date-picker clearable v-model="queryParams.auditTime" type="date" value-format="YYYY-MM-DD"
          placeholder="请选择审核日期" />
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

    <el-table v-loading="loading" :data="replenishApplyList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="编号" align="center" prop="id" />
      <el-table-column label="单据号" align="center" prop="serialNo" />
      <el-table-column label="状态" align="center" prop="status">
        <template #default="scope">
          <dict-tag :options="in_warehouse_status" :value="scope.row.status" />
        </template>
      </el-table-column>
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
      <el-table-column label="审核日期" align="center" prop="auditTime" width="180">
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
            v-hasPermi="['wmsApply:replenishApply:edit']">详细
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize" @pagination="getList" />

    <!-- 添加或审核补货申请对话框 -->
    <el-dialog :title="title" v-model="open" width="1000px" append-to-body>
      <el-form ref="replenishApplyRef" :model="form" :rules="rules" label-width="80px">
        <el-row>
          <el-form-item label="单据号" prop="serialNo">
            <el-input v-model="form.serialNo" placeholder="系统自动生成" disabled />
          </el-form-item>
          <el-form-item label="状态" prop="status">
            <el-select v-model="form.status" placeholder="请选择状态" disabled>
              <el-option v-for="dict in in_warehouse_status" :key="dict.value" :label="dict.label"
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
          <el-form-item label="申请日期" prop="applyTime">
            <el-date-picker clearable v-model="form.applyTime" type="date" value-format="YYYY-MM-DD" disabled
              placeholder="请选择申请日期" />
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
          <el-form-item label="审核日期" prop="auditTime">
            <el-date-picker clearable v-model="form.auditTime" type="date" value-format="YYYY-MM-DD"
              placeholder="请选择审核日期" disabled />
          </el-form-item>
          <el-form-item label="审核状态" prop="auditStatus">
            <el-select v-model="form.auditStatus" placeholder="请选择审核状态" disabled>
              <el-option v-for="dict in audit_status" :key="dict.value" :label="dict.label"
                :value="dict.value"></el-option>
            </el-select>
          </el-form-item>

          <el-form-item label="审核意见" prop="auditComment">
            <el-input v-model="form.auditComment" type="textarea" disabled placeholder="请输入内容" />
          </el-form-item>
        </el-row>

        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" placeholder="请输入备注" disabled/>
        </el-form-item>

        <el-divider content-position="center">补货申请明细信息</el-divider>
        <el-table :data="wmsReplenishApplyDetailList" :row-class-name="rowWmsReplenishApplyDetailIndex"
          @selection-change="handleWmsReplenishApplyDetailSelectionChange" ref="wmsReplenishApplyDetail">
          <el-table-column type="selection" width="50" align="center" />
          <el-table-column label="序号" align="center" prop="index" width="50" />
          <el-table-column label="物料" prop="materialId" width="300">
            <template #default="scope">
              <el-form-item :prop="'wmsReplenishApplyDetailList.' + scope.$index + '.materialId'"
                :rules="rules.materialId">
                <el-input v-model="scope.row.materialName" placeholder="请选择物料" disabled>
                  <template #append>
                    <el-button v-no-more-click @click="selectWmsReplenishApplyDetailMaterialIdOpen(scope.$index)"
                      disabled>选择</el-button>
                  </template>
                </el-input>
              </el-form-item>
            </template>
          </el-table-column>
          <el-table-column label="规格" prop="materialSpecification" width="150">
            <template #default="scope">
              <el-input v-model="scope.row.materialSpecification" placeholder="请选择物料" disabled />
            </template>
          </el-table-column>
          <el-table-column label="型号" prop="materialModel" width="150">
            <template #default="scope">
              <el-input v-model="scope.row.materialModel" placeholder="请选择物料" disabled />
            </template>
          </el-table-column>
          <el-table-column label="单位" prop="materialUnit" width="150">
            <template #default="scope">
              <el-input v-model="scope.row.materialUnit" placeholder="请选择物料" disabled />
            </template>
          </el-table-column>
          <el-table-column label="补货数量" prop="quantity" width="150">
            <template #default="scope">
              <el-input v-model="scope.row.quantity" placeholder="请输入补货数量" disabled/>
            </template>
          </el-table-column>
          <el-table-column label="备注" prop="detailRemark" width="150">
            <template #default="scope">
              <el-input v-model="scope.row.detailRemark" placeholder="请输入备注" disabled/>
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
    <MaterialSelect :open="wmsReplenishApplyDetailMaterialIdOpen"
      @onCancel="handleWmsReplenishApplyDetailMaterialIdCancel"
      @onSelected="handleWmsReplenishApplyDetailMaterialIdSelected">
    </MaterialSelect>
  </div>
</template>

<script setup name="ReplenishApply">
import { listReplenishApply, getReplenishApply, auditReplenishApply } from "@/api/wmsApply/replenishApply";
import MaterialSelect from "@/components/Material/MaterialSelect";
import { computed } from "vue";
const { proxy } = getCurrentInstance();
const { in_warehouse_status } = proxy.useDict('in_warehouse_status');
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
const warehouseIdQuery = ref([]);
proxy.getQueryData("query_warehouse").then(res => {
  warehouseIdQuery.value = res.data;
});
const wmsReplenishApplyDetailMaterialIdOpen = ref(false);
const wmsReplenishApplyDetailMaterialIdIndex = ref(0);
const handleWmsReplenishApplyDetailMaterialIdCancel = () => {
  wmsReplenishApplyDetailMaterialIdOpen.value = false;
};
const selectWmsReplenishApplyDetailMaterialIdOpen = (index) => {
  wmsReplenishApplyDetailMaterialIdIndex.value = index;
  wmsReplenishApplyDetailMaterialIdOpen.value = true;
};
const handleWmsReplenishApplyDetailMaterialIdSelected = (row) => {
  let f = wmsReplenishApplyDetailList.value[wmsReplenishApplyDetailMaterialIdIndex.value];
  let material = row[0];

  f.materialName = material.name;
  f.materialId = material.id;
  f.materialSpecification = material.specification;
  f.materialModel = material.model;
  f.materialUnit = material.unit;

  wmsReplenishApplyDetailMaterialIdOpen.value = false;
};

const replenishApplyList = ref([]);
const wmsReplenishApplyDetailList = ref([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
const checkedWmsReplenishApplyDetail = ref([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref("");

const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    serialNo: null,
    status: null,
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

/** 查询补货申请列表 */
function getList() {
  loading.value = true;
  listReplenishApply(queryParams.value).then(response => {
    replenishApplyList.value = response.rows;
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
    status: null,
    applyUser: null,
    applyTime: null,
    applyStatus: null,
    auditUser: null,
    auditTime: null,
    auditStatus: null,
    auditComment: null,
    remark: null,
    purchaseApplyFlag: null,
  };
  wmsReplenishApplyDetailList.value = [];
  proxy.resetForm("replenishApplyRef");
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

/** 修改按钮操作 */
function handleUpdate(row) {
  reset();
  const _id = row.id || ids.value
  getReplenishApply(_id).then(response => {
    form.value = response.data;
    wmsReplenishApplyDetailList.value = response.data.wmsReplenishApplyDetailList;
    open.value = true;
    title.value = "审核补货申请";
  });
}

function submitForm(isSubmit) {
  proxy.$refs["replenishApplyRef"].validate(valid => {
    if (valid) {
      form.value.wmsReplenishApplyDetailList = wmsReplenishApplyDetailList.value;
      if (form.value.id != null) {
        auditReplenishApply(form.value).then(response => {
          proxy.$modal.msgSuccess("修改成功");
          open.value = false;
          getList();
        });
      }
    }
  });
}

/** 补货申请明细序号 */
function rowWmsReplenishApplyDetailIndex({ row, rowIndex }) {
  row.index = rowIndex + 1;
}

/** 复选框选中数据 */
function handleWmsReplenishApplyDetailSelectionChange(selection) {
  checkedWmsReplenishApplyDetail.value = selection.map(item => item.index)
}

getList();
</script>
