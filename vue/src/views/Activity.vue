<template>
  <div>
    <div>
      <div class="card" style="margin-right: 5px">
        <el-input clearable @clear="load" style="width: 260px;margin-right:5px" v-model="data.title" placeholder="请输入活动标题进行查询" :prefix-icon="Search"></el-input>
        <el-input clearable @clear="load" style="width: 260px;margin-right:5px" v-model="data.attend" placeholder="请输入参加人进行查询" :prefix-icon="Search"></el-input>
        <el-button type="primary" @click="load">查询</el-button>
        <el-button type="info" @click="reset">重置</el-button>
      </div>
    </div>
    <!--  搜索框结束-->
    <!--  表格开始-->
    <div  class="card" style="margin-right: 5px;margin-top: 5px;">
      <el-table fit="true" :data="data.tableData"   @selection-change="handleSelectionChange" style="width: fit-content" :fit="true" highlight-current-row="true" >
        <el-table-column :min-width="55" fixed prop="date" type="selection"   />
        <el-table-column prop="title" label="活动名称"/>
        <el-table-column prop="type" label="类别"  />
        <el-table-column prop="startDate" label="开始时间"  show-overflow-tooltip />
        <el-table-column prop="EndTime" label="结束时间"  show-overflow-tooltip />
        <el-table-column prop="location" label="地点" show-overflow-tooltip  />
        <el-table-column prop="organizerId" label="主持人"  show-overflow-tooltip  />
        <el-table-column prop="branchId" label="党支部"  />
        <el-table-column prop="summary" label="报告" width="190px" >
          <template v-slot="scope">
            <el-button type="primary" @click="viewContent(scope.row.summary)">点击查看</el-button>

          </template>
        </el-table-column>
        <el-table-column prop="attend" label="应参加党员"  show-overflow-tooltip width="190px"/>
        <el-table-column prop="leaveList" label="请假信息" show-overflow-tooltip width="220px">
          <template #default="scope">
            <div v-if="scope.row.leaveList">
              <div v-for="(item, index) in JSON.parse(scope.row.leaveList)" :key="index">
                {{ item.name }}：{{ item.reason }}
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="100px"  fixed="right" v-if="data.user.idStatus==='支部书记'||data.user.idStatus==='宣传委员'||data.user.idStatus==='组织委员'">
          <template #default="scope">
            <el-button icon="Edit" type="info" circle="true" @click="handleEdit(scope.row)"></el-button>
            <el-button icon="Delete" type="danger" circle="true" @click="del(scope.row.id)"></el-button>
          </template>

        </el-table-column>
      </el-table>
    </div>
    <!--  表格结束-->
    <!--  分页开始-->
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
    <!--  分页结束-->
    <!--  功能按钮开始-->
    <div>
      <div class="card" style="margin-right: 5px;margin-top: 5px;">
        <el-button type="primary" @click="handleAdd">新增</el-button>
      </div>

      <el-dialog  v-model="data.formVisible" title="新增活动信息" width="80%" destroy-on-close="true">
        <el-form ref="formRef" :model="data.form"  :rules="data.rules" label-width="100px" style="padding: 0px 10px 20px 10px">
          <el-form-item prop="title" label="活动名称" style="margin-top: 15px">
            <el-input v-model="data.form.title" autocomplete="off" />
          </el-form-item>
          <el-form-item prop="type" label="类别" style="margin-top: 15px">
            <el-input v-model="data.form.type" autocomplete="off" />
          </el-form-item>
          <el-form-item label="开始时间" style="margin-top: 15px">
            <el-input v-model="data.form.startDate" autocomplete="off" />
          </el-form-item>
          <el-form-item label="结束时间" style="margin-top: 15px">
            <el-input v-model="data.form.endTime" autocomplete="off" />
          </el-form-item>
            <el-form-item label="地点" style="margin-top: 15px">
              <el-input v-model="data.form.location" autocomplete="off" />
            </el-form-item>
            <el-form-item label="主持人" style="margin-top: 15px">
              <el-select
                  v-model="data.form.organizerId"
                  multiple
                  placeholder="请选择主持人"
                  size="large"
                  style="width: 240px"
              > <el-option
                  v-for="item in data.categoryData"
                  :key="item.name"
                  :label="item.name"
                  :value="item.name"
              />
              </el-select>

            </el-form-item>
            <el-form-item prop="branchId" label="党支部" style="margin-top: 15px">
              <el-input v-model="data.form.branchId" autocomplete="off" />
            </el-form-item>
            <el-form-item prop="attend" label="应参加党员" style="margin-top: 15px">
              <el-select
                  v-model="data.form.attend"
                  multiple
                  placeholder="请选择应参加党员"
                  size="large"
                  style="width: 240px"
              > <el-option
                  v-for="item in data.categoryData"
                  :key="item.name"
                  :label="item.name"
                  :value="item.name"
              />
              </el-select>
            </el-form-item>

          <el-form-item label="请假列表" style="margin-top: 15px">
            <div class="leave-container">
              <el-select
                  v-model="data.selectedLeaves"
                  multiple
                  placeholder="选择未参加党员"
                  style="width: 200px;margin-bottom: 15px"
              >
                <el-option
                    v-for="item in data.form.attend"
                :key="item"
                :label="item"
                :value="item"
                />
              </el-select>

              <div v-for="(leave, index) in data.form.leaveList" :key="index" class="leave-item">
                <el-input
                    v-model="leave.name"
                    placeholder="姓名"
                    style="width: 120px;margin-right: 10px"
                    disabled
                />
                <el-input
                    v-model="leave.reason"
                    placeholder="未参加原因"
                    style="width: 300px"
                    clearable
                />
                <el-button
                    type="danger"
                    icon="Delete"
                    circle
                    @click="removeLeave(index)"
                    style="margin-left: 10px"
                />
              </div>
            </div>
          </el-form-item>

          <el-form-item prop="summary" label="活动报告" style="margin-top: 15px">
            <div style="border: 1px solid #ccc;width: 100%">
              <Toolbar
                  style ="border-bottom: 1px solid #ccc"
                  :editor="editorRef"
                  :mode="mode"
              />
              <Editor
                  style="height: 500px; overflow-y: hidden;"
                  v-model="data.form.summary"
                  :mode="mode"
                  :defaultConfig="editorConfig"
                  @onCreated="handlCreated"
              />
            </div>
          </el-form-item>
        </el-form>
        <template #footer>
          <div class="dialog-footer">
            <el-button @click="data.formVisible = false">取消</el-button>
            <el-button type="primary" @click="save">保存</el-button>
          </div>
        </template>
      </el-dialog>

      <el-dialog  v-model="data.viewVisible" title="活动报告" width="80%" destroy-on-close="true">
        <div v-html="data.summary">
        </div>
      </el-dialog>

    </div>
  </div>

</template>

<script setup>

import {Search} from "@element-plus/icons-vue";
import {reactive, ref,shallowRef,onBeforeUnmount,watch} from "vue";
import request from "@/utils/request.js";
import {ElMessage, ElMessageBox} from "element-plus";
import '@wangeditor/editor/dist/css/style.css'
import {Editor, Toolbar} from "@wangeditor/editor-for-vue";

const data = reactive({
      pageNum: 1,
      pageSize: 5,
      total: 0,
      id: null,
      categoryData: [],
      idStatus: null,
      name: null,
      tableData: [],
      formVisible: false,
      form: {
        id: null,
        title: '',
        type: '',
        startDate: '',
        endTime: '',
        location: '',
        organizerId: [],
        branchId: '',
        attend: [],
        summary: '',
        leaveList: []
      },
      user: JSON.parse(localStorage.getItem('code_user')||"{}"),
      summary: null,
      viewVisible: false,
      leaveList: [],
      rules: {
        type: [
          {required: true, message: "三会一课/主题党日/讲党课/谈心谈话", trigger: 'blur'}//required：是否必填，message，提示词，trigger,trigger:'blur'表单失焦时验证
        ],
        title: [
          {required: true, message: "请填写活动名称", trigger: 'blur'}
        ],
        rows: [],
        ids: [],
      },
      selectedLeaves: [],
    }
)

const editorRef = shallowRef()
const mode ='default'
const editorConfig = {MENU_CONF:{}}

editorConfig.MENU_CONF['uploadImage']={
  server:'http://localhost:9999/files/wang/upload',
  fieldName:'file'
}
onBeforeUnmount(()=>{
  const editor = editorRef.value
  if (editor == null) return
  editor.destroy()
})

const handlCreated = (editor)=>{
  editorRef.value = editor
}

const formRef=ref()

const  load = () => {
  request.get('/activity/selectPage',{
        params:{
          pageNum: data.pageNum,
          pageSize:data.pageSize,
          id:data.id,
          title:data.title,
          attend:data.attend
        }
      }
  )
      .then(res => {
        if (res.code ==='200'){
          data.tableData = res.data.list
          data.total = res.data.total
        }else {
          ElMessage.error(res.msg)
        }
      })
}
load()
//重置按钮的数据改变实现
const reset =()=>{
  data.title=null
  data.attend=null
  load()
}

const handleAdd=()=>{
  data.formVisible=true
  data.form={
    organizerId: [], // 初始化为数组
    attend: [],      // 初始化为数组
    leaveList: []
  }
  data.selectedLeaves = []
}
const add=()=>{
  formRef.value.validate((valid) => {
    if (valid){//进行验证
      request.post('/activity/add',data.form).then(res =>{
        if (res.code ==='200'){
          data.formVisible=false
          ElMessage.success('新增成功')
          load()
        }else {
          ElMessage.error(res.msg)
        }
      })
    }
  })
}
const handleEdit = (row)=>{
  data.form = JSON.parse(JSON.stringify(row))//深度拷贝
  data.formVisible = true
  data.form.organizerId = typeof row.organizerId === 'string'
      ? row.organizerId.split(',')
      : []
  data.form.attend = typeof row.attend === 'string'
      ? row.attend.split(',')
      : []

  data.form.leaveList = row.leaveList ? JSON.parse(row.leaveList) : []
  data.selectedLeaves = data.form.leaveList.map(item => item.name)
  data.formVisible = true
}

const update=()=>{
  formRef.value.validate((valid) => {
    if (valid){//进行验证
      request.put('/activity/update',data.form).then(res =>{
        if (res.code ==='200'){
          data.formVisible=false
          ElMessage.success('修改成功')
          load()
        }else {
          ElMessage.error(res.msg)
        }
      })
    }
  }).catch(()=>{})
}
const save = () => {
  // 处理组织人和参加人数据
  const processField = (fieldName) => {

    const value = data.form[fieldName]
    if (Array.isArray(value)) {
      data.form[fieldName] = value.join(',')
    } else if (typeof value === 'string') {
      // 已经是字符串则保留
    } else {
      data.form[fieldName] = ''
    }
  }
  processField('organizerId')
  processField('attend')
  // 处理请假数据
  try {
    data.form.leaveList = JSON.stringify(data.form.leaveList)
  } catch (e) {
    console.error('请假数据序列化失败:', e)
    data.form.leaveList = '[]'
  }

  // 调用接口
  data.form.id ? update() : add()
}
const del=(id)=>{
  ElMessageBox.confirm(
      '您确定要删除这行数据吗？删除后无法恢复',
      '删除确认',
      {
        confirmButtonText: '是的',
        cancelButtonText: '取消',
        type: 'warning',
      }).then(res=>{
    request.delete('activity/delete/' + id).then(res =>{
      if (res.code ==='200'){
        ElMessage.success('删除成功')
        load()
      }else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(err=>{})
}

const handleSelectionChange = (rows) => {//rows是实际选择的数组
  data.rows = rows
  data.ids = data.rows.map(v => v.id)//map可以将一个对象的数组转换成一个纯数字的数组
}


const handleImportSuccess = () =>{
  ElMessage.success("导入成功")
  load()
}
const handleFileSuccess = (res)=>{
  data.form.avatar= res.data;
}


const viewContent=(summary)=>{
  data.summary=summary
 data.viewVisible=true
}
const loadCategoryData=()=>{
  request.get('admin/selectAll').then(res=>{
    if (res.code==='200'){
      data.categoryData=res.data
    }else {
      ElMessage.error(res.msg)
    }
  })
}
loadCategoryData()

watch(() => data.selectedLeaves, (newVal, oldVal) => {
  // 处理新增
  const added = newVal.filter(x => !oldVal.includes(x))
  added.forEach(name => {
    if (!data.form.leaveList.some(item => item.name === name)) {
      data.form.leaveList.push({ name, reason: '' })
    }
  })
  const removed = oldVal.filter(x => !newVal.includes(x))
  data.form.leaveList = data.form.leaveList.filter(
      item => !removed.includes(item.name)
  )
})

const removeLeave = (index) => {
  if (index >= 0 && index < data.form.leaveList.length) {
    const removedName = data.form.leaveList[index].name
    data.form.leaveList.splice(index, 1)
    data.selectedLeaves = data.selectedLeaves.filter(name =>
        name !== removedName  // 使用实际删除的name
    )
  }
}
watch(() => data.form.attend, (newAttend) => {
  // 过滤不在新参加人列表中的请假项
  data.form.leaveList = data.form.leaveList.filter(item =>
      newAttend.includes(item.name)
  )
  // 同步更新选中状态
  data.selectedLeaves = data.selectedLeaves.filter(name =>
      newAttend.includes(name)
  )
})




</script>

<style >

</style>