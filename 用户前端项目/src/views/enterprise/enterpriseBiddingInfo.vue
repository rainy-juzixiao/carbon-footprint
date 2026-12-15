<template>
  <div class="detail">
    <el-breadcrumb separator="/" class="breadcrumb">
      <el-breadcrumb-item :to="{ path: '/index' }">主页</el-breadcrumb-item>
      <el-breadcrumb-item :to="{ path: '/enterprise/myBidding' }">参标项目</el-breadcrumb-item>
      <el-breadcrumb-item>参标项目详情</el-breadcrumb-item>
    </el-breadcrumb>

    <div class="content">
      <el-countdown v-if="bidding.endDate" :value="dayjs(bidding.endDate).endOf('day')" format="D天 HH时 mm分 ss秒"
        style="text-align: center" :value-style="{ color: expired ? 'red' : 'black' }" @finish="expired = true">
        <template #title><span style="color: green">距离招投标结束</span></template>
      </el-countdown>
      <span class="title">{{ bidding.bidTitle }}</span>
      <dict-tag :options="enterprisebidding_status" :value="bidding.status" />

      <el-steps align-center finish-status="success" :active="step">
        <el-step title="报名" />
        <el-step title="提交材料" />
        <el-step title="开标结果" />
      </el-steps>

      <router-link v-if="project.id" :to="{ path: '/bid/biddingInfo', query: { id: project.id } }">
        <el-descriptions title="项目信息" border :column="1">
          <el-descriptions-item label="项目标题">{{ project.bidTitle }}</el-descriptions-item>
          <el-descriptions-item label="发布时间">{{ project.bidPublishDatetime }}</el-descriptions-item>
          <el-descriptions-item label="发布企业">{{ project.bidPublisher }}</el-descriptions-item>
          <el-descriptions-item label="内容简介">{{ html2Text(project.bidContent) }}</el-descriptions-item>
        </el-descriptions>
      </router-link>

      <EnterpriseInfoPanel :data-source="enterprise" text="确认信息" @handle-update="proxy.$modal.msgSuccess('企业信息已确认')" />

      <el-card shadow="never">
        <template #header>
          <span>{{ readonly ? '已提交资料' : '资料上传提交' }}</span>
        </template>
        <el-row>
          <el-col :xs="24" :sm="8">
            <h4>上传身份证</h4>
            <image-preview v-if="readonly" :src="bidding.idCard" :width="148" :height="148" />
            <image-upload v-else v-model="bidding.idCard" :limit="1" :is-show-tip="false" />
          </el-col>
          <el-col :xs="24" :sm="8">
            <h4>签字</h4>
            <sign-board v-if="!readonly" :width="300" :height="148" @confirm="handleSign" />
            <image-preview v-else-if="signature" :src="signatureSrc" :width="148" :height="148" />
            <span v-else-if="readonly">暂无签名图片</span>
          </el-col>
          <el-col :xs="24" :sm="8">
            <h4>身份证签名水印图片</h4>
            <div v-if="bidding.idCard" style="position: relative; display: inline-block">
              <image-preview :src="bidding.idCard" :width="148" :height="148" />
              <span
                style="position: absolute; inset: 0; display: grid; place-items: center; transform: rotate(-25deg); opacity: .6">仅限本项目投标使用</span>
            </div>
            <span v-else>暂无身份证图片</span>
          </el-col>
        </el-row>
        <el-divider />
        <div v-if="!readonly">请上传本项目要求的投标资料</div>
          <file-upload v-if="!readonly" :value="fileList" :file-size="100" :limit="10"
            :file-type="['pdf', 'zip', 'rar', 'png', 'jpg', 'jpeg']" @input="fileList = $event" />
        <el-space v-else direction="vertical">
          <el-link v-for="file in fileList" :key="file.filePath" :href="file.url" target="_blank">
            {{ file.originalFileName }}
          </el-link>
        </el-space>
        <div style="text-align: right">
          <el-button>
            <router-link to="/enterprise/myBidding">返回</router-link>
          </el-button>
          <el-button v-if="!readonly" type="primary" :disabled="expired" :loading="submitting"
            @click="submitForm">提交</el-button>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { dayjs } from 'element-plus';
import request from '@/utils/request';
import { getBidding } from '@/api/bid/bidding';
import { html2Text } from '@/utils';
import ImageUpload from '@/components/ImageUpload/index.vue';
import SignBoard from '@/components/SignBoard/SignBoard.vue';
import { getEnterprise } from '@/api/bid/enterprise';
import { getEnterpriseBidding, updateEnterpriseBidding } from '@/api/bid/enterpriseBidding';
import EnterpriseInfoPanel from '@/layout/components/platform/enterpriseInfoPanel.vue';
import useUserStore from '@/store/modules/user';

const { proxy } = getCurrentInstance();
const submitting = ref(false);
const enterprise = ref({});
const bidding = ref({});
const fileList = ref([]);
const route = useRoute();
const readonly = computed(() => route.query.readonly === '1');
const enterprisebidding_status = ref([]);
const project = ref({});
const expired = ref(false);
const step = ref(1);
const signature = ref(null);
const signatureSrc = computed(() => signature.value?.filePath || signature.value?.fileName || '');

function handleSign({ canvas }) {
  canvas.toBlob(async (blob) => {
    if (!blob) {
      proxy.$modal.msgError('签名图片生成失败');
      return;
    }
    const formData = new FormData();
    formData.append('file', blob, `${Date.now()}.png`);
    try {
      const response = await request({
        url: '/common/upload',
        method: 'post',
        data: formData
      });
      const upload = response.data || response;
      if (!upload.fileName) {
        proxy.$modal.msgError('签名图片上传失败');
        return;
      }
      signature.value = {
        fileName: upload.fileName,
        originalFileName: upload.originalFileName,
        filePath: upload.fileName,
        url: upload.url || proxy.getBaseUrl() + upload.fileName
      };
    } catch {
      proxy.$modal.msgError('签名图片上传失败');
    }
  }, 'image/png');
}

function submitForm() {
  if (!fileList.value.some(file => file.fileName)) {
    proxy.$modal.msgWarning('请先上传资料');
    return;
  }
  submitting.value = true;
  updateEnterpriseBidding({
    id: bidding.value.id,
    idCard: bidding.value.idCard,
    status: 0,
    filesList: [
      ...fileList.value.filter(file => file.fileName).map(file => ({
        fileName: file.originalFileName || file.fileName,
        filePath: file.fileName
      })),
      ...(signature.value?.filePath ? [{
        fileName: signature.value.originalFileName || signature.value.fileName,
        filePath: signature.value.filePath,
        remark: 'signature'
      }] : [])
    ]
  }).then(() => {
    submitting.value = false;
    proxy.$modal.msgSuccess('提交成功');
    proxy.$router.push('/enterprise/myBidding');
  });
}

proxy.getDicts('enterprisebidding_status').then(response => {
  enterprisebidding_status.value = response.data.map(item => ({
    label: item.dictLabel,
    value: item.dictValue
  }));
});

getEnterprise(useUserStore.state.userId).then(response => {
  enterprise.value = response.data;
});

getEnterpriseBidding(route.query.id).then(response => {
  bidding.value = response.data;
  const files = response.data.filesList || [];
  const signatureFile = files.find(file => file.remark === 'signature' && file.filePath);
  signature.value = signatureFile ? {
    fileName: signatureFile.filePath,
    originalFileName: signatureFile.fileName,
    filePath: signatureFile.filePath
  } : null;
  step.value = bidding.value.status == 3 ? 3 : files.some(file => file.filePath && file.remark !== 'signature') ? 2 : 1;
  getBidding(bidding.value.bidId).then(response => {
    project.value = response.data;
  });
  fileList.value = files.filter(file => file.filePath && file.remark !== 'signature').map(file => ({
    fileName: file.filePath,
    originalFileName: file.fileName,
    filePath: file.filePath,
    url: proxy.getBaseUrl() + file.filePath
  }));
});
</script>

<style lang="scss" scoped>
.detail {
  .breadcrumb {
    height: 21px;
    font-family: MicrosoftYaHei, sans-serif;
    font-size: 14px;
    font-weight: normal;
    line-height: 21px;
    letter-spacing: 0em;
    margin-left: 30px
  }

  .content {
    margin: 14px 30px 44px 30px;
    background: #FFFFFF;
    border-radius: 10px;
    opacity: 1;
    display: flex;
    flex-direction: column;

    .title {
      font-family: MicrosoftYaHei, sans-serif;
      height: 35px;
      opacity: 1;
      font-size: 24px;
      font-weight: bold;
      text-align: center;
      letter-spacing: 0em;
      color: #3D3D3D;
      margin-top: 24px;
    }
  }

  margin-left: 15%;
  margin-right: 15%;
}
</style>
