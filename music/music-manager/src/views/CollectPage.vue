<template>
  <el-breadcrumb class="crumbs" separator="/">
    <el-breadcrumb-item v-for="item in breadcrumbList" :key="item.name" :to="{ path: item.path, query: item.query }">
      {{ item.name }}
    </el-breadcrumb-item>
  </el-breadcrumb>

  <div class="container">
    <div class="handle-box">
      <el-input placeholder="筛选歌曲" v-model="searchWord"></el-input>
    </div>
    <el-table height="550px" border size="small" :data="tableData" >
      <el-table-column prop="name" label="歌手-歌曲"></el-table-column>
      <el-table-column label="操作" width="90" align="center">
        <template v-slot="scope">
          <el-button type="danger" @click="deleteRow(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
  <!-- 删除提示框 -->
  <del-dialog :delVisible="delVisible" @confirm="confirm" @cancelRow="delVisible = $event"></del-dialog>
</template>

<script lang="ts">
import { defineComponent, getCurrentInstance, watch, ref, computed } from "vue";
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

    const searchWord = ref(""); // 记录输入框输入内容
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

    // 通过用户 ID 获取用户收藏的歌曲 ID
    async function getData() {
      tableData.value = [];
      tempDate.value = [];
      const result = (await HttpManager.getCollectionOfUser(proxy.$route.query.id)) as Result ;
      const collection = result.data as Collection[]
      for (let item of collection) {
        const result = await HttpManager.getSongOfId(item.songId) as Result;
        const song = result.data as Song[];
        tableData.value.push(song[0]);
        tempDate.value.push(song[0]);
      }
    }

    /**
     * 删除
     */
    const idx = ref(-1); // 记录当前要删除的行
    const delVisible = ref(false); // 显示删除框

    async function confirm() {
      const result = (await HttpManager.deleteCollection(proxy.$route.query.id, idx.value)) as Result;
      (proxy as any).$message({
        message: result.msg,
        type: result.code ? "success" : "error",
      });

      if (result.code) await getData();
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
      breadcrumbList,
      deleteRow,
      confirm,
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
