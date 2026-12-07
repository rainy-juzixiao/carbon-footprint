<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="名称" prop="name">
        <el-input v-model="queryParams.name" placeholder="请输入名称" clearable @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['mesPlan:mesBom:add']">新增
        </el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate"
          v-hasPermi="['mesPlan:mesBom:edit']">修改
        </el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete"
          v-hasPermi="['mesPlan:mesBom:remove']">删除
        </el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="mesBomList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="编号" align="center" prop="id" />
      <el-table-column label="名称" align="center" prop="name" />
      <el-table-column label="产品" align="center" prop="productName" />
      <el-table-column label="型号" align="center" prop="productModel" />
      <el-table-column label="规格" align="center" prop="productSpecification" />
      <el-table-column label="单位" align="center" prop="productUnit" />
      <el-table-column label="编码" align="center" prop="productCode" />
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template #default="scope">
          <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)"
            v-hasPermi="['mesPlan:mesBom:edit']">修改
          </el-button>
          <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)"
            v-hasPermi="['mesPlan:mesBom:remove']">删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize" @pagination="getList" />

    <!-- 添加或修改产品BOM单对话框 -->
    <el-dialog :title="title" v-model="open" width="1000px" append-to-body>
      <el-form ref="mesBomRef" :model="form" :rules="rules" label-width="80px">
        <el-row>
          <el-form-item label="名称" prop="name">
            <el-input v-model="form.name" placeholder="请输入名称" />
          </el-form-item>
          <el-form-item label="产品" prop="productId">
            <el-input v-model="form.productName" placeholder="请选择产品" disabled>
              <template #append>
                <el-button v-no-more-click @click="selectMaterialSelectOpen()">选择</el-button>
              </template>
            </el-input>
          </el-form-item>
          <el-form-item label="型号" prop="productModel">
            <el-input v-model="form.productModel" placeholder="请选择产品" disabled />
          </el-form-item>
          <el-form-item label="规格" prop="productSpecification">
            <el-input v-model="form.productSpecification" placeholder="请选择产品" disabled />
          </el-form-item>
          <el-form-item label="单位" prop="productUnit">
            <el-input v-model="form.productUnit" placeholder="请选择产品" disabled />
          </el-form-item>
          <el-form-item label="编码" prop="roductCode">
            <el-input v-model="form.productCode" placeholder="请选择产品" disabled />
          </el-form-item>
        </el-row>

        <!-- 产品模型在实体表不存在，我们直接创建一个选项，它只需要影响到子表即可 -->
        <el-form-item label="产品模型" prop="productModelId" width="180">
            <el-select v-model="form.productModelId" placeholder="产品模型" clearable
              @change="handleProductModelChange(form.productModelId)">
              <el-option v-for="item in productModelOptions" :key="item.dictValue" :label="item.dictLabel"
                :value="parseInt(item.dictValue)" />
            </el-select>
        </el-form-item>

        <el-form-item label="描述">
          <editor v-model="form.description" :min-height="192" />
        </el-form-item>
        <el-divider content-position="center">BOM单明细信息</el-divider>
        <el-table :data="mesProductBomDetailList" :row-class-name="rowMesProductBomDetailIndex"
          @selection-change="handleMesProductBomDetailSelectionChange" ref="mesProductBomDetail">
          <el-table-column type="selection" width="50" align="center" />
          <el-table-column label="序号" align="center" prop="index" width="50" />
          <el-table-column label="物料" prop="materialId" width="150">
            <template #default="scope">
              <el-input v-model="scope.row.materialName" placeholder="请输入物料" disabled />
            </template>
          </el-table-column>
          <el-table-column label="型号" prop="materialId" width="150">
            <template #default="scope">
              <el-input v-model="scope.row.materialModel" placeholder="请输入物料" disabled />
            </template>
          </el-table-column>
          <el-table-column label="规格" prop="materialId" width="150">
            <template #default="scope">
              <el-input v-model="scope.row.materialSpecification" placeholder="请输入物料" disabled />
            </template>
          </el-table-column>
          <el-table-column label="单位" prop="materialId" width="150">
            <template #default="scope">
              <el-input v-model="scope.row.materialUnit" placeholder="请输入物料" disabled />
            </template>
          </el-table-column>
          <el-table-column label="编码" prop="materialId" width="150">
            <template #default="scope">
              <el-input v-model="scope.row.materialCode" placeholder="请输入物料" disabled />
            </template>
          </el-table-column>
          <el-table-column label="用量" prop="usage" width="150">
            <template #default="scope">
              <el-input v-model="scope.row.usage" placeholder="请输入用量" />
            </template>
          </el-table-column>
          <el-table-column label="备注" prop="remark" width="150">
            <template #default="scope">
              <el-input v-model="scope.row.remark" placeholder="请输入备注" />
            </template>
          </el-table-column>
        </el-table>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>
    <MaterialSelect :open="MaterialSelectOpen" @onCancel="handleMaterialSelectCancel"
      @onSelected="handleMaterialSelectSelected">
    </MaterialSelect>
  </div>
</template>

<script setup name="MesBom">
import { listMesBom, getMesBom, delMesBom, addMesBom, updateMesBom, exportMesBom } from "@/api/mesPlan/mesBom";
import { getProductModel } from "@/api/mesModel/productModel";
import { ElMessageBox } from 'element-plus';
import MaterialSelect from "@/components/Material/MaterialSelect";
const { proxy } = getCurrentInstance();
const MaterialSelectOpen = ref(false);
const handleMaterialSelectCancel = () => {
  MaterialSelectOpen.value = false;
};
const selectMaterialSelectOpen = () => {
  MaterialSelectOpen.value = true;
};
const handleMaterialSelectSelected = (row) => {
  let product = row[0];
  let f = form.value;
  f.productId = product.id;
  f.productName = product.name;
  f.productSpecification = product.specification;
  f.productModel = product.model;
  f.productUnit = product.unit;
  f.productCode = product.code;
  MaterialSelectOpen.value = false;
};

const handleProductModelChange = (productModelId) => {
  getProductModel(productModelId).then(response => {
    let materialList = response.data.mesProductModelDetailList;
    let list = [];
    materialList.forEach(material => {
      list.push({
        materialId: material.materialId,
        materialName: material.materialName,
        materialSpecification: material.specification,
        materialModel: material.materialModel,
        materialUnit: material.materialUnit,
        materialCode: material.materialCode
      });
    });
    mesProductBomDetailList.value = list;
  });
}

const productModelOptions = ref([]);

proxy.getQueryData("query_product_model").then(response => {
  productModelOptions.value = response.data;
});

const mesBomList = ref([]);
const mesProductBomDetailList = ref([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
const checkedMesProductBomDetail = ref([]);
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
  },
  rules: {
    productId: [
      { required: true, message: "产品不能为空", trigger: "blur" }
    ],
  }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询产品BOM单列表 */
function getList() {
  loading.value = true;
  listMesBom(queryParams.value).then(response => {
    mesBomList.value = response.rows;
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
    productId: null,
    description: null,
    createBy: null,
    createTime: null,
    updateBy: null,
    updateTime: null,
  };
  mesProductBomDetailList.value = [];
  proxy.resetForm("mesBomRef");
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
  title.value = "添加产品BOM单";
}

/** 修改按钮操作 */
function handleUpdate(row) {
  reset();
  const _id = row.id || ids.value
  getMesBom(_id).then(response => {
    form.value = response.data;
    mesProductBomDetailList.value = response.data.mesProductBomDetailList;
    open.value = true;
    title.value = "修改产品BOM单";
  });
}

function submitForm() {
  proxy.$refs["mesBomRef"].validate(valid => {
    if (valid) {
      form.value.mesProductBomDetailList = mesProductBomDetailList.value;
      if (form.value.id != null) {
        updateMesBom(form.value).then(response => {
          proxy.$modal.msgSuccess("修改成功");
          open.value = false;
          getList();
        });
      } else {
        addMesBom(form.value).then(response => {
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
  proxy.$modal.confirm('是否确认删除产品BOM单编号为"' + _ids + '"的数据项？').then(function () {
    return delMesBom(_ids);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess("删除成功");
  }).catch(() => { });
}

/** BOM单明细序号 */
function rowMesProductBomDetailIndex({ row, rowIndex }) {
  row.index = rowIndex + 1;
}

/** BOM单明细添加按钮操作 */
function handleAddMesProductBomDetail() {
  let obj = {};
  obj.materialId = "";
  obj.usage = "";
  obj.remark = "";
  mesProductBomDetailList.value.push(obj);
}

/** BOM单明细删除按钮操作 */
function handleDeleteMesProductBomDetail() {
  if (checkedMesProductBomDetail.value.length == 0) {
    proxy.$modal.msgError("请先选择要删除的BOM单明细数据");
  } else {
    const mesProductBomDetails = mesProductBomDetailList.value;
    const checkedMesProductBomDetails = checkedMesProductBomDetail.value;
    mesProductBomDetailList.value = mesProductBomDetails.filter(function (item) {
      return checkedMesProductBomDetails.indexOf(item.index) == -1
    });
  }
}

/** 复选框选中数据 */
function handleMesProductBomDetailSelectionChange(selection) {
  checkedMesProductBomDetail.value = selection.map(item => item.index)
}

getList();
</script>
