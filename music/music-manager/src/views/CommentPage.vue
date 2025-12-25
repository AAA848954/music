<template>
  <el-breadcrumb class="crumbs" separator="/">
    <el-breadcrumb-item v-for="item in breadcrumbList" :key="item.name" :to="{ path: item.path, query: item.query }">
      {{ item.name }}
    </el-breadcrumb-item>
  </el-breadcrumb>
  <div class="container">
    <div class="handle-box">
      <el-input v-model="searchWord" placeholder="筛选关键词"></el-input>
    </div>
    <el-table height="550px" border size="small" :data="tableData">
      <el-table-column prop="id" label="ID" width="50"></el-table-column>
      <el-table-column prop="username" label="用户" width="80"></el-table-column>
      <el-table-column prop="content" label="评论内容"></el-table-column>
      <el-table-column label="操作" width="100" align="center">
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
          if (item.username.includes(searchWord.value)) {
            tableData.value.push(item);
          }
        }
      }
    });

    getData();

    // 获取评论
    async function getData() {

      tableData.value = []; // 初始化空数组
      tempDate.value = [];
      try {
        let commentList = []; // 存储最终评论数组
        // 根据类型获取评论
        if (proxy.$route.query.type === "0") {
          // 歌曲评论
          const songCommentResult = (await HttpManager.getCommentOfSongId(proxy.$route.query.id)) as Result;
          commentList = songCommentResult.data as any[];
        } else if (proxy.$route.query.type === "1") {
          // 歌单评论
          const listCommentResult = (await HttpManager.getCommentOfSongListId(proxy.$route.query.id)) as Result;
          commentList = listCommentResult.data as any[];
        }
        // 确保是数组
        if (!Array.isArray(commentList)) {
          commentList = [];
        }
        // 循环处理每条评论，补充用户名
        for (const item of commentList) {
          await getUsers(item.userId, item);
        }
      } catch (error) {
        console.error("获取评论失败：", error);
        tableData.value = [];
        tempDate.value = [];
      }
    }

    // 获取用户
    async function getUsers(id:any, item:any) {
      const result = (await HttpManager.getUserOfId(id)) as Result;
      const userList = result.data as any[];
      if (Array.isArray(userList) && userList.length > 0) {
        item.username = userList[0].username;
      } else {
        item.username = "未知用户";
      }
      tableData.value.push(item);
      tempDate.value.push(item);
    }

    /**
     * 删除
     */
    const idx = ref(-1); // 记录当前要删除的行
    const delVisible = ref(false); // 显示删除框

    async function confirm() {
      const result = (await HttpManager.deleteComment(idx.value)) as Result;
      (proxy as any).$message({
        message: result.msg, // 从 Result 的 msg 字段取消息
        type: result.code ? 'success' : 'error' // 根据 code 设消息类型
      });
      if (result.code) await getData(); // 根据 code 判断是否刷新数据（假设 0 为成功）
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
.container {
padding: 20px;
background: linear-gradient(135deg, #f5f7fa 0%, #e4efe9 100%);
min-height: 100vh;
}

<style scoped></style>
