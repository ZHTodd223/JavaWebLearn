<script setup>
import { ref, onMounted } from "vue";
import {
  queryAllApi,
  addApi,
  queryByIdApi,
  updateApi,
  deleteApi,
} from "@/api/dept";
import { ElMessage, ElMessageBox } from "element-plus";

const deptList = ref([]);

//dialog 对话框
const dialogFormVisible = ref(false);

const dept = ref({ name: "" });

//表单校验规则
const rules = ref({
  name: [
    { required: true, message: "请输入部门名称", trigger: "blur" },
    { min: 2, max: 10, message: "长度在 2 到 10 个字符", trigger: "blur" },
  ],
});

const deptFormRef = ref();

onMounted(() => {
  search();
});

// 查询
const search = async () => {
  const result = await queryAllApi();
  if (result.code) {
    deptList.value = result.data;
  }
};

//保存
const save = async () => {
  if (!deptFormRef.value) {
    return;
  }
  deptFormRef.value.validate(async (valid) => {
    //valid为true表示校验通过，false表示校验失败
    if (valid) {
      //表单校验成功
      let result;
      if (dept.value.id) {
        //有id就是更新
        result = await updateApi(dept.value);
      } else {
        //无id就是添加
        result = await addApi(dept.value);
      }
      if (result.code) {
        //提示信息
        ElMessage.success("操作成功");
        dialogFormVisible.value = false;
        search();
      } else {
        ElMessage.error(result.msg);
      }
    } else {
      ElMessage.error("请填写正确的数据");
    }
  });
};

//新增部门按钮
const formTitle = ref("");
const addDept = () => {
  dialogFormVisible.value = true;
  formTitle.value = "新增部门";
  dept.value = {};
  //重置校验规则
  if (deptFormRef.value) {
    deptFormRef.value.resetFields();
  }
};

//编辑部门按钮
const edit = async (id) => {
  formTitle.value = "编辑部门";
  //重置表单校验数据
  if (deptFormRef.value) {
    deptFormRef.value.resetFields();
  }
  //查询部门数据
  const result = await queryByIdApi(id);
  if (result.code) {
    dialogFormVisible.value = true;
    dept.value = result.data;
  }
};

//删除部门按钮
const delByid = async (id) => {
  // 弹出确认框
  try {
    await ElMessageBox.confirm("确认删除该部门吗?", "提示", {
      confirmButtonText: "确认",
      cancelButtonText: "取消",
      type: "warning",
    });

    // 用户确认后执行删除
    const result = await deleteApi(id);
    if (result.code) {
      ElMessage.success("删除成功");
      search(); // 刷新列表
    } else {
      ElMessage.error(result.msg);
    }
  } catch (err) {
    // 点击取消 / 关闭弹窗都会进入 catch
    ElMessage.info("已取消删除");
  }
};
</script>

<template>
  <!--  表格框架-->
  <h1>部门管理</h1>
  <div class="container">
    <el-button type="primary" @click="addDept">+部门管理</el-button>
  </div>
  <div class="container">
    <el-table :data="deptList" border style="width: 100%">
      <el-table-column type="index" label="序号" width="180" align="center" />
      <el-table-column
        prop="name"
        label="部门名称"
        width="260"
        align="center"
      />
      <el-table-column
        prop="updateTime"
        label="最后操作时间"
        width="300"
        align="center"
      />
      <el-table-column label="操作" align="center">
        <template #default="scope">
          <el-button type="primary" size="small" @click="edit(scope.row.id)"
            ><el-icon><Edit /></el-icon>编辑</el-button
          >
          <el-button type="danger" size="small" @click="delByid(scope.row.id)"
            ><el-icon><Delete /></el-icon>删除</el-button
          >
        </template>
      </el-table-column>
    </el-table>
  </div>

  <!--  dialog对话框 -->
  <el-dialog v-model="dialogFormVisible" :title="formTitle" width="500">
    <el-form :model="dept" :rules="rules" ref="deptFormRef">
      <el-form-item label="部门名称" label-width="80px" prop="name">
        <el-input v-model="dept.name" />
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="dialogFormVisible = false">取消</el-button>
        <el-button type="primary" @click="save"> 确定 </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<style scoped>
.container {
  margin: 20px 20px;
}
</style>
