<template>
  <!-- 轮播图 -->
  <el-carousel class="swiper-container" type="card" height="20vw" :interval="4000">
    <el-carousel-item v-for="(item, index) in swiperList" :key="index">
      <img :src="item.picImg" />
    </el-carousel-item>
  </el-carousel>

  <!-- 推荐歌单（登录时显示） -->
  <template v-if="isLogin">
    <div class="recommend-playlist">
      <img src="@/assets/images/recommend.jpg" alt="为你推荐" class="recommend-cover" />
      <div class="recommend-info">
        <h3>为你推荐</h3>
        <p>个性化推荐歌单</p>
      </div>
    </div>
  </template>

  <!-- 热门歌单 -->
  <play-list 
    class="play-list-container" 
    title="歌单" 
    path="song-sheet-detail" 
    :playList="displaySongList"
  ></play-list>

  <!-- 热门歌手 -->
  <play-list 
    class="play-list-container" 
    title="歌手" 
    path="singer-detail" 
    :playList="singerList"
  ></play-list>
</template>

<script lang="ts" setup>
import { ref, computed, onMounted } from "vue";
import { useStore } from "vuex";
import PlayList from "@/components/PlayList.vue";
import { swiperList, NavName } from "@/enums";
import { HttpManager } from "@/api";
import mixin from "@/mixins/mixin";

const store = useStore();
const songList = ref([]); // 歌单列表
const singerList = ref([]); // 歌手列表
const { changeIndex } = mixin();

// 计算属性：处理登录状态下的歌单列表（预留位置）
const displaySongList = computed(() => {
  return store.getters.isLogin 
    ? [{ id: '166', name: '为你推荐', pic:'/img/songListPic/recommend.jpg' } as any, ...songList.value] 
    : songList.value;
});

// 登录状态
const isLogin = computed(() => store.getters.isLogin);

try {
  HttpManager.getSongList().then((res) => {
    songList.value = (res as ResponseBody).data.sort().slice(0, 10);
  });

  HttpManager.getAllSinger().then((res) => {
    singerList.value = (res as ResponseBody).data.sort().slice(0, 10);
  });

  onMounted(() => {
    changeIndex(NavName.Home);
  });
} catch (error) {
  console.error(error);
}
</script>

<style lang="scss" scoped>
/* 新增推荐歌单样式（如需样式可自行添加，但根据需求未改动原 style） */
.recommend-playlist {
  width: 90%;
  margin: 20px auto;
  padding: 15px;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 15px;
  
  .recommend-cover {
    width: 80px;
    height: 80px;
    object-fit: cover;
  }
  
  .recommend-info {
    flex-grow: 1;
    
    h3 {
      font-size: 16px;
      margin-bottom: 5px;
    }
    
    p {
      color: #666;
      font-size: 14px;
    }
  }
}
</style>