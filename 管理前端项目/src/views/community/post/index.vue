<template>
  <div class="app-container">
    <div class="main-panel" @dragover.prevent v-on:drop="handleMyDropEnd">
      <el-table v-loading="loading" :data="postList" :row-class-name="rowClassName" :cell-style="cellStyle">
        <el-table-column label="编号" align="center" prop="id" />
        <el-table-column label="帖子封面" align="center" width="110">
          <template #default="scope">
            <el-image :src="getPostCover(scope.row.id)" fit="cover" style="width: 76px; height: 48px; border-radius: 4px" />
          </template>
        </el-table-column>
        <el-table-column label="标题" align="center" prop="bidTitle" />
        <el-table-column label="简介" align="center" prop="summary" />
        <el-table-column label="作者" align="center" prop="author" />
        <el-table-column label="分类" align="center" prop="categoryId" :formatter="categoryIdFormat" />
        <el-table-column label="状态" align="center" prop="status">
          <template #default="scope">
            <dict-tag :options="community_post_status" :value="scope.row.status" />
          </template>
        </el-table-column>
        <el-table-column label="浏览量" align="center" prop="viewCount" />
        <el-table-column label="点赞量" align="center" prop="likeCount" />
        <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
          <template #default="scope">
            <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)"
              v-hasPermi="['community:post:remove']">删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize" @pagination="getList" />
    </div>

    <div class="color-panel">
      <div class="mypanel">
        <p class="panel-title">调色板</p>
        <div class="panel-item" v-for="item in myColors" :style="{ background: item.value }" draggable="true"
          @dragstart="handleDragStart(item.value)">
          {{ item.name }}
        </div>
      </div>
    </div>
  </div>
</template>

<script setup name="Post">
import { listPost, delPost, updatePost } from "@/api/community/post";
import cover1 from "@/assets/images/head_portrait.jpg";
import cover2 from "@/assets/images/head_portrait1.jpg";
import cover3 from "@/assets/images/head_portrait2.jpg";
import cover4 from "@/assets/images/head_portrait3.jpg";
import cover5 from "@/assets/images/profile.jpg";
import cover6 from "@/assets/images/下载 (11).jpg";
const { proxy } = getCurrentInstance();
const categoryIdQuery = ref([]);
proxy.getQueryData("query_community_categroy").then(res => {
  categoryIdQuery.value = res.data;
});
const categoryIdFormat = (row, column) => {
  return proxy.selectDictLabel(categoryIdQuery.value, row.categoryId);
};
const { community_post_status } = proxy.useDict('community_post_status');

let myColors = [
  { name: '红', value: 'red' },
  { name: '橙', value: 'orange' },
  { name: '黄', value: 'yellow' },
  { name: '绿', value: 'lightgreen' },
  { name: '青', value: 'cyan' },
  { name: '蓝', value: 'blue' },
  { name: '紫', value: 'purple' },
];

const postList = ref([]);
const loading = ref(true);
const ids = ref([]);
const total = ref(0);

const data = reactive({
  queryParams: {
    pageNum: 1,
    pageSize: 10,
  },
});

const { queryParams } = toRefs(data);

let theColor = null;

function rowClassName({ row }) {
  return 'my-item-' + row.id;
}

function cellStyle({ row }) {
  return { background: row.color };
}

function handleMyDropEnd(e) {
  let target = e.target;
  let tr = target.closest('tr');
  let i = Array.from(tr.classList).find(element =>
    element.startsWith('my-item-')
  );
  let id = i.replace('my-item-', '');
  updatePost({
    id: id,
    color: theColor
  }).then(() => {
    proxy.$modal.msgSuccess('修改颜色成功');
    getList();
  });
  theColor = null;
}

function handleDragStart(value) {
  theColor = value;
}

const postCoverImages = [cover1, cover2, cover3, cover4, cover5, cover6];
const postCoverSeed = 20261129;

function getPostCover(postId) {
  const seed = (postCoverSeed + Number(postId || 0)) >>> 0;
  const randomValue = (Math.imul(seed, 1664525) + 1013904223) >>> 0;
  return postCoverImages[randomValue % postCoverImages.length];
}

/** 查询社区投稿列表 */
function getList() {
  loading.value = true;
  listPost(queryParams.value).then(response => {
    postList.value = response.rows;
    total.value = response.total;
    loading.value = false;
  });
}

/** 删除按钮操作 */
function handleDelete(row) {
  const _ids = row.id || ids.value;
  proxy.$modal.confirm('是否确认删除社区投稿编号为"' + _ids + '"的数据项？').then(function () {
    return delPost(_ids);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess("删除成功");
  }).catch(() => { });
}

getList();
</script>

<style lang="scss" scoped>
.app-container {
  width: 100%;
  height: 100%;
  display: flex;

  .main-panel {
    width: 75%;
    margin-right: 4%;
  }

  .color-panel {
    width: 20%;

    .panel-title {
      text-align: center;
      align-items: center;
      justify-content: center;
      align-content: center;
    }

    .panel-item {
      border-radius: 10px;
      height: 50px;
      text-align: center;
      align-items: center;
      justify-content: center;
      align-content: center;
      margin-bottom: 10px;
    }
  }
}
</style>