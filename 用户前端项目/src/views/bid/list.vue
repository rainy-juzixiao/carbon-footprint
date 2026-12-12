<template>
  <el-breadcrumb separator="/" class="breadcrumb">
    <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
    <el-breadcrumb-item>投标列表页</el-breadcrumb-item>
  </el-breadcrumb>

  <div style="display: grid; grid-template-columns: repeat(4, 24%); grid-gap: 1%; padding-top: 30px;">
    <div v-for="bidding in biddingList" @click="jumpTo(bidding.id)" class="card">
      <div class="title">{{ bidding.bidTitle }}</div>
      <div class="content" v-html="bidding.bidContent"></div>
      <div class="datetime" v-html="bidding.bidPublishDatetime"></div>
    </div>
  </div>

  <FloatCard v-if="newestBidding" :bid-bidding="newestBidding" @close="newestBidding = undefined"></FloatCard>
</template>

<script setup>
import FloatCard from "./FloatCard.vue";
import { listBidding, getNewestBidding } from "@/api/bid/bidding";
const biddingList = ref([]);
const loading = ref(false);
const total = ref(0);
const newest = ref({});
const { proxy } = getCurrentInstance();

const data = reactive({
  queryParams: {
    pageSize: 999999999,
    pageNum: 1,
    bidTitle: null
  }
});
const { queryParams } = toRefs(data);

function getList() {
  loading.value = true;
  if (proxy.$route.query.category) {
    queryParams.value.category = proxy.$route.query.category;
  }
  listBidding(queryParams.value).then(response => {
    biddingList.value = response.rows;
    total.value = response.total;
    loading.value = false;
  });
}

function getNewest() {
  getNewestBidding().then(response => {
    newest.value = response.data;
  });
}

function jumpTo(id) {
    proxy.$router.push(`/bid/detail?id=${id}`);
}

getNewest();

getList();
</script>

<style lang="scss" scoped>
.card {
  background-color: #fff;
  border-radius: 12px;
  transition: 0.4s;

  .title {
    border-radius: 12px 0 0 0;
    opacity: 1;
    background: linear-gradient(90deg, #1AD0B6 0%, rgba(245, 245, 245, 0.00) 100%);
    text-align: left;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
    padding: 20px;
    color: #fff;
    font-size: 20px;
  }

  .content {
    height: 240px;
    overflow: hidden;
    text-overflow: ellipsis;
    padding: 20px;
    text-align: left;
    white-space: pre-line;
  }

  .datetime {
    color: #666;
    padding: 20px;
  }
}

.card:hover {
  transform: scale(1.05);
}
</style>