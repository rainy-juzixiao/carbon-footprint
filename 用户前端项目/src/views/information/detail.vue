<template>
    <div class="detail">
        <el-breadcrumb separator="/" class="breadcrumb">
            <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item :to="{ path: '/info/list' }">动态列表页</el-breadcrumb-item>
            <el-breadcrumb-item>{{ detailData.title }}</el-breadcrumb-item>
        </el-breadcrumb>

        <div class="content">
            <span class="title">{{ detailData.title }}</span>
            <span class="publish">
                <span>发布者：{{ detailData.publisher }}</span>
                &nbsp;
                &nbsp;
                &nbsp;
                &nbsp;
                <span>发布时间：{{ detailData.publishDatetime }}</span>
            </span>
            <span class="bidContent" v-html="detailData.content"></span>

        </div>
    </div>
</template>

<script setup>
import { getInformation } from "@/api/bid/information";

const { proxy } = getCurrentInstance();

const detailData = ref({});

getInformation(proxy.$route.query.id).then(response => {
    detailData.value = response.data;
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
        min-height: 860px;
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

        .publish {
            font-family: MicrosoftYaHei, sans-serif;
            font-size: 14px;
            font-weight: normal;
            line-height: 22px;
            letter-spacing: 0em;
            color: #333333;
            margin-top: 30px;

            &:nth-child(n + 1) {
                font-family: MicrosoftYaHei, sans-serif;
                font-size: 14px;
                font-weight: normal;
                line-height: 22px;
                letter-spacing: 0em;
                /* 次强调正文标题 */
                color: #333333;
            }

            &:nth-child(n + 2) {
                font-family: MicrosoftYaHei, sans-serif;
                font-size: 14px;
                font-weight: normal;
                line-height: 22px;
                letter-spacing: 0em;
                /* 次强调正文标题 */
                color: #666666;
            }
        }
    }

    .bidContent {
        min-height: 575.34px;
        text-align: left;
        margin: 20px 44px 0 36px;
    }
}
</style>
