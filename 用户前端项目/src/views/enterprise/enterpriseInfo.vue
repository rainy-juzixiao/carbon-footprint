<template>
  <div class="content">
    <EnterpriseInfoPanel :data-source="dataSource" text="修改" @handle-update="handleUpdate" />
    <div v-if="dataSource.pass" style="
     
      ">
      审核通过
    </div>
    <el-dialog title="修改" v-model="open" width="1000px" append-to-body>
      <el-form ref="enterpriseRef" :model="form" :rules="rules" label-width="200px">
        <el-row>
          <el-form-item label="企业名称" prop="name">
            <el-input v-model="form.name" placeholder="请输入企业名称" />
          </el-form-item>
          <el-form-item label="统一社会信用代码" prop="usci">
            <el-input v-model="form.usci" placeholder="请输入统一社会信用代码" />
          </el-form-item>
          <el-form-item label="企业注册地址" prop="address">
            <el-input v-model="form.address" placeholder="请输入企业注册地址" />
          </el-form-item>
        </el-row>
        <el-row>
          <el-form-item label="所属机构" prop="affiliation">
            <el-select v-model="form.affiliation" placeholder="请选择所属机构">
              <el-option v-for="dict in enterpriseAffiliation" :key="dict.dictValue" :label="dict.dictLabel"
                :value="dict.dictValue"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="企业性质" prop="enterpriseNature">
            <el-select v-model="form.enterpriseNature" placeholder="请选择企业性质">
              <el-option v-for="dict in enterpriseNature" :key="dict.dictValue" :label="dict.dictLabel"
                :value="dict.dictValue"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="成立日期" prop="doe">
            <el-date-picker clearable v-model="form.doe" type="date" value-format="YYYY-MM-DD" placeholder="请选择成立日期" />
          </el-form-item>
        </el-row>
        <el-row>
          <el-form-item label="法人/负责人" prop="corpn">
            <el-input v-model="form.corpn" placeholder="请输入法人/负责人" />
          </el-form-item>
          <el-form-item label="法人/负责人身份证" prop="corpnIdcard">
            <el-input v-model="form.corpnIdcard" placeholder="请输入法人/负责人身份证" />
          </el-form-item>
        </el-row>
        <el-row>
          <el-form-item label="法人/负责人身份证扫描件" prop="corpnIdcardImage">
            <image-upload v-model="form.corpnIdcardImage" />
          </el-form-item>
        </el-row>
        <el-row>
          <el-form-item label="单位联系地址" prop="contactAddress">
            <el-input v-model="form.contactAddress" type="textarea" placeholder="请输入内容" />
          </el-form-item>
        </el-row>
        <el-row>
          <el-form-item label="经营范围" prop="businessScope">
            <el-input v-model="form.businessScope" placeholder="请输入经营范围" />
          </el-form-item>
          <el-form-item label="公司简介" prop="profile">
            <file-upload v-model="form.profile" />
          </el-form-item>
        </el-row>
        <el-row>
          <el-form-item label="营业执照有效期" prop="businessLicenseGp">
            <el-input v-model="form.businessLicenseGp" placeholder="请输入营业执照有效期" />
          </el-form-item>
        </el-row>
        <el-row>
          <el-form-item label="营业执照扫描件" prop="businessLicenseImage">
            <image-upload v-model="form.businessLicenseImage" />
          </el-form-item>
        </el-row>
        <el-row>
          <el-form-item label="开户行" prop="bank">
            <el-input v-model="form.bank" placeholder="请输入开户行" />
          </el-form-item>
          <el-form-item label="银行账号" prop="account">
            <el-input v-model="form.account" placeholder="请输入银行账号" />
          </el-form-item>
        </el-row>
        <el-row>
          <el-form-item label="开户行地址" prop="addr">
            <el-input v-model="form.addr" placeholder="请输入开户行地址" />
          </el-form-item>
        </el-row>
        <el-row>
          <el-form-item label="单位注册电话" prop="registrationPhone">
            <el-input v-model="form.registrationPhone" placeholder="请输入单位注册电话" />
          </el-form-item>
          <el-form-item label="单位注册地址" prop="contactAddr">
            <el-input v-model="form.contactAddr" placeholder="请输入单位注册地址" />
          </el-form-item>
        </el-row>
        <el-row>
          <el-form-item label="注册资本（万元）" prop="registeredCapital">
            <el-input v-model="form.registeredCapital" placeholder="请输入注册资本" />
          </el-form-item>
          <el-form-item label="实缴资本" prop="paidinCapital">
            <el-input v-model="form.paidinCapital" placeholder="请输入实缴资本" />
          </el-form-item>
        </el-row>
        <el-form-item label="开户许可证/基本户存款信息证" prop="accountLicence">
          <image-upload v-model="form.accountLicence" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { getEnterprise, updateEnterprise } from '@/api/bid/enterprise';
import EnterpriseInfoPanel from '@/layout/components/platform/enterpriseInfoPanel.vue';
import useUserStore from '@/store/modules/user';
import ImageUpload from '@/components/ImageUpload'
import { rules } from './enterpriseInfoData'

let userId = useUserStore.state.userId;

const { proxy } = getCurrentInstance();
const dataSource = ref({});
const open = ref(false);
const enterpriseAffiliation = ref({});
const enterpriseNature = ref({});

proxy.getDicts('enterprise_affiliation').then(response => {
  enterpriseAffiliation.value = response.data
});
proxy.getDicts('enterprise_nature').then(response => {
  enterpriseNature.value = response.data
});

function submitForm() {
  proxy.$refs["enterpriseRef"].validate(valid => {
    if (valid) {
      if (form.value.id != null) {
        updateEnterprise(form.value).then(() => {
          proxy.$modal.msgSuccess("修改成功");
          open.value = false;
        });
      } else {
        addEnterprise(form.value).then(() => {
          proxy.$modal.msgSuccess("新增成功");
          open.value = false;
        });
      }
    }
  });
}

let form = ref({});

getEnterprise(userId).then(response => {
  let data = response.data;
  if (!data) {
    proxy.$message.warning("该用户未设置企业信息，请及时填写!");
    return;
  }
  dataSource.value = data;
});

const handleUpdate = (data) => {
  form.value = data;
  open.value = true;
};

</script>

<style lang="scss" scoped>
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

.el-row {
  margin-bottom: 20px;
}

.el-col {
  display: flex;
}

.pass {
  position: absolute;
  top: 50%;
  left: 0;
  width: 85%;
  text-align: center;
  transform: rotateZ(30deg);
  opacity: 0.5;
  font-size: 50px;
  color: green;
  border: 1px;
}
</style>
