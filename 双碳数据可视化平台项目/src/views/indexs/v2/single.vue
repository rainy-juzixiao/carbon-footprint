<template>
    <div class="main">
        <div id="graph"></div>
    </div>
</template>

<script setup>
import { onMounted } from 'vue';
import * as echarts from 'echarts';

onMounted(() => {
    let chartDom = document.getElementById('graph');
    let myChart = echarts.init(chartDom);

    let option = {
        tooltip: {
            trigger: 'axis'
        },
        xAxis: {
            type: 'category',
            boundaryGap: false,
            data: ['2月', '3月', '4月', '5月']
        },
        yAxis: {
            type: 'value',
            axisLabel: {
                formatter: '{value} %'
            }
        },
        series: [
            {
                name: '产品检验不合格率',
                type: 'line',
                data: [2.4, 2.1, 1.9, 1.6],
            },
            {
                name: '生产采样不合格率',
                type: 'line',
                data: [3.8, 3.3, 3.5, 2.8],
            }
        ]
    };

    option && myChart.setOption(option);
});
</script>

<style lang='scss' scoped>
.main {
    width: 100%;
    height: 100%;
}

#graph {
    width: 100%;
    height: 100%;
}
</style>