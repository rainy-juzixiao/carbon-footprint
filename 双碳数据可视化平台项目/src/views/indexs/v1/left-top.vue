<template>
    <ul class="main">
        <li class="user_overview-item">
            <div class="item online">
                <dv-digital-flop :config="config1" style="width:100%;height:100%;" />
            </div>
            <p>耗电量</p>
        </li>
        <li class="user_overview-item">
            <div class="item offline">
                <dv-digital-flop :config="config1" style="width:100%;height:100%;" />
            </div>
            <p>耗水量</p>
        </li>
        <li class="user_overview-item">
            <div class="item laramnum">
                <dv-digital-flop :config="config1" style="width:100%;height:100%;" />
            </div>
            <p>碳排放量</p>
        </li>
    </ul>
</template>

<script setup>
import { currentGET } from '@/api/modules'

const config1 = {
    number: [100],
    content: '{nt}',
    style: {
        fontSize: 30,
    }
}

currentGET("big2").then(res => {
});

</script>
<style lang='scss' scoped>
.main {
    width: '100%';
    height: '100%';
    display: flex;
    justify-content: space-around;
}

p {
    margin-top: 50px;
    text-align: center;
    height: 16px;
    font-size: 16px;
}

.item {
    position: relative;

    width: 160px;
    height: 160px;
    text-align: center;
    background-size: cover;

    &::before {
        position: absolute;
        width: 100%;
        height: 100%;
        content: "";
        top: 0;
        left: 0;
        background-size: cover;
    }
}

.online {
    &::before {
        background-image: url('../../assets/img/left_top_lan.png');
    }
}

.offline {
    &::before {
        background-image: url("../../assets/img/left_top_lv.png");
    }
}

.laramnum {
    &::before {
        background-image: url("../../assets/img/left_top_huang.png");
    }
}
</style>
