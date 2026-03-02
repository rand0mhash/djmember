<template>
  <div>
    <!-- 搜索栏部分 -->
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

    <!-- 数据表格 -->
    <div class="card" style="margin-right: 5px;margin-top: 5px;">
      <el-table
          :data="data.tableData"
          @selection-change="handleSelectionChange"
          style="width: 100%"
          highlight-current-row>

        <el-table-column type="selection" width="55" />
        <el-table-column prop="title" label="文件名称" show-overflow-tooltip width="300px" />


        <!-- 新增学习进度列 -->
        <el-table-column label="学习进度" width="220px">
          <template #default="scope">
            <div class="progress-container">
              <el-tag
                  type="success"
                  v-if="isValidNumber(scope.row.confirmedCount)"
                  class="progress-tag">
                已学：{{ scope.row.confirmedCount }}人
              </el-tag>
              <el-tag
                  type="warning"
                  v-if="shouldShowUnconfirmed(scope.row)"
                  class="progress-tag">
                未学：{{ calcUnconfirmed(scope.row) }}人
              </el-tag>
            </div>
          </template>
        </el-table-column>

        <!-- 其他列保持不变 -->
        <el-table-column prop="type" label="文件类型" />
        <el-table-column prop="url" label="源文件地址" show-overflow-tooltip width="100px" />
        <el-table-column prop="uploaderId" label="上传人" show-overflow-tooltip width="130px" />
        <el-table-column prop="uploadTime" label="上传时间" show-overflow-tooltip width="130px" />

        <el-table-column
            label="操作"
            width="280px"
            fixed="right"
           >
          <template #default="scope">
            <el-tooltip content="下载文件" placement="top">
              <el-button icon="Bottom" type="info" circle @click="downloadFile(scope.row.url)"></el-button>
            </el-tooltip>
            <el-tooltip content="学习检查" placement="top" >
              <el-button
                  icon="Document"
                  type="primary"
                  circle
                  @click="startLearningCheck(scope.row)"
                  :disabled="checkConfirmedStatus(scope.row)">
                {{ checkConfirmedStatus(scope.row) ? '已确认' : '' }}
              </el-button>
            </el-tooltip>
            <el-tooltip content="删除文件" placement="top" v-if="data.user.idStatus==='支部书记'||data.user.idStatus==='宣传委员'||data.user.idStatus==='组织委员'">
              <el-button icon="Delete" type="danger" circle @click="del(scope.row.id)"></el-button>
            </el-tooltip>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 学习检查对话框 -->
    <el-dialog
        v-model="data.learningCheckVisible"
        title="学习检查"
        width="600px"
        @close="resetLearningCheck">
      <el-form :model="data.currentStudy" label-width="100px">
        <el-form-item label="文件名称">
          <span class="study-title">{{ data.currentStudy.title }}</span>
        </el-form-item>

        <!-- 学习进度展示 -->
        <el-form-item label="学习进度">
          <div class="progress-info">
            <el-progress
                :percentage="calcProgress(data.currentStudy)"
                :color="progressColor"
                :show-text="false"
                stroke-width="15"
            />
            <span class="progress-text">
              {{ data.currentStudy.confirmedCount || 0 }}/{{ data.currentStudy.totalMembers || 0 }} 人已确认
            </span>
          </div>
        </el-form-item>

        <!-- 测试题目部分 -->
        <template v-if="data.currentStudy.questionText">
          <el-form-item label="测试问题">
            <el-input
                v-model="data.currentStudy.questionText"
                type="textarea"
                readonly
                :autosize="{ minRows: 2, maxRows: 4 }"
            />
          </el-form-item>

          <el-form-item label="测试选项">
            <el-radio-group v-model="data.selectedOption">
              <el-radio
                  v-for="(option, index) in ['A', 'B', 'C', 'D']"
                  :key="index"
                  :label="option"
                  :disabled="data.answerChecked">
                {{ option }}. {{ data.currentStudy[`correctAnswer${option}`] }}
              </el-radio>
            </el-radio-group>
          </el-form-item>

          <!-- 答案检查结果 -->
          <el-form-item
              label="检查结果"
              v-if="data.answerChecked">
            <el-tag
                :type="data.isCorrect ? 'success' : 'danger'"
                size="large">
              {{ data.isCorrect ? '回答正确' : '回答错误' }}
            </el-tag>
            <span class="correct-answer" v-if="!data.isCorrect">
              正确答案：{{ data.currentStudy.correctAnswer }}
            </span>
          </el-form-item>
        </template>

        <!-- 无测试题目提示 -->
        <div v-else class="no-question">
          <el-empty description="当前学习材料没有设置测试题目" />
        </div>
      </el-form>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="data.learningCheckVisible = false">关闭</el-button>
          <el-button
              type="primary"
              @click="leaveList"
              :disabled="data.isConfirmed || data.answerChecked">
            {{ data.isConfirmed ? '已确认' : '确认学习' }}
          </el-button>
          <el-button
              type="primary"
              @click="checkAnswer"
              :disabled="!data.selectedOption || data.answerChecked"
              v-if="data.currentStudy.questionText">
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
import { reactive, ref } from 'vue'
import { Search } from '@element-plus/icons-vue'
import request from '@/utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'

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
  learningCheckVisible: false,
  currentStudy: {},
  selectedOption: null,
  answerChecked: false,
  isCorrect: false,
  isConfirmed: false
})
const uploadFormRef = ref();
const uploadUrl = "http://localhost:9999/files/upload";
// 数据校验方法
const isValidNumber = (val) => {
  return typeof val === 'number' && val >= 0
}

const shouldShowUnconfirmed = (row) => {
  return isValidNumber(row.totalMembers) &&
      isValidNumber(row.confirmedCount) &&
      row.totalMembers > 0
}

const calcUnconfirmed = (row) => {
  return Math.max(0, row.totalMembers - row.confirmedCount)
}

const calcProgress = (study) => {
  if (!study.totalMembers || !study.confirmedCount) return 0
  return Math.round((study.confirmedCount / study.totalMembers) * 100)
}

// 加载数据时获取学习进度
const load = async () => {
  try {
    const res = await request.get('/study/selectPage', {
      params: {
        pageNum: data.pageNum,
        pageSize: data.pageSize,
        title: data.title,
        uploaderId: data.uploaderId
      }
    })

    if (res.code === '200') {
      data.tableData = await Promise.all(res.data.list.map(async item => {
        const status = await getConfirmStatus(item.id)
        return {
          ...item,
          confirmedCount: status.sconfirmedCount,
          totalMembers: status.totalMembers
        }
      }))
      data.total = res.data.total
    }
  } catch (error) {
    ElMessage.error('数据加载失败')
  }
}
 load()


// 获取确认状态
const getConfirmStatus = async (studyId) => {
  try {
    const res = await request.get('/sconfirm/status', {
      params: {
        noticeId: studyId,
        userId: data.user.id
      }
    })
    return res.data || { sconfirmedCount: 0, totalMembers: 0 }
  } catch (error) {
    console.error('获取确认状态失败:', error)
    return { sconfirmedCount: 0, totalMembers: 0 }
  }
}

// 开始学习检查
const startLearningCheck = async (row) => {
  data.currentStudy = { ...row }
  data.learningCheckVisible = true
  data.selectedOption = null
  data.answerChecked = false
  data.isCorrect = false

  try {
    const status = await getConfirmStatus(row.id)
    data.isConfirmed = status.isSconfirmed
    data.currentStudy.confirmedCount = status.sconfirmedCount
    data.currentStudy.totalMembers = status.totalMembers
  } catch (error) {
    ElMessage.error('获取学习状态失败')
  }
}
const leaveList=()=>{
  handleStudyConfirm()
  data.learningCheckVisible=false
}
// 处理学习确认
const handleStudyConfirm = async () => {
  try {
    await request.post('/sconfirm/add', {
      userId: data.user.id,
      studyId: data.currentStudy.id
    });

    ElMessage.success('学习确认成功');

    // 仅保留强制刷新（确保使用最新数据）
    await load();

    // 删除以下本地更新逻辑
    // data.isConfirmed = true
    // data.currentStudy.confirmedCount++
    // data.tableData = data.tableData.map(...)
  } catch (error) {
    ElMessage.error(error.response?.data?.msg || '确认失败');
  }
}


// 检查答案
const checkAnswer = () => {
  data.answerChecked = true
  data.isCorrect = data.selectedOption === data.currentStudy.correctAnswer

  if (data.isCorrect) {
    ElMessage.success('回答正确！')
    // 自动确认学习
    if (!data.isConfirmed) {
      handleStudyConfirm()
    }
  } else {
    ElMessage.warning(`正确答案是：${data.currentStudy.correctAnswer}`)
  }
}

// 重置学习检查状态
const resetLearningCheck = () => {
  data.currentStudy = {}
  data.selectedOption = null
  data.answerChecked = false
  data.isCorrect = false
  data.isConfirmed = false
}

// 检查确认状态
const checkConfirmedStatus = (row) => {
  return row.confirmedCount &&
      row.totalMembers &&
      row.confirmedCount >= row.totalMembers
}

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

</script>

<style scoped>
.progress-container {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.progress-tag {
  margin: 2px;
  flex-shrink: 0;
}

.study-title {
  font-weight: 600;
  color: var(--el-color-primary);
}

.progress-info {
  display: flex;
  align-items: center;
  gap: 15px;
  width: 100%;
}

.progress-text {
  font-size: 0.9em;
  color: #666;
}

.correct-answer {
  margin-left: 15px;
  color: var(--el-color-danger);
  font-weight: 500;
}

.no-question {
  padding: 20px 0;
  text-align: center;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style>