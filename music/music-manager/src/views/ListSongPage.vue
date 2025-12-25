<template>
  <el-breadcrumb class="crumbs" separator="/">
    <el-breadcrumb-item v-for="item in breadcrumbList" :key="item.name" :to="{ path: item.path, query: item.query }">
      {{ item.name }}
    </el-breadcrumb-item>
  </el-breadcrumb>

  <div class="container">
    <div class="handle-box">
      <el-input v-model="searchWord" placeholder="筛选关键词"></el-input>
      <el-button type="primary" @click="centerDialogVisible = true">添加歌曲</el-button>
    </div>
    <el-table height="550px" border size="small" :data="tableData" >
      <el-table-column label="ID" prop="id" width="50" align="center"></el-table-column>
      <el-table-column label="歌手-歌曲" prop="name"></el-table-column>
      <el-table-column label="操作" width="90" align="center">
        <template v-slot="scope">
          <el-button type="danger" @click="deleteRow(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>

  <!--添加歌曲-->
  <el-dialog title="添加歌曲" v-model="centerDialogVisible">
    <el-form label-width="80px" :model="registerForm">
      <el-form-item prop="singerName" label="歌手名字">
        <el-input v-model="registerForm.singerName"></el-input>
      </el-form-item>
      <el-form-item prop="songName" label="歌曲名字">
        <el-input v-model="registerForm.songName"></el-input>
      </el-form-item>
    </el-form>
    <template #footer>
      <span class="dialog-footer">
        <el-button @click="centerDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="saveSong()">确 定</el-button>
      </span>
    </template>
  </el-dialog>

  <!-- 删除提示框 -->
  <del-dialog :delVisible="delVisible" @confirm="confirm" @cancelRow="delVisible = $event"></del-dialog>
</template>

<script lang="ts">
import { defineComponent, getCurrentInstance, watch, ref, reactive, computed } from "vue";
import { useStore } from "vuex";
import { HttpManager } from "@/api";
import DelDialog from "@/components/dialog/DelDialog.vue";

export default defineComponent({
  components: {
    DelDialog,
  },
  setup() {
    const { proxy } = getCurrentInstance();
    const store = useStore();

    const tableData = ref([]); // 记录歌曲，用于显示
    const tempDate = ref([]); // 记录歌曲，用于搜索
    const breadcrumbList = computed(() => store.getters.breadcrumbList);

    const searchWord = ref(""); // 记录输入框输入的内容
    watch(searchWord, () => {
      if (searchWord.value === "") {
        tableData.value = tempDate.value;
      } else {
        tableData.value = [];
        for (let item of tempDate.value) {
          if (item.name.includes(searchWord.value)) {
            tableData.value.push(item);
          }
        }
      }
    });

    getData();

    // 获取歌单
    async function getData() {
      tableData.value = [];
      tempDate.value = [];
      // 1. 获取歌单-歌曲关系列表
      const relationResult = (await HttpManager.getListSongOfSongId(
          proxy.$route.query.id
      )) as Result;
      const relationList = relationResult.data as SongRelation[];
      const songList: Song[] = [];
      for (const relation of relationList) {
        // 2. 获取单首歌曲详情
        const songResult = (await HttpManager.getSongOfId(relation.songId)) as Result;
        const songDetail = songResult.data as Song[];
        if (songDetail.length > 0) {
          songList.push(songDetail[0]); // 取第一个元素
        }
      }
      // 3. 赋值并同步临时数据
      tableData.value = songList;
      tempDate.value = songList;
    }
    /**
     * 添加
     */
    const centerDialogVisible = ref(false);
    const registerForm = reactive({
      singerName: "",
      songName: "",
    });

    // 获取要添加歌曲的ID
    async function saveSong() {
      if (!registerForm.songName.trim()) {
        (proxy as any).$message.error("歌曲名称不能为空，请输入歌曲名");
        return;
      }
      const id = `${registerForm.singerName}-${registerForm.songName}`;
      try {
        const result = (await HttpManager.getSongOfSingerName(id)) as Result;
        const song = result.data as Song;
        // 新增判断：当接口返回空数据或未找到时
        if (!song || (Array.isArray(song) && song.length === 0)) {
          (proxy as any).$message.warning(`未找到「${registerForm.singerName}-${registerForm.songName}」对应的歌曲`);
          centerDialogVisible.value = false;
          return;
        }
        if (song) {
          await addSong(song[0].id);
        } else {
          (proxy as any).$message("为空");
          centerDialogVisible.value = false;
        }
      } catch (error) {
        // 捕获可能的请求异常并给出提示
        (proxy as any).$message.error("查询过程中出现异常，请稍后重试");
        centerDialogVisible.value = false;
      }
    }

    async function addSong(id:any) {
      let songId = id;
      let songListId = proxy.$route.query.id as string;
      const result = (await HttpManager.setListSong({ songId, songListId })) as Result;
      (proxy as any).$message({
        message: result.msg,
        type: result.code ? "success" : "error",
      });
      if (result.code) {
        await getData();
      }
      centerDialogVisible.value = false;
    }

    /**
     * 删除
     */
    const idx = ref(-1); // 记录当前要删除的行
    const delVisible = ref(false); // 显示删除框

    async function confirm() {
      const result = (await HttpManager.deleteListSong(idx.value)) as Result;
      (proxy as any).$message({
        message: result.msg,
        type: result.code ? 'success' : 'error' // 按 code 判断消息类型
      });
      if (result.code) {
        await getData();
      }
      delVisible.value = false;
    }
    function deleteRow(id:any) {
      idx.value = id;
      delVisible.value = true;
    }
    return {
      searchWord,
      tableData,
      delVisible,
      centerDialogVisible,
      registerForm,
      breadcrumbList,
      deleteRow,
      confirm,
      saveSong,
    };
  },
});
</script>

<style scoped>
.container {
  padding: 20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4efe9 100%);
  min-height: 100vh;
}


</style>
