<template>
  <div class="container">
    <div class="handle-box">
      <el-input v-model="searchWord" placeholder="筛选用户"></el-input>
    </div>
    <el-table height="550px" border size="small" :data="data">
      <el-table-column label="ID" prop="id" width="50" align="center"></el-table-column>
      <el-table-column label="用户头像" width="102" align="center">
        <template v-slot="scope">
          <img :src="attachImageUrl(scope.row.avator)" style="width: 80px"  alt="用户头像"/>
        </template>
      </el-table-column>
      <el-table-column label="用户名" prop="username" width="80" align="center"></el-table-column>
      <el-table-column label="性别" width="50" align="center">
        <template v-slot="scope">
          <div>{{ changeSex(scope.row.sex) }}</div>
        </template>
      </el-table-column>
      <el-table-column label="手机号码" prop="phoneNum" width="120" align="center"></el-table-column>
      <el-table-column label="邮箱" prop="email" width="120" align="center"></el-table-column>
      <el-table-column label="生日" width="120" align="center">
        <template v-slot="scope">
          <div>{{ getBirth(scope.row.birth) }}</div>
        </template>
      </el-table-column>
      <el-table-column label="签名" prop="introduction"></el-table-column>
      <el-table-column label="地区" prop="location" width="70" align="center"></el-table-column>
      <el-table-column label="收藏" width="90" align="center">
        <template v-slot="scope">
          <el-button class="table-btn" @click="goCollectPage(scope.row.id)">收藏</el-button>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="90" align="center">
        <template v-slot="scope">
          <el-button class="table-btn" type="danger" @click="deleteRow(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
      <el-table-column label="修改" width="90" align="center">
        <template v-slot="scope">
          <el-upload
              :action="'http://localhost:8888/user/avatar/update?id=' + scope.row.id"
              :show-file-list="true"
              :on-success="handleAvatarSuccess"
          >
            <el-button class="table-btn">更新头像</el-button>
          </el-upload>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination
      class="pagination"
      background
      layout="total, prev, pager, next"
      :current-page="currentPage"
      :page-size="pageSize"
      :total="tableData.length"
      @current-change="handleCurrentChange"
    >
    </el-pagination>
  </div>
  <!-- 删除提示框 -->
  <del-dialog :delVisible="delVisible" @confirm="confirm" @cancelRow="delVisible = $event"></del-dialog>
</template>

<script lang="ts">
import { defineComponent, getCurrentInstance, watch, ref, reactive, computed } from "vue";
import mixin from "@/mixins/mixin";
import { HttpManager } from "@/api";
import { RouterName } from "@/enums";
import DelDialog from "@/components/dialog/DelDialog.vue";
import { getBirth } from "@/utils";

export default defineComponent({
  components: {
    DelDialog,
  },
  setup() {
    const { proxy } = getCurrentInstance();
    const { changeSex, routerManager } = mixin();

    const tableData = ref([]); // 记录歌曲，用于显示
    const tempDate = ref([]); // 记录歌曲，用于搜索
    const pageSize = ref(5); // 页数
    const currentPage = ref(1); // 当前页
    // 计算当前表格中数据
    const data = computed(() => {
      return tableData.value.slice((currentPage.value - 1) * pageSize.value,
          currentPage.value * pageSize.value);
    });
    const searchWord = ref(""); // 记录输入框输入的内容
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

    async function getData() {
      tableData.value = [];
      tempDate.value = [];
        const result = (await HttpManager.getAllUser()) as Result;
        const userList = result.data as UserList[];
        tableData.value = userList;
        tempDate.value = userList;
        currentPage.value = 1;

    }
    // 获取当前页
    function handleCurrentChange(val:any) {
      currentPage.value = val;
    }

    /**
     * 路由
     */
    function goCollectPage(id:any) {
      const breadcrumbList = reactive([
        {
          path: RouterName.Consumer,
          name: "用户管理",
        },
        {
          path: "",
          name: "收藏信息",
        },
      ]);
      proxy.$store.commit("setBreadcrumbList", breadcrumbList);
      routerManager(RouterName.Collect, { path: RouterName.Collect, query: { id } });
    }

    /**
     * 删除
     */
    const idx = ref(-1); // 记录当前要删除的行
    const delVisible = ref(false); // 显示删除框

    async function confirm() {
      const result = (await HttpManager.deleteUser(idx.value)) as Result;
      (proxy as any).$message({
        message: result.msg,
        type: result.data === true ? 'success' : 'error'
      });
      if (result.data) await getData();
      delVisible.value = false;
    }
    function deleteRow(id:any) {
      idx.value = id;
      delVisible.value = true;
    }

    // 更新头像成功
   // function handleAvatarSuccess(){
   //   location.reload();
   // }
    function handleAvatarSuccess(response:any) {
      // 检查响应格式
      if (response.code === 1) {
        (proxy as any).$message.success(response.msg || "头像更新成功");
        getData();
      } else {
        (proxy as any).$message.error(response.msg || "头像更新失败");
      }
    }

    return {
      searchWord,
      data,
      tableData,
      delVisible,
      pageSize,
      currentPage,
      handleCurrentChange,
      changeSex,
      getBirth,
      deleteRow,
      handleAvatarSuccess,
      confirm,
      goCollectPage,
      attachImageUrl: HttpManager.attachImageUrl,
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

/* 统一所有表格按钮样式 */
.table-btn {
  /* 缩小按钮尺寸 */
  width: 60px;
  height: 30px;
  padding: 0; /* 清除默认内边距 */
  margin: 0; /* 清除默认外边距 */
  display: inline-flex;
  align-items: center;
  justify-content: center;
  /* 矩形按钮，取消圆角 */
  border-radius: 2px;
  /* 基础样式 */
  font-size: 12px; /* 缩小字体 */
  transition: all 0.2s ease;
  border: 1px solid #ddd; /* 统一边框 */
}

/* 收藏按钮样式 - 取消渐变，用纯色 */
.table-btn:not():not() {
  background-color: #1890ff; /* 蓝色 */
  color: white;
  border-color: #1890ff;
}

img {
  border-radius: 50%;
  border: 3px solid white;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
}

img:hover {
  transform: scale(1.1);
  box-shadow: 0 6px 12px rgba(0, 0, 0, 0.15);
}
</style>
