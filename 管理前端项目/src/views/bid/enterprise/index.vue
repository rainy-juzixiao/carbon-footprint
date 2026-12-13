<template>
    <div class="app-container">
        <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="68px">
            <el-form-item label="企业名称" prop="name">
                <el-input v-model="queryParams.name" placeholder="请输入企业名称" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item>
                <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
                <el-button icon="Refresh" @click="resetQuery">重置</el-button>
            </el-form-item>
        </el-form>

        <el-table v-loading="loading" :data="enterpriseList">
            <el-table-column label="编号" align="center" prop="id" />
            <el-table-column label="企业名称" align="center" prop="name" />
            <el-table-column label="开户行地址" align="center" prop="addr" />
            <el-table-column label="开户银行" align="center" prop="bank" />
            <el-table-column label="银行账号" align="center" prop="account" />
            <el-table-column label="统一社会信用代码" align="center" prop="usci" />
            <el-table-column label="公司注册地址" align="center" prop="address" />
            <el-table-column label="企业性质" align="center" prop="enterpriseNature">
                <template #default="scope">
                    <dict-tag :options="enterprise_nature" :value="scope.row.enterpriseNature" />
                </template>
            </el-table-column>
            <el-table-column label="成立日期" align="center" prop="doe" width="180">
                <template #default="scope">
                    <span>{{ parseTime(scope.row.doe, '{y}-{m}-{d}') }}</span>
                </template>
            </el-table-column>
            <el-table-column label="法人/负责人" align="center" prop="corpn" />
            <el-table-column label="法人/负责人身份证" align="center" prop="corpnIdcard" />
            <el-table-column label="单位联系地址" align="center" prop="contactAddress" />
            <el-table-column label="经营范围" align="center" prop="businessScope" />
            <el-table-column label="公司简介" align="center" prop="profile" />
            <el-table-column label="营业执照扫描件" align="center" prop="businessLicenseImage" width="100">
                <template #default="scope">
                    <image-preview :src="scope.row.businessLicenseImage" :width="50" :height="50" />
                </template>
            </el-table-column>
            <el-table-column label="营业执照有效期" align="center" prop="businessLicenseGp" />
            <el-table-column label="法人/负责人身份证扫描件" align="center" prop="corpnIdcardImage" width="100">
                <template #default="scope">
                    <image-preview :src="scope.row.corpnIdcardImage" :width="50" :height="50" />
                </template>
            </el-table-column>
            <el-table-column label="注册电话" align="center" prop="registrationPhone" />
            <el-table-column label="注册地址" align="center" prop="contactAddr" />
            <el-table-column label="注册资本" align="center" prop="registeredCapital" />
            <el-table-column label="实缴资本" align="center" prop="paidinCapital" />
            <el-table-column label="开户许可证/基本户存款信息证" align="center" prop="accountLicence" width="100">
                <template #default="scope">
                    <image-preview :src="scope.row.accountLicence" :width="50" :height="50" />
                </template>
            </el-table-column>
            <el-table-column label="总额度" align="center" prop="money" />
            <el-table-column label="审核状态" align="center" prop="pass">
                <template #default="scope">
                    <span v-if="scope.row.pass">已通过</span>
                    <span v-else>未通过</span>
                </template>
            </el-table-column>
            <el-table-column label="行业" align="center" prop="industry">
                <template #default="scope">
                    <dict-tag :options="industry_list" :value="scope.row.industry" />
                </template>
            </el-table-column>
            <el-table-column label="操作" align="center" class-name="small-padding fixed-width" fixed="right">
                <template #default="scope">
                    <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)"
                        v-hasPermi="['bid:enterprise:edit']">详细
                    </el-button>
                </template>
            </el-table-column>
        </el-table>

        <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
            v-model:limit="queryParams.pageSize" @pagination="getList" />

        <!-- 添加或修改投标企业信息对话框 -->
        <el-dialog :title="title" v-model="open" width="1000px" append-to-body>
            <el-form ref="enterpriseRef" :model="form" :rules="rules" label-width="125px">
                <el-row>
                    <el-form-item label="企业名称" prop="name">
                        <el-input v-model="form.name" placeholder="请输入企业名称" disabled />
                    </el-form-item>
                    <el-form-item label="简称" prop="shortName">
                        <el-input v-model="form.shortName" placeholder="请输入简称" disabled />
                    </el-form-item>
                </el-row>
                <el-row>
                    <el-form-item label="开户行地址" prop="addr">
                        <el-input v-model="form.addr" placeholder="请输入开户行地址" disabled />
                    </el-form-item>
                    <el-form-item label="开户银行" prop="bank">
                        <el-input v-model="form.bank" placeholder="请输入开户银行" disabled />
                    </el-form-item>
                    <el-form-item label="银行账号" prop="account">
                        <el-input v-model="form.account" placeholder="请输入银行账号" disabled />
                    </el-form-item>
                </el-row>
                <el-row>
                    <el-form-item label="联系人" prop="contact">
                        <el-input v-model="form.contact" placeholder="请输入联系人" disabled />
                    </el-form-item>
                    <el-form-item label="联系电话" prop="contactTel">
                        <el-input v-model="form.contactTel" placeholder="请输入联系电话" disabled />
                    </el-form-item>
                    <el-form-item label="统一社会信用代码" prop="usci">
                        <el-input v-model="form.usci" placeholder="请输入统一社会信用代码" disabled />
                    </el-form-item>
                </el-row>
                <el-row>
                    <el-form-item label="公司注册地址" prop="address">
                        <el-input v-model="form.address" placeholder="请输入公司注册地址" disabled />
                    </el-form-item>
                    <el-form-item label="企业性质" prop="enterpriseNature">
                        <el-select v-model="form.enterpriseNature" placeholder="请选择企业性质" disabled>
                            <el-option v-for="dict in enterprise_nature" :key="dict.value" :label="dict.label"
                                :value="dict.value"></el-option>
                        </el-select>
                    </el-form-item>
                    <el-form-item label="成立日期" prop="doe">
                        <el-date-picker clearable v-model="form.doe" type="date" value-format="YYYY-MM-DD"
                            placeholder="请选择成立日期" disabled />
                    </el-form-item>
                </el-row>
                <el-row>
                    <el-form-item label="法人/负责人" prop="corpn">
                        <el-input v-model="form.corpn" placeholder="请输入法人/负责人" disabled />
                    </el-form-item>
                    <el-form-item label="法人/负责人身份证" prop="corpnIdcard">
                        <el-input v-model="form.corpnIdcard" placeholder="请输入法人/负责人身份证" disabled />
                    </el-form-item>
                    <el-form-item label="单位联系地址" prop="contactAddress">
                        <el-input v-model="form.contactAddress" type="textarea" placeholder="请输入内容" disabled />
                    </el-form-item>
                </el-row>
                <el-row>
                    <el-form-item label="经营范围" prop="businessScope">
                        <el-input v-model="form.businessScope" placeholder="请输入经营范围" disabled />
                    </el-form-item>
                    <el-form-item label="营业执照有效期" prop="businessLicenseGp">
                        <el-input v-model="form.businessLicenseGp" placeholder="请输入营业执照有效期" disabled />
                    </el-form-item>
                </el-row>
                <el-row>
                    <el-form-item label="注册电话" prop="registrationPhone">
                        <el-input v-model="form.registrationPhone" placeholder="请输入注册电话" disabled />
                    </el-form-item>
                    <el-form-item label="注册地址" prop="contactAddr">
                        <el-input v-model="form.contactAddr" placeholder="请输入注册地址" disabled/>
                    </el-form-item>
                    <el-form-item label="注册资本" prop="registeredCapital">
                        <el-input v-model="form.registeredCapital" placeholder="请输入注册资本" disabled />
                    </el-form-item>
                    <el-form-item label="实缴资本" prop="paidinCapital">
                        <el-input v-model="form.paidinCapital" placeholder="请输入实缴资本" disabled/>
                    </el-form-item>
                </el-row>
                <el-row>
                    <el-form-item label="总额度" prop="money">
                        <el-input v-model="form.money" placeholder="请输入总额度" disabled />
                    </el-form-item>
                    <el-form-item label="审核状态" prop="pass">
                        <el-select v-model="form.pass" placeholder="请选择审核状态" disabled>
                            <el-option label="通过" :value="true"></el-option>
                            <el-option label="驳回" :value="false"></el-option>
                        </el-select>
                    </el-form-item>
                    <el-form-item label="行业" prop="industry">
                        <el-select v-model="form.industry" placeholder="请选择行业" disabled>
                            <el-option v-for="dict in industry_list" :key="dict.value" :label="dict.label"
                                :value="dict.value"></el-option>
                        </el-select>
                    </el-form-item>
                </el-row>
                <el-row>
                    <el-form-item label="营业执照扫描件" prop="businessLicenseImage">
                        <image-preview :src="form.businessLicenseImage" width="200px" height="200px" />
                    </el-form-item>
                    <el-form-item label="法人/负责人身份证扫描件" prop="corpnIdcardImage">
                        <image-preview :src="form.corpnIdcardImage" width="200px" height="200px" />
                    </el-form-item>
                    <el-form-item label="开户许可证/基本户存款信息证" prop="accountLicence">
                        <image-preview :src="form.accountLicence" width="200px" height="200px" />
                    </el-form-item>
                </el-row>
            </el-form>
            <template #footer>
                <div class="dialog-footer">
                    <el-button type="primary" @click="submitForm(false)">驳 回</el-button>
                    <el-button type="warning" @click="submitForm(true)">通 过</el-button>
                    <el-button @click="cancel">取 消</el-button>
                </div>
            </template>
        </el-dialog>
    </div>
</template>

<script setup name="Enterprise">
import { listEnterprise, getEnterprise, delEnterprise, addEnterprise, updateEnterprise, exportEnterprise } from "@/api/bid/enterprise";
import { ElMessageBox } from 'element-plus';
const { proxy } = getCurrentInstance();
const { enterprise_nature } = proxy.useDict('enterprise_nature');
const { audit_status } = proxy.useDict('audit_status');
const { industry_list } = proxy.useDict('industry_list');

const enterpriseList = ref([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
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
    }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询投标企业信息列表 */
function getList() {
    loading.value = true;
    listEnterprise(queryParams.value).then(response => {
        enterpriseList.value = response.rows;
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
        userName: null,
        affiliation: null,
        password: null,
        salt: null,
        mobile: null,
        name: null,
        shortName: null,
        addr: null,
        bank: null,
        account: null,
        taxNo: null,
        contact: null,
        contactTel: null,
        usci: null,
        address: null,
        enterpriseNature: null,
        doe: null,
        corpn: null,
        corpnIdcard: null,
        contactAddress: null,
        businessScope: null,
        profile: null,
        businessLicenseImage: null,
        businessLicenseGp: null,
        corpnIdcardImage: null,
        registrationPhone: null,
        contactAddr: null,
        registeredCapital: null,
        paidinCapital: null,
        accountLicence: null,
        money: null,
        createBy: null,
        createTime: null,
        updateBy: null,
        updateTime: null,
        remark: null,
        pass: null,
        industry: null,
    };
    proxy.resetForm("enterpriseRef");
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

/** 修改按钮操作 */
function handleUpdate(row) {
    reset();
    const _id = row.id || ids.value
    getEnterprise(_id).then(response => {
        form.value = response.data;
        open.value = true;
        title.value = "修改投标企业信息";
    });
}

function submitForm(pass) {
    form.value.pass = pass;
    proxy.$refs["enterpriseRef"].validate(valid => {
        if (valid) {
            if (form.value.id != null) {
                updateEnterprise(form.value).then(response => {
                    proxy.$modal.msgSuccess("审核完成");
                    open.value = false;
                    getList();
                });
            } else {
                addEnterprise(form.value).then(response => {
                    proxy.$modal.msgSuccess("新增成功");
                    open.value = false;
                    getList();
                });
            }
        }
    });
}

getList();
</script>
