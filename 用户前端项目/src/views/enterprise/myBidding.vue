<template>
  <div class="content">
    <el-table v-loading="loading" :data="biddingList" stripe>
      <el-table-column type="index" label="编号" width="70" />
      <el-table-column label="投标状态" align="center" width="100">
        <template #default="scope">
          <span v-if="canSubmit(scope.row)" class="text-danger">未投标</span>
          <span v-else class="text-success">已投标</span>
        </template>
      </el-table-column>
      <el-table-column label="标的发布名称" min-width="220">
        <template #default="scope">
          <span>{{ scope.row.bidTitle }}</span>
        </template>
      </el-table-column>
      <el-table-column label="中标结果" align="center" width="130">
        <template #default="scope">
          <el-button link type="success" @click="viewMaterials(scope.row)">查看中标结果</el-button>
        </template>
      </el-table-column>
      <el-table-column label="投标结束时间" align="center" width="170">
        <template #default="scope">
          <span>{{ parseTime(scope.row.endDate, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="报名状态" align="center" width="110">
        <template #default="scope">
          <span class="text-warning">报名成功</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="140" fixed="right">
        <template #default="scope">
          <el-button link type="success" :disabled="!canSubmit(scope.row)"
            @click="submitMaterials(scope.row)">提交资料</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize" @pagination="getList" />
  </div>
</template>

<script setup>
import { listEnterpriseBidding } from '@/api/bid/enterpriseBidding';
import { getEnterprise } from '@/api/bid/enterprise';

const { proxy } = getCurrentInstance();
const biddingList = ref([]);
const loading = ref(false);
const total = ref(0);
const queryParams = reactive({ pageNum: 1, pageSize: 5, enterpriseId: null });

function getList() {
  loading.value = true;
  listEnterpriseBidding(queryParams).then(response => {
    biddingList.value = response.rows;
    total.value = response.total;
    loading.value = false;
  });
}

function canSubmit(row) {
  return (row.status === null || row.status === undefined) && row.filesList.length === 0;
}

function submitMaterials(row) {
  proxy.$router.push({ path: '/enterprise/myBidding/detail', query: { id: row.id } });
}

function viewMaterials(row) {
  proxy.$router.push({ path: '/enterprise/myBidding/detail', query: { id: row.id, readonly: '1' } });
}

getEnterprise().then(response => {
  queryParams.enterpriseId = response.data.id;
  getList();
});
</script>

<style scoped>
.content {
  background: #FFFFFF;
  border-radius: 10px;
  width: 90%;
  padding: 20px;
  margin-left: 20px;
}

@media screen and (max-width: 540px) {
  .content {
    margin-left: 15px;
    padding: 10px;
  }
}

:deep(.pagination-container){
  margin: 0;
}

:deep(.el-pagination){
  float: right;
}
</style>
