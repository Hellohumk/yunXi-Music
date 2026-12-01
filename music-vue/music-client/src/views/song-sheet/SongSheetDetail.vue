<template>
  <el-container>
    <el-aside class="album-slide">
      <el-image class="album-img" fit="contain" :src="attachImageUrl(songDetails.pic)" />
      <h3 class="album-info">{{ songDetails.title }}</h3>
    </el-aside>
    <el-main class="album-main">
      <h1>简介</h1>
      <p>{{ songDetails.introduction }}</p>
      <!--评分-->
      <div class="album-score">
        <div>
          <h3>歌单评分</h3>
          <el-rate v-model="rank" allow-half disabled></el-rate>
        </div>
        <span>{{ rank * 2 }}</span>
        <div>
          <h3>{{ assistText }} {{ score * 2 }}</h3>
          <el-rate allow-half v-model="score" :disabled="disabledRank" @click="pushValue()"></el-rate>
        </div>
      </div>
      <!--歌曲-->
      <song-list class="album-body" :songList="currentSongList"></song-list>
      <comment :playId="songListId" :type="1"></comment>
    </el-main>
  </el-container>
</template>

<script lang="ts">
import { defineComponent, ref, computed, getCurrentInstance } from "vue";
import { useStore } from "vuex";
import mixin from "@/mixins/mixin";
import SongList from "@/components/SongList.vue";
import Comment from "@/components/Comment.vue";
import { HttpManager } from "@/api";

export default defineComponent({
  components: {
    SongList,
    Comment,
  },
  setup() {
    const { proxy } = getCurrentInstance();
    const store = useStore();
    const { checkStatus } = mixin();

    const currentSongList = ref([]); // 存放的音乐
    const idList = ref([]); // 存放的歌曲ID列表

    const songListId = ref(""); // 歌单 ID
    const score = ref(0);
    const rank = ref(0);
    const disabledRank = ref(false);
    const assistText = ref("评价");
    // const evaluateList = ref(["很差", "较差", "还行", "推荐", "力推"]);
    const songDetails = computed(() => store.getters.songDetails); // 单个歌单信息
    const userId = computed(() => store.getters.userId);

    songListId.value = songDetails.value.id; // 给歌单ID赋值

    // 收集歌单里面的歌曲
    async function getSongId(id) {
    let result : ResponseBody = null;
    if(id == 166){
      //传入就是一个idList
      result = (await HttpManager.getRecommendSongListId(userId.value)) as ResponseBody;
      for(let item of result.data) {
        idList.value.push(item);
      }
    }else{
      //传入是个只装id的对象
      result = (await HttpManager.getListSongOfSongId(id)) as ResponseBody;
      for(let item of result.data) {
        idList.value.push(item.songId);
      }
    }
      //alert(result.data);

      // 获取歌单里的歌曲信息
      for (let id of idList.value) {
        // 获取单里的歌曲
        //alert(JSON.stringify(item.songId));
        const resultSong = (await HttpManager.getSongOfId(id)) as ResponseBody;
        //alert(JSON.stringify(resultSong.data));
        currentSongList.value.push(resultSong.data);
      }
    }
    /**
     * 获取歌曲的排名
     *
     * @param id 歌曲列表的ID
     * @returns 无返回值
     */
    async function getRank(id) {
      const result = (await HttpManager.getRankOfSongListId(id)) as ResponseBody;
      //alert(JSON.stringify(result));
      rank.value = result.data / 2;
    }
    /**
     * 获取用户排名的异步函数
     *
     * @param userId 用户ID
     * @param songListId 歌单ID
     */
    async function getUserRank(userId, songListId) {
      const result = (await HttpManager.getUserRank(userId, songListId)) as ResponseBody;
      score.value = result.data / 2;
      //alert(JSON.stringify(result));
      //alert(JSON.stringify(score));
      if(!result.success){
        //alert("不成功");
        disabledRank.value = false;
      }
      else{
        disabledRank.value = true;
        assistText.value = "已评价";
      }
  
    }
    // 提交评分
    async function pushValue() {
      if (disabledRank.value || !checkStatus()) return;

       const params = {
        songListId: songListId.value,
        consumerId: userId.value,
        score: score.value * 2,
      };

      try {
        const result = (await HttpManager.setRank(params)) as ResponseBody;
        //alert(JSON.stringify(result));
        (proxy as any).$message({
          message: result.message,
          type: result.type,
        });
        if (result.success) {
          getRank(songListId.value);
          disabledRank.value = true;
          assistText.value = "已评价";
        }
      } catch (error) {
        console.error(error);
      }
    }

    getUserRank(userId.value, songListId.value);
    getRank(songListId.value); // 获取评分
    getSongId(songListId.value); // 获取歌单里面的歌曲ID

    return {
      songDetails,
      rank,
      score,
      disabledRank,
      assistText,
      currentSongList,
      songListId,
      attachImageUrl: HttpManager.attachImageUrl,
      pushValue,
    };
  },
});
</script>

<style lang="scss" scoped>
@import "@/assets/css/var.scss";

.album-slide {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-top: 20px;

  .album-img {
    height: 250px;
    width: 250px;
    border-radius: 10%;
  }

  .album-info {
    width: 70%;
    padding-top: 2rem;
  }
}

.album-main {
  h1 {
    font-size: 22px;
  }

  p {
    color: rgba(0, 0, 0, 0.5);
    margin: 10px 0 20px 0px;
  }
  /*歌单打分*/
  .album-score {
    display: flex;
    align-items: center;
    margin: 1vw;

    h3 {
      margin: 10px 0;
    }
    span {
      font-size: 60px;
    }
    & > div:last-child {
      margin-left: 10%;
    }
  }

  .album-body {
    margin: 20px 0 20px 0px;
  }
}

@media screen and (min-width: $sm) {
  .album-slide {
    position: fixed;
    width: 400px;
  }
  .album-main {
    min-width: 600px;
    padding-right: 10vw;
    margin-left: 400px;
  }
}

@media screen and (max-width: $sm) {
  .album-slide {
    display: none;
  }
}
</style>
