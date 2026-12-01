<template>
  <el-row :gutter="20">
    <el-col :span="6">
      <el-card shadow="hover" :body-style="{ padding: '0px' }">
        <div class="card-content">
          <div class="card-left">
            <el-icon><User /></el-icon>
          </div>
          <div class="card-right">
            <div class="card-num">{{ userCount }}</div>
            <div>用户总数</div>
          </div>
        </div>
      </el-card>
    </el-col>
    <el-col :span="6">
      <el-card shadow="hover" :body-style="{ padding: '0px' }">
        <div class="card-content">
          <div class="card-left">
            <el-icon><Headset /></el-icon>
          </div>
          <div class="card-right">
            <div class="card-num">{{ songCount }}</div>
            <div>歌曲总数</div>
          </div>
        </div>
      </el-card>
    </el-col>
    <el-col :span="6">
      <el-card shadow="hover" :body-style="{ padding: '0px' }">
        <div class="card-content">
          <div class="card-left">
            <el-icon><Mic /></el-icon>
          </div>
          <div class="card-right">
            <div class="card-num">{{ singerCount }}</div>
            <div>歌手数量</div>
          </div>
        </div>
      </el-card>
    </el-col>
    <el-col :span="6">
      <el-card shadow="hover" :body-style="{ padding: '0px' }">
        <div class="card-content">
          <div class="card-left">
            <el-icon><Document /></el-icon>
          </div>
          <div class="card-right">
            <div class="card-num">{{ songListCount }}</div>
            <div>歌单数量</div>
          </div>
        </div>
      </el-card>
    </el-col>
  </el-row>
  <el-row :gutter="20">
    <el-col :span="12">
      <h3>用户性别比例</h3>
      <el-card class="cav-info" shadow="hover" :body-style="{ padding: '0px' }" id="userSex"></el-card>
    </el-col>
    <el-col :span="12">
      <h3>歌曲类型</h3>
      <el-card class="cav-info" shadow="hover" :body-style="{ padding: '0px' }" id="songStyle"></el-card>
    </el-col>
  </el-row>
  <el-row :gutter="20">
    <el-col :span="12">
      <h3>歌手性别比例</h3>
      <el-card class="cav-info" shadow="hover" :body-style="{ padding: '0px' }" id="singerSex"></el-card>
    </el-col>
    <el-col :span="12">
      <h3>歌手国籍</h3>
      <el-card class="cav-info" shadow="hover" :body-style="{ padding: '0px' }" id="country"></el-card>
    </el-col>
  </el-row>
</template>
<script lang="ts" setup>
import { ref, reactive } from "vue";
import * as echarts from "echarts";
import { Mic, Document, User, Headset } from "@element-plus/icons-vue";
import { HttpManager } from "@/api/index";

const userCount = ref(0);
const songCount = ref(0);
const singerCount = ref(0);
const songListCount = ref(0);
const userSex = reactive({
  series: [
    {
      type: "pie",
      data: [
        {
          value: 0,
          name: "男",
        },
        {
          value: 0,
          name: "女",
        },
      ],
    },
  ],
});
const songStyle = reactive({
  xAxis: {
    type: "category",
    data: ["华语", "粤语", "欧美", "日韩", "BGM", "轻音乐", "乐器"],
  },
  yAxis: {
    type: "value",
  },
  series: [
    {
      data: [0, 0, 0, 0, 0, 0, 0],
      type: "bar",
      barWidth: "20%",
    },
  ],
});
const singerSex = reactive({
  series: [
    {
      type: "pie",
      data: [
        {
          value: 0,
          name: "男",
        },
        {
          value: 0,
          name: "女",
        },
      ],
    },
  ],
});
const country = reactive({
  xAxis: {
    type: "category",
    data: [
      "中国",
      "韩国",
      "意大利",
      "新加坡",
      "美国",
      // "马来西亚",
      "西班牙",
      "日本",
    ],
  },
  yAxis: {
    type: "value",
  },
  series: [
    {
      data: [0, 0, 0, 0, 0, 0, 0],
      type: "bar",
      barWidth: "20%",
    },
  ],
});

function setSex(sex: number, arr: any[]) {
  let value = 0;
  const name = sex === 0 ? "男" : "女";
  for (let item of arr) {
    if (sex === item.sex) {
      value++;
    }
  }
  return { value, name };
}

// 获取所有用户信息
HttpManager.getAllUser()
 .then((res) => {
    const result = res as ResponseBody;
    userCount.value = result.data.length;
    userSex.series[0].data = [setSex(0, result.data), setSex(1, result.data)];

    const userSexElement = document.getElementById("userSex");
    if (userSexElement) {
      const userSexChart = echarts.init(userSexElement);
      userSexChart.setOption(userSex);
    } else {
      console.error('未找到用户性别比例图表的 DOM 元素');
    }
  })
 .catch((error) => {
    console.error('获取用户信息失败:', error);
  });

// 获取所有歌曲信息
HttpManager.getAllSong()
 .then((res) => {
    songCount.value = (res as ResponseBody).data.length;
  })
 .catch((error) => {
    console.error('获取歌曲信息失败:', error);
  });

// 获取所有歌单信息
HttpManager.getSongList()
 .then((res) => {
    const result = res as ResponseBody;
    songListCount.value = result.data.length;
    for (let item of result.data) {
      for (let i = 0; i < songStyle.xAxis.data.length; i++) {
        if (item.style.includes(songStyle.xAxis.data[i])) {
          songStyle.series[0].data[i]++;
        }
      }
    }

    const songStyleElement = document.getElementById("songStyle");
    if (songStyleElement) {
      const songStyleChart = echarts.init(songStyleElement);
      songStyleChart.setOption(songStyle);
    } else {
      console.error('未找到歌曲类型图表的 DOM 元素');
    }
  })
 .catch((error) => {
    console.error('获取歌单信息失败:', error);
  });

// 获取所有歌手信息
HttpManager.getAllSinger()
 .then((res) => {
    const result = res as ResponseBody;
    singerCount.value = result.data.length;
    singerSex.series[0].data = [setSex(0, result.data), setSex(1, result.data)];

    const singerSexElement = document.getElementById("singerSex");
    if (singerSexElement) {
      const singerSexChart = echarts.init(singerSexElement);
      singerSexChart.setOption(singerSex);
    } else {
      console.error('未找到歌手性别比例图表的 DOM 元素');
    }

    for (let item of result.data) {
      for (let i = 0; i < country.xAxis.data.length; i++) {
        if (item.location.includes(country.xAxis.data[i])) {
          country.series[0].data[i]++;
        }
      }
    }

    const countryElement = document.getElementById("country");
    if (countryElement) {
      const countryChart = echarts.init(countryElement);
      countryChart.setOption(country);
    } else {
      console.error('未找到歌手国籍图表的 DOM 元素');
    }
  })
 .catch((error) => {
    console.error('获取歌手信息失败:', error);
  });
</script>

<style scoped>
.card-content {
  display: flex;
  align-items: center;
  justify-content: space-around;
  height: 100px;
  padding-left: 20%;
  text-align: center;
}

.card-left {
  display: flex;
  font-size: 3rem;
}

.card-right {
  flex: 1;
  font-size: 14px;
}

.card-num {
  font-size: 30px;
  font-weight: bold;
}

h3 {
  margin: 10px 0;
  text-align: center;
}
.cav-info {
  border-radius: 6px;
  overflow: hidden;
  height: 250px;
  background-color: white;
}
</style>