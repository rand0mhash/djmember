<template>
  <div>
    <div class="card" style="margin-right: 5px">
      <el-input clearable @clear="load" style="width: 260px;margin-right:5px" v-model="data.uploaderId" placeholder="请输入上传人进行查询" :prefix-icon="Search"></el-input>
      <el-input clearable @clear="load" style="width: 260px;margin-right:5px" v-model="data.title" placeholder="请输入文件名称进行查询" :prefix-icon="Search"></el-input>
      <el-button type="primary" @click="load">查询</el-button>
      <el-button type="info" @click="reset">重置</el-button>
      <el-button type="success" @click="showUploadDialog">上传文件</el-button>
    </div>
    <!-- 上传文件对话框 -->
    <el-dialog v-model="data.formVisible" title="上传文件">
      <el-form ref="uploadFormRef" :model="data.form" :rules="data.rules" label-width="100px">
        <el-form-item label="上传人" prop="uploaderId" autocomplete="off">
          <el-input v-model="data.form.uploaderId"></el-input>
        </el-form-item>
        <el-form-item label="文件类型" prop="type">
          <el-input v-model="data.form.type" autocomplete="off"></el-input>
        </el-form-item>
        <el-form-item label="文件名称" prop="title">
          <el-input v-model="data.form.title"></el-input>
        </el-form-item>
        <el-form-item label="测试问题" prop="questionText">
          <el-input v-model="data.form.questionText"></el-input>
        </el-form-item>
        <el-form-item label="测试答案" prop="correctAnswer">
          <el-input v-model="data.form.correctAnswer"></el-input>
        </el-form-item>
        <el-form-item label="测试选项A" prop="correctAnswerA">
          <el-input v-model="data.form.correctAnswerA"></el-input>
        </el-form-item>
        <el-form-item label="测试选项B" prop="correctAnswerB">
          <el-input v-model="data.form.correctAnswerB"></el-input>
        </el-form-item>
        <el-form-item label="测试选项C" prop="correctAnswerC">
          <el-input v-model="data.form.correctAnswerC"></el-input>
        </el-form-item>
        <el-form-item label="测试选项D" prop="correctAnswerD">
          <el-input v-model="data.form.correctAnswerD"></el-input>
        </el-form-item>
        <el-form-item prop="file" label="选择文件" style="margin-top: 15px">
          <el-upload
              :action="uploadUrl"
              :on-success="handleUploadSuccess"
              :before-upload="beforeUpload"
              list-type="picture-card">
            <el-button type="button">上传文件</el-button>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="data.formVisible = false">取消</el-button>
          <el-button type="primary" @click="save">保存</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
  <!--  搜索框结束 -->
  <!--  表格开始 -->
  <div class="card" style="margin-right: 5px;margin-top: 5px;">
    <el-table fit="true" :data="data.tableData" @selection-change="handleSelectionChange" style="width: fit-content" :fit="true" highlight-current-row="true">
      <el-table-column fixed prop="date" type="selection" />
      <el-table-column prop="title" label="文件名称" show-overflow-tooltip width="130px" />
      <el-table-column prop="type" label="文件类型" />
      <el-table-column prop="url" label="源文件地址" show-overflow-tooltip width="400px" />
      <el-table-column prop="uploaderId" label="上传人" show-overflow-tooltip width="130px" />
      <el-table-column prop="uploadTime" label="上传时间" show-overflow-tooltip width="130px" />
      <el-table-column label="操作" width="280px" fixed="right" v-if="data.user.idStatus === '支部书记'">
        <template #default="scope">
          <el-button icon="Bottom" type="info" circle="true" @click="downloadFile(scope.row.url)"></el-button>
          <el-button icon="Document" type="primary" circle="true" @click="startLearningCheck(scope.row)" ></el-button>
          <el-button icon="Delete" type="danger" circle="true" @click="del(scope.row.id)" v-if="data.user.idStatus === '支部书记'" ></el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
  <!--  表格结束 -->
  <!--  学习检查对话框 -->
  <el-dialog
      v-model="data.learningCheckVisible"
      title="学习检查"
      width="500px"
      @close="resetLearningCheck">
    <el-form :model="data.currentQuestion" label-width="80px">
      <el-form-item label="文件名称">
        <span>{{ data.currentQuestion.title }}</span>
      </el-form-item>
      <el-form-item label="问题">
        <el-input v-model="data.currentQuestion.questionText" disabled />
      </el-form-item>
      <el-form-item label="选项">
        <div class="option-container">
          <el-radio-group v-model="data.selectedOption">
            <el-radio :label="'A'">A. {{ data.currentQuestion.correctAnswerA }}</el-radio>
            <el-radio :label="'B'">B. {{ data.currentQuestion.correctAnswerB }}</el-radio>
            <el-radio :label="'C'">C. {{ data.currentQuestion.correctAnswerC }}</el-radio>
            <el-radio :label="'D'">D. {{ data.currentQuestion.correctAnswerD }}</el-radio>
          </el-radio-group>
        </div>
      </el-form-item>
      <el-form-item
          label="正确答案"
          :style="{ color: data.answerChecked ? (data.isCorrect ? 'green' : 'red') : 'black' }">
        <span>{{ data.currentQuestion.correctAnswer }}</span>
      </el-form-item>
      <el-form-item
          label="结果"
          v-if="data.answerChecked">
        <el-badge
            :value="data.isCorrect ? '回答正确' : '回答错误'"
            :type="data.isCorrect ? 'success' : 'danger'" />
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="data.learningCheckVisible = false">关闭</el-button>
        <el-button
            type="primary"
            @click="checkAnswer"
            :disabled="!data.selectedOption || data.answerChecked">
          提交答案
        </el-button>
      </div>
    </template>
  </el-dialog>
  <!--  分页开始 -->
  <div class="card" style="margin-right: 5px;margin-top: 5px;">
    <el-pagination
        v-model:current-page="data.pageNum"
        v-model:page-size="data.pageSize"
        :page-size="data.pageSize"
        :page-sizes="[5, 10, 15, 20]"
        layout="total,sizes, prev, pager, next,jumper"
        :total="data.total"
        @current-change="load"
        @size-change="load"
    />
  </div>
  <!--  分页结束 -->
  <!--  功能按钮开始 -->
  <div>
    <div class="card" style="margin-right: 5px;margin-top: 5px;">
      <el-button type="warning" @click="exportDate">批量下载</el-button>
    </div>
  </div>
  <!--  功能按钮结束 -->
</template>

<script setup>
import { Search } from "@element-plus/icons-vue";
import { reactive, ref, toRefs } from "vue";
import request from "@/utils/request.js";
import { ElMessage, ElMessageBox } from "element-plus";
import axios from "axios";

const data = reactive({
  pageNum: 1,
  pageSize: 5,
  total: 0,
  id: null,
  uploaderId: null,
  title: null,
  tableData: [],
  formVisible: false,
  form: {
    uploaderId: '',
    uploadTime: '',
    type: '',
    title: '',
    questionText: '',
    correctAnswer: '',
    correctAnswerA: '',
    correctAnswerB: '',
    correctAnswerC: '',
    correctAnswerD: '',
    file: null
  },
  rows: [],
  ids: [],
  user: JSON.parse(localStorage.getItem("code_user") || "{}"),
  rules: {
    type: [
      { required: true, message: "请选择视频/文件/链接/图片", trigger: 'blur' }
    ],
    uploaderId: [
      { required: true, message: "请填写姓名", trigger: 'blur' }
    ],
    title: [
      { required: true, message: "请填写文件名称", trigger: 'blur' }
    ]
  },
  // 学习检查相关状态
  learningCheckVisible: false,
  currentQuestion: {},
  selectedOption: null,
  answerChecked: false,
  isCorrect: false
});

const uploadFormRef = ref();
const uploadUrl = "http://localhost:9999/files/upload";

const uploadFormData = reactive({
  name: "",
  fileType: "",
  fileName: "",
});

// 加载数据
const load = () => {
  request
      .get("/study/selectPage", {
        params: {
          pageNum: data.pageNum,
          pageSize: data.pageSize,
          id: data.id,
          title: data.title,
          uploaderId: data.uploaderId,
        },
      })
      .then((res) => {
        if (res.code === "200") {
          data.tableData = res.data.list;
          data.total = res.data.total;
        } else {
          ElMessage.error(res.msg);
        }
      })
      .catch((error) => {
        ElMessage.error("加载数据失败，请稍后重试");
        console.error("加载数据失败:", error);
      });
};

// 初始化加载
load();

// 重置搜索条件
const reset = () => {
  data.uploaderId = null;
  data.title = null;
  load();
};

// 处理表格选择变化
const handleSelectionChange = (rows) => {
  data.rows = rows;
  data.ids = data.rows.map((v) => v.id);
};

// 下载文件
const downloadFile = (url) => {
  if (!url) {
    ElMessage.warning("文件链接不存在");
    return;
  }
  window.open(url);
};

// 显示上传对话框
const showUploadDialog = () => {
  data.formVisible = true;
  // 重置表单数据
  data.form = {
    uploaderId: '',
    type: '',
    title: '',
    questionText: '',
    correctAnswer: '',
    correctAnswerA: '',
    correctAnswerB: '',
    correctAnswerC: '',
    correctAnswerD: '',
    file: null
  };
  // 重置表单验证状态
  uploadFormRef.value?.resetFields();
};

// 上传前处理
const beforeUpload = (file) => {
  data.form.file = file;
  return true;
};

// 处理上传成功
const handleUploadSuccess = (res) => {
  data.form.url= res.data;
}

// 删除文件
const del = (id) => {
  ElMessageBox.confirm(
      '您确定要删除这行数据吗？删除后无法恢复',
      '删除确认',
      {
        confirmButtonText: '是的',
        cancelButtonText: '取消',
        type: 'warning',
      }
  ).then(res => {
    request.delete('study/delete/' + id).then(res =>{
      if (res.code ==='200'){
        ElMessage.success('删除成功')
        load()
      }else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(err=>{})
}

// 批量下载
const exportDate = () => {
  // 检查是否有选中的文件
  if (data.rows.length === 0) {
    ElMessage.warning("请选择需要下载的文件");
    return;
  }

  // 遍历选中行的 url 并触发下载
  data.rows.forEach((row) => {
    const downloadUrl = row.url; // 直接使用表格中已有的完整 url
    const fileName = row.title; // 可选：如果需要自定义下载后的文件名（从表格中获取，如 title 字段）

    // 创建下载链接
    const link = document.createElement("a");
    link.href = downloadUrl;
    link.download = fileName; // 可选：设置下载后的文件名
    link.style.display = "none"; // 隐藏链接元素
    document.body.appendChild(link); // 将链接添加到页面中

    // 模拟点击下载
    link.click();

    // 下载完成后移除链接（避免内存泄漏）
    setTimeout(() => {
      document.body.removeChild(link);
    }, 100);
  });
};

// 保存表单
const save=()=>{
  data.form.id ? update() : add()
}
// 添加文件
const add = () => {
  const formData = new FormData();
  // 将表单数据添加到formData中
  Object.keys(data.form).forEach(key => {
    if (data.form[key] !== null && data.form[key] !== undefined) {
      formData.append(key, data.form[key]);
    }
  });

  request.post('/study/add', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  }).then(res => {
    if (res.code === '200') {
      data.formVisible = false;
      ElMessage.success('新增成功');
      load();
    } else {
      ElMessage.error(res.msg);
    }
  }).catch(error => {
    ElMessage.error('新增失败，请稍后重试');
    console.error('新增失败:', error);
  });
};

// 更新文件
const update = () => {
  request.put('/study/update', data.form).then(res => {
    if (res.code === '200') {
      data.formVisible = false;
      ElMessage.success('修改成功');
      load();
    } else {
      ElMessage.error(res.msg);
    }
  }).catch(error => {
    ElMessage.error('修改失败，请稍后重试');
    console.error('修改失败:', error);
  });
};

// 开始学习检查
const startLearningCheck = (row) => {
  data.currentQuestion = {...row}; // 复制当前行数据
  data.learningCheckVisible = true;
  data.selectedOption = null;
  data.answerChecked = false;
  data.isCorrect = false;
};

// 检查答案
const checkAnswer = () => {
  if (!data.selectedOption) {
    ElMessage.warning("请选择一个选项");
    return;
  }

  data.answerChecked = true;
  data.isCorrect = data.selectedOption === data.currentQuestion.correctAnswer;

  if (data.isCorrect) {
    ElMessage.success("恭喜，回答正确！");
  } else {
    ElMessage.warning("回答错误，正确答案是：" + data.currentQuestion.correctAnswer);
  }
};

// 重置学习检查状态
const resetLearningCheck = () => {
  data.currentQuestion = {};
  data.selectedOption = null;
  data.answerChecked = false;
  data.isCorrect = false;
};
</script>

<style scoped>
/* 可以添加一些自定义样式 */
.card {
  padding: 10px;
  background-color: #fff;
  border-radius: 4px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  margin-bottom: 10px;
}

.option-container {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.option-container .el-radio {
  margin-bottom: 8px;
}
</style>