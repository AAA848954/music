<template>
  <el-row :gutter="20">
    <!-- 原有统计卡片 -->
    <el-col :span="6">
      <el-card shadow="hover" :body-style="{ padding: '0px' }">
        <div class="card-content">
          <div class="card-left">
            <el-icon><user /></el-icon>
          </div>
          <div class="card-right">
            <div class="card-num">{{ userCount }}</div>
            <div>用户总数</div>
          </div>
        </div>
      </el-card>
      <!-- 用户列表 -->
      <el-card shadow="hover" style="margin-top: 10px; cursor: pointer" @click="toggleUserList">
        <div class="list-header">
          <span>用户列表</span>
          <el-icon><caret-bottom v-if="userListVisible" /><caret-right v-else /></el-icon>
        </div>
        <div v-show="userListVisible" class="data-list">
          <div v-for="user in userList" :key="user.id" class="list-item">
            {{ user.username }}
          </div>
        </div>
      </el-card>
    </el-col>

    <el-col :span="6">
      <el-card shadow="hover" :body-style="{ padding: '0px' }">
        <div class="card-content">
          <div class="card-left">
            <el-icon><headset /></el-icon>
          </div>
          <div class="card-right">
            <div class="card-num">{{ songCount }}</div>
            <div>歌曲总数</div>
          </div>
        </div>
      </el-card>
      <!-- 歌曲列表 -->
      <el-card shadow="hover" style="margin-top: 10px; cursor: pointer" @click="toggleSongList">
        <div class="list-header">
          <span>歌曲列表</span>
          <el-icon><caret-bottom v-if="songListVisible" /><caret-right v-else /></el-icon>
        </div>
        <div v-show="songListVisible" class="data-list">
          <div v-for="song in songList" :key="song.id" class="list-item">
            {{ song.name }}
          </div>
        </div>
      </el-card>
    </el-col>

    <el-col :span="6">
      <el-card shadow="hover" :body-style="{ padding: '0px' }">
        <div class="card-content">
          <div class="card-left">
            <el-icon><mic /></el-icon>
          </div>
          <div class="card-right">
            <div class="card-num">{{ singerCount }}</div>
            <div>歌手数量</div>
          </div>
        </div>
      </el-card>
      <!-- 歌手列表 -->
      <el-card shadow="hover" style="margin-top: 10px; cursor: pointer" @click="toggleSingerList">
        <div class="list-header">
          <span>歌手列表</span>
          <el-icon><caret-bottom v-if="singerListVisible" /><caret-right v-else /></el-icon>
        </div>
        <div v-show="singerListVisible" class="data-list">
          <div v-for="singer in singerList" :key="singer.id" class="list-item">
            {{ singer.name }}
          </div>
        </div>
      </el-card>
    </el-col>

    <el-col :span="6">
      <el-card shadow="hover" :body-style="{ padding: '0px' }">
        <div class="card-content">
          <div class="card-left">
            <el-icon><document /></el-icon>
          </div>
          <div class="card-right">
            <div class="card-num">{{ songListCount }}</div>
            <div>歌单数量</div>
          </div>
        </div>
      </el-card>
      <!-- 歌单列表 -->
      <el-card shadow="hover" style="margin-top: 10px; cursor: pointer" @click="toggleSongListList">
        <div class="list-header">
          <span>歌单列表</span>
          <el-icon><caret-bottom v-if="songListListVisible" /><caret-right v-else /></el-icon>
        </div>
        <div v-show="songListListVisible" class="data-list">
          <div v-for="list in allSongList" :key="list.id" class="list-item">
            {{ list.title }}
          </div>
        </div>
      </el-card>
    </el-col>
  </el-row>
</template>

<script lang="ts" setup>
import { ref } from "vue";
import { Mic, Document, User, Headset, CaretBottom, CaretRight } from "@element-plus/icons-vue";
import { HttpManager } from "@/api";

// 统计数量
const userCount = ref(0);
const songCount = ref(0);
const singerCount = ref(0);
const songListCount = ref(0);

// 列表数据
const userList = ref<UserList[]>([]);
const songList = ref<Song[]>([]);
const singerList = ref<Singer[]>([]);
const allSongList = ref<SongList[]>([]);

// 列表显示状态
const userListVisible = ref(false);
const songListVisible = ref(false);
const singerListVisible = ref(false);
const songListListVisible = ref(false);

// 列表切换函数
const toggleUserList = () => {
  userListVisible.value = !userListVisible.value;
};

const toggleSongList = () => {
  songListVisible.value = !songListVisible.value;
};

const toggleSingerList = () => {
  singerListVisible.value = !singerListVisible.value;
};

const toggleSongListList = () => {
  songListListVisible.value = !songListListVisible.value;
};

// 获取用户列表
HttpManager.getAllUser().then((res) => {
  const result = res as Result<UserList[]>;
  userList.value = result.data;
  userCount.value = result.data.length;
});

// 获取歌曲列表
HttpManager.getAllSong().then((res) => {
  const result = res as Result<Song[]>;
  songList.value = result.data;
  songCount.value = result.data.length;
});

// 获取歌单列表
HttpManager.getSongList().then((res) => {
  const result = res as Result<SongList[]>;
  allSongList.value = result.data;
  songListCount.value = result.data.length;
});

// 获取歌手列表
HttpManager.getAllSinger().then((res) => {
  const result = res as Result<Singer[]>;
  singerList.value = result.data;
  singerCount.value = result.data.length;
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
  border: 2px solid #ccc; /* 加粗边框 */
  border-radius: 6px; /* 加大圆角 */
  box-shadow: 0 2px 4px rgba(0,0,0,0.05); /* 添加轻微阴影 */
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

.list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 20px; /* 加大头部内边距 */
  font-size: 16px; /* 加大标题字体 */
}

/* 核心修改：放大下拉列表 */
.data-list {
  max-height: 50vh;
  overflow-y: auto;
  padding: 15px 20px;
  font-size: 15px;
  border: 2px solid #ccc; /* 加粗边框 */
  border-radius: 6px; /* 加大圆角 */
  box-shadow: 0 2px 4px rgba(0,0,0,0.05); /* 添加轻微阴影 */
}

.list-item {
  padding: 10px 0; /* 增加列表项上下间距 */
  border-bottom: 1px solid #eee;
  line-height: 1.5; /* 增加行高，提升可读性 */
}

.list-item:last-child {
  border-bottom: none;
}

/* 可选：调整滚动条样式（更美观） */
.data-list::-webkit-scrollbar {
  width: 8px;
}
.data-list::-webkit-scrollbar-thumb {
  background-color: #ddd;
  border-radius: 4px;
}
.data-list::-webkit-scrollbar-track {
  background-color: #f5f5f5;
}
</style>
