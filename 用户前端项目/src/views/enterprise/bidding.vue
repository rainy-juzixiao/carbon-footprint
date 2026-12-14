<template>
  <div class="content">
    <el-table v-loading="loading" :data="biddingList" stripe>
      <el-table-column label="标的发布名称" min-width="160">
        <template #default="scope">
          <router-link :to="{ path: '/bid/biddingInfo', query: { id: scope.row.id } }" target="_blank">
            {{ scope.row.bidTitle }}
          </router-link>
        </template>
      </el-table-column>

      <el-table-column label="投标结束时间" align="center" prop="endDate" width="130">
        <template #default="scope">
          <span>{{ parseTime(scope.row.endDate, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>

      <el-table-column label="操作" align="center" width="80" fixed="right">
        <template #default="scope">
          <el-button link type="success" @click="handleSignUp(scope.row)">报名</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize" layout="prev, pager, next" @pagination="getList" />
  </div>
</template>

<script setup>
import { listBiddingByNoSignUp } from '@/api/bid/bidding';
import { addEnterpriseBidding } from '@/api/bid/enterpriseBidding';
import { getEnterprise } from '@/api/bid/enterprise';

const { proxy } = getCurrentInstance();

const biddingList = ref([]);
const loading = ref(true);
const total = ref(0);

const data = reactive({
  queryParams: {
    pageNum: 1,
    pageSize: 5,
    category: 2,
    enterpriseId: null
  }
});

const { queryParams } = toRefs(data);

/** 查询采购公告列表 */
function getList() {
  loading.value = true;
  listBiddingByNoSignUp(queryParams.value).then(response => {
    biddingList.value = response.rows;
    total.value = response.total;
    loading.value = false;
  });
}

/** 报名按钮操作 */
function handleSignUp(row) {
  proxy.$confirm('您确定报名该投标吗？', '报名', {
    confirmButtonText: '确定',
    cancelButtonText: '取消'
  }).then(() => {
    return addEnterpriseBidding({ enterpriseId: queryParams.value.enterpriseId, bidId: row.id });
  }).then(() => {
    proxy.$modal.msgSuccess('报名成功');
    getList();
  });
}

getEnterprise().then(response => {
  queryParams.value.enterpriseId = response.data.id;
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
