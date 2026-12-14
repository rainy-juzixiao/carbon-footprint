<template>
  <div class="detail">
    <el-breadcrumb separator="/">
      <el-breadcrumb-item :to="{ path: '/enterprise/myBidding' }">我的标的</el-breadcrumb-item>
      <el-breadcrumb-item>投标资料提交</el-breadcrumb-item>
    </el-breadcrumb>

    <div class="content">
      <span class="title">{{ bidding.bidTitle }}</span>
      <dict-tag :options="enterprisebidding_status" :value="bidding.status" />

      <EnterpriseInfoPanel :data-source="enterprise" text="确认信息" @handle-update="proxy.$modal.msgSuccess('企业信息已确认')" />

      <el-card shadow="never"> 
        <template #header>
          <span>资料上传提交</span>
        </template>
        <div>请上传本项目要求的投标资料</div>
        <file-upload v-if="!readonly" :value="fileList" :file-size="100" :limit="10"
          :file-type="['pdf', 'zip', 'rar', 'png', 'jpg', 'jpeg']" @input="fileList = $event" />
        <div v-else>
          <el-link v-for="file in fileList" :key="file.filePath" :href="file.url" target="_blank">
            {{ file.originalFileName }}
          </el-link>
        </div>
        <div>
          <el-button>
            <router-link to="/enterprise/myBidding">返回</router-link>
          </el-button>
          <el-button v-if="!readonly" type="primary" :loading="submitting" @click="submitForm">提交</el-button>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { getEnterprise } from '@/api/bid/enterprise'
import { getEnterpriseBidding, updateEnterpriseBidding } from '@/api/bid/enterpriseBidding'
import EnterpriseInfoPanel from '@/layout/components/platform/enterpriseInfoPanel.vue'
import useUserStore from '@/store/modules/user'

const { proxy } = getCurrentInstance()
const submitting = ref(false)
const enterprise = ref({})
const bidding = ref({})
const fileList = ref([])
const route = useRoute()
const readonly = computed(() => route.query.readonly === '1')
const enterprisebidding_status = ref([])

function submitForm() {
  if (!fileList.value.length) {
    proxy.$modal.msgWarning('请先上传投标资料')
    return
  }
  submitting.value = true
  updateEnterpriseBidding({
    id: bidding.value.id,
    status: 0,
    filesList: fileList.value.map(file => ({
      fileName: file.originalFileName || file.fileName,
      filePath: file.fileName
    }))
  }).then(() => {
    submitting.value = false
    proxy.$modal.msgSuccess('报名成功')
    proxy.$router.push('/enterprise/myBidding');
  })
}

proxy.getDicts('enterprisebidding_status').then(response => {
  enterprisebidding_status.value = response.data.map(item => ({
    label: item.dictLabel,
    value: item.dictValue
  }))
});

getEnterprise(useUserStore.state.userId).then(response => {
  enterprise.value = response.data
});

getEnterpriseBidding(route.query.id).then(response => {
  bidding.value = response.data
  fileList.value = response.data.filesList.map(file => ({
    fileName: file.filePath,
    originalFileName: file.fileName,
    filePath: file.filePath,
    url: proxy.getBaseUrl() + file.filePath
  }))
})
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
