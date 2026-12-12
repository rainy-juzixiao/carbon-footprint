<template>
  <div>
    <!-- 招标轮播图 -->
    <div class="swiper">
      <el-carousel height="400px">
        <el-carousel-item v-for="item in images">
          <el-image :src="item" />
        </el-carousel-item>
      </el-carousel>
    </div>

    <!-- 新闻资讯与公告变更 -->
    <div class="cards">
      <HomeCard class="card" title="新闻资讯" :sourceData="news" category="5" />
      <HomeCard class="card" title="公告变更" :sourceData="notices" category="6" />
    </div>


    <el-dialog v-model="dialogVisible" title="搜索相关招标公告" width="1000" height="800">
      <el-form :model="queryParams" ref="queryRef" :inline="true" label-width="68px">
        <el-row :gutter="20">
          <el-form-item label="标题" prop="bidTitle">
            <el-input v-model="queryParams.bidTitle" placeholder="请输入标题" clearable @keyup.enter="handleQuery" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
            <el-button icon="Refresh" @click="resetQuery">重置</el-button>
          </el-form-item>
        </el-row>
      </el-form>
      <el-table v-loading="loading" :data="biddingList">
        <el-table-column label="标题" align="center" prop="bidTitle">
            <template #default="scope">
                <router-link :to="`/bid/detail?id=${scope.row.id}`">{{ scope.row.bidTitle }}</router-link>
            </template>
        </el-table-column>
        <el-table-column label="发布时间" align="center" prop="bidPublishDatetime" width="180">
          <template #default="scope">
            <span>{{ parseTime(scope.row.bidPublishDatetime, '{y}-{m}-{d}') }}</span>
          </template>
        </el-table-column>
      </el-table>
      <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize" @pagination="getList" />
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
        </div>
      </template>
    </el-dialog>

    <DragButton :position="{ top: 'auto', left: 'auto', bottom: '24px', right: '24px' }" />
  </div>
</template>

<script setup>
import DragButton from '@/components/DragButton';
import HomeCard from "@/components/Platform/HomeCard"
import { onMounted } from 'vue';
import { listBanner } from '@/api/bid/Banner';
import { listBidding } from "@/api/bid/bidding";
import { whenever, useMagicKeys } from '@vueuse/core';

const data = reactive({
  queryParams: {
    pageSize: 10,
    pageNum: 1,
    bidTitle: null,
    category: 2
  }
});
const { queryParams } = toRefs(data);

const images = ref([]);
const news = ref([]);
const notices = ref([]);
const dialogVisible = ref(false);
const biddingList = ref([]);
const loading = ref(false);
const total = ref(0);

const { CTRL_K } = useMagicKeys({
  passive: false,
  onEventFired: (e) => {
    if (e.ctrlKey && e.key === 'k' && e.type === 'keydown') {
      e.preventDefault();
    }
  }
});

whenever(CTRL_K, async () => {
  await getList();
  dialogVisible.value = true;
});

onMounted(async () => {
  let l = await listBanner();
  images.value = l.rows.map(item => { return import.meta.env.VITE_APP_BASE_API + item.url; });

  let newsList = await listBidding({
    category: 5,
    pageSize: 5,
    pageNum: 1
  });
  news.value = newsList.rows;

  let noticeList = await listBidding({
    category: 6,
    pageSize: 5,
    pageNum: 1
  });
  notices.value = noticeList.rows;
});

function getList() {
  loading.value = true;
  listBidding(queryParams.value).then(response => {
    biddingList.value = response.rows;
    total.value = response.total;
    loading.value = false;
  });
}

function handleQuery() {
  queryParams.value.pageNum = 1;
  getList();
}

function resetQuery() {
  proxy.resetForm("queryRef");
  handleQuery();
}


</script>

<style scoped lang="scss">
.swiper {
  margin-top: 50px;
  margin-bottom: 50px;
}

.cards {
  display: flex;
  justify-content: center;
  align-items: center;
}

.card {
  margin-left: 30px;
  margin-right: 30px;
}
</style>