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
    <el-dialog :visible.sync="data.uploadDialogVisible" title="上传文件">
      <template #content>
        <el-form ref="uploadFormRef" :model="uploadFormData" label-width="100px">
          <el-form-item label="姓名">
            <el-input v-model="uploadFormData.name"></el-input>
          </el-form-item>
          <el-form-item label="文件类型">
            <el-input v-model="uploadFormData.fileType"></el-input>
          </el-form-item>
          <el-form-item label="文件名称">
            <el-input v-model="uploadFormData.fileName"></el-input>
          </el-form-item>
          <el-form-item label="选择文件">
            <el-upload
                ref="uploadRef"
                :action="uploadUrl"
                :on-success="handleUploadSuccess"
                :on-error="handleUploadError"
                :before-upload="beforeUpload"
                :auto-upload="false"
                accept=".pdf,.doc,.docx,.xls,.xlsx,.ppt,.pptx"
            >
              <el-button slot="trigger" type="primary">选择文件</el-button>
            </el-upload>
          </el-form-item>
        </el-form>
      </template>
      <template #footer>
        <el-button @click="data.uploadDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitUpload">上传</el-button>
      </template>
    </el-dialog>
  </div>
  <!--  搜索框结束 -->
  <!--  表格开始 -->
  <div class="card" style="margin-right: 5px;margin-top: 5px;">
    <el-table fit="true" :data="data.tableData" @selection-change="handleSelectionChange" style="width: fit-content" :fit="true" highlight-current-row="true">
      <el-table-column fixed prop="date" type="selection" />
      <el-table-column prop="title" label="文件名称" show-overflow-tooltip width="130px" />
      <el-table-column label="学习进度" width="180px">
        <template slot-scope="scope">
          <div class="tag-container">
            <!-- 已确认标签 -->
            <el-tag
                v-if="isValidNumber(scope.row.confirmedCount)"
                type="success"
                class="progress-tag"
            >
              已确认：{{ scope.row.confirmedCount }}人
            </el-tag>

            <!-- 未确认标签 -->
            <el-tag
                v-if="shouldShowUnconfirmed(scope.row)"
                type="info"
                class="progress-tag"
            >
              未确认：{{ calcUnconfirmed(scope.row) }}人
            </el-tag>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="type" label="文件类型" />
      <el-table-column prop="url" label="源文件地址" show-overflow-tooltip width="400px" />
      <el-table-column prop="uploaderId" label="上传人" show-overflow-tooltip width="130px" />
      <el-table-column prop="uploadTime" label="上传时间" show-overflow-tooltip width="130px" />
      <el-table-column label="操作" width="100px" fixed="right" v-if="data.user.idStatus === '支部书记'">
        <template #default="scope">
          <el-button icon="Bottom" type="info" circle="true" @click="downloadFile(scope.row.url)"></el-button>
          <el-button icon="Document" type="danger" circle="true" @click="del(scope.row.id)"></el-button>
        </template>
      </el-table-column>
      <el-table-column prop="uploadTime" label="学习进度" show-overflow-tooltip width="130px" >

      </el-table-column>
    </el-table>
  </div>
  <!--  表格结束 -->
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
import { reactive, ref } from "vue";
import request from "@/utils/request.js";
import { ElMessage } from "element-plus";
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
  form: [],
  rows: [],
  ids: [],
  user: JSON.parse(localStorage.getItem("code_user") || "{}"),
  uploadDialogVisible: false,
  StudyData: [],
  loading: false
});
const uploadRef = ref();
const uploadFormRef = ref();
const uploadUrl = "http://localhost:9999/files/upload";

const uploadFormData = reactive({
  name: "",
  fileType: "",
  fileName: "",
});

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
      });
};
load();

const reset = () => {
  data.uploaderId = null;
  data.title = null;
  load();
};

const handleSelectionChange = (rows) => {
  data.rows = rows;
  data.ids = data.rows.map((v) => v.id);
};

const downloadFile = (url) => {
  window.open(url);
};

const showUploadDialog = () => {
  data.uploadDialogVisible = true;
  uploadFormData.name = "";
  uploadFormData.fileType = "";
  uploadFormData.fileName = "";
};

const handleUploadSuccess = (response, file, fileList) => {
  ElMessage.success("文件上传成功");
  data.uploadDialogVisible = false;
  load();
};

const handleUploadError = (err, file, fileList) => {
  console.error("文件上传失败:", err);
  ElMessage.error("文件上传失败，请检查网络或联系管理员");
};

const beforeUpload = (file) => {
  const isAllowed = [
    ".pdf",
    ".doc",
    ".docx",
    ".xls",
    ".xlsx",
    ".ppt",
    ".pptx",
  ].some((ext) => file.name.endsWith(ext));
  if (!isAllowed) {
    ElMessage.error("只允许上传 PDF、DOC、DOCX、XLS、XLSX、PPT、PPTX 文件");
    return false;
  }
  return true;
};

const submitUpload = () => {
  if (uploadRef.value && uploadRef.value.uploadFiles.length > 0) {
    const formData = new FormData();
    formData.append("file", uploadRef.value.uploadFiles[0]);
    formData.append("name", uploadFormData.name);
    formData.append("fileType", uploadFormData.fileType);
    formData.append("fileName", uploadFormData.fileName);

    axios
        .post(uploadUrl, formData, {
          headers: {
            "Content-Type": "multipart/form-data",
          },
        })
        .then((response) => {
          handleUploadSuccess(response.data, null, null);
        })
        .catch((error) => {
          handleUploadError(error, null, null);
        });
  } else {
    ElMessage.warning("请先选择文件");
  }
};
</script>

<style scoped>

</style>