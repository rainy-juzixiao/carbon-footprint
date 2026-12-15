<template>
  <div class="app-container">
    <el-row justify="space-between" align="middle">
      <el-breadcrumb separator="/">
        <el-breadcrumb-item :to="{ path: '/index' }">主页</el-breadcrumb-item>
        <el-breadcrumb-item :to="{ path: '/enterprise/bidding' }">采购公告</el-breadcrumb-item>
        <el-breadcrumb-item>公告详情</el-breadcrumb-item>
      </el-breadcrumb>
      <el-button-group>
        <el-button icon="Printer" @click="handlePrint">打印</el-button>
        <el-button @click="curSize = 40">大</el-button>
        <el-button @click="curSize = 30">中</el-button>
        <el-button @click="curSize = 20">小</el-button>
      </el-button-group>
    </el-row>

    <el-card shadow="never" v-if="detailData.id">
      <article>
        <h2>{{ detailData.bidTitle }}</h2>
        <el-space wrap>
          <span>发布企业：{{ detailData.bidPublisher }}</span>
          <span>发布时间：{{ detailData.bidPublishDatetime }}</span>
        </el-space>
        <el-divider />
        <p :style="{ fontSize: curSize + 'px', whiteSpace: 'pre-line', textAlign: 'left' }">{{ content }}</p>
        <p v-if="detailData.remark">联系方式：{{ detailData.remark }}</p>
      </article>
      <el-divider />
      <el-row justify="space-between" align="middle">
        <el-space wrap>
          <span>标书附件</span>
          <el-button v-for="file in detailData.filesList" :key="file.id" link type="primary" :disabled="!signed"
            @click="handleDownload(file)">{{ file.fileName }}</el-button>
        </el-space>
        <el-button round :type="signed ? 'info' : 'success'" :disabled="signed || !enterpriseId"
          @click="handleSignUp">报名</el-button>
      </el-row>
    </el-card>

    <el-dialog v-model="open" title="安全验证" width="min(540px, 96vw)" center destroy-on-close>
      <el-divider />
      <p>拖动下方滑块完成拼图</p>
      <slider-captcha @pass="downloadFile" />
    </el-dialog>
  </div>
</template>

<script setup>
import { getBidding } from '@/api/bid/bidding';
import { getEnterprise } from '@/api/bid/enterprise';
import { listEnterpriseBidding, addEnterpriseBidding } from '@/api/bid/enterpriseBidding';
import { html2Text } from '@/utils';
import SliderCaptcha from '@/components/SliderCaptcha/SliderCaptcha.vue';

const { proxy } = getCurrentInstance();

const detailData = ref({});
const content = ref('');
const curSize = ref(20);
const enterpriseId = ref();
const signed = ref(false);
const open = ref(false);
const filePath = ref('');

function getInfo(id) {
  getBidding(id).then(response => {
    detailData.value = response.data;
    content.value = html2Text(response.data.bidContent.replace(/<br\s*\/?>|<\/p>/gi, '\n'));
  });
  listEnterpriseBidding({ enterpriseId: enterpriseId.value, bidId: id }).then(response => {
    signed.value = response.total > 0;
  });
}

function handleSignUp() {
  proxy.$confirm('您确定报名该投标吗？', '报名', {
    confirmButtonText: '确定',
    cancelButtonText: '取消'
  }).then(() => {
    return addEnterpriseBidding({ enterpriseId: enterpriseId.value, bidId: detailData.value.id });
  }).then(() => {
    proxy.$modal.msgSuccess('报名成功');
    getInfo(proxy.$route.query.id);
  });
}

function handleDownload(file) {
  filePath.value = file.filePath;
  open.value = true;
}

function downloadFile() {
  proxy.$modal.msgSuccess('验证成功');
  open.value = false;
  proxy.$download.resource(filePath.value);
}

function handlePrint() {
  window.print();
}

getEnterprise().then(response => {
  enterpriseId.value = response.data.id;
  getInfo(proxy.$route.query.id);
});

getInfo(proxy.$route.query.id);
</script>
