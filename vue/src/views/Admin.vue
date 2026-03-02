<template>
<!--  搜素框开始-->
  <div>
    <div class="card" style="margin-right: 5px">
      <el-input clearable @clear="load" style="width: 260px;margin-right:5px" v-model="data.idStatus" placeholder="请输入身份进行查询" :prefix-icon="Search"></el-input>
      <el-input clearable @clear="load" style="width: 260px;margin-right:5px" v-model="data.name" placeholder="请输入姓名进行查询" :prefix-icon="Search"></el-input>
      <el-button type="primary" @click="load">查询</el-button>
      <el-button type="info" @click="reset">重置</el-button>
    </div>
  </div>
<!--  搜索框结束-->
<!--  表格开始-->
  <div  class="card" style="margin-right: 5px;margin-top: 5px;">
    <el-table fit="true" :data="data.tableData"   @selection-change="handleSelectionChange" style="width: fit-content" :fit="true" highlight-current-row="true" >
      <el-table-column :min-width="55" fixed prop="date" type="selection"   />
      <el-table-column  label="头像">
        <template #default="scope">
          <el-image v-if="scope.row.avatar" :src="scope.row.avatar" :preview-src-list="[scope.row.avatar]" :preview-teleported="true"
                    style="width: 40px"  height="40px">
          </el-image>
        </template>
      </el-table-column>
      <el-table-column prop="name" label="姓名"/>
      <el-table-column prop="sex" label="性别"  />
      <el-table-column prop="birthDate" label="出生日期"  show-overflow-tooltip width="130px"/>
      <el-table-column prop="joinDate" label="入党日期"  show-overflow-tooltip width="130px"/>
      <el-table-column prop="workDate" label="工作日期" show-overflow-tooltip  width="130px"/>
      <el-table-column prop="idCard" label="身份证号"  show-overflow-tooltip  width="190px"/>
      <el-table-column prop="status" label="身份"  />
      <el-table-column prop="idStatus" label="职称"  />
      <el-table-column prop="phone" label="电话"  show-overflow-tooltip width="190px"/>
      <el-table-column prop="emil" label="邮箱" show-overflow-tooltip width="190px"/>
      <el-table-column prop="nation" label="民族"  />
      <el-table-column prop="branchId" label="党支部id" show-overflow-tooltip width="300px"/>
      <el-table-column label="操作" width="100px"  fixed="right">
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
      <el-button type="danger" @click="deleteBatch"  >批量删除</el-button>
      <el-upload
          style="display: inline-block ;margin-right: 10px ;margin-left: 10px"
          action="http://localhost:9999/admin/import"
          :show-file-list ="false"
          :on-success="handleImportSuccess">
        <el-button type="info">批量导入</el-button>
      </el-upload>
      <el-button type="warning" @click="exportDate">批量导出</el-button>
    </div>

    <el-dialog  v-model="data.formVisible" title="新增党员信息" width="40%" destroy-on-close="true">
      <el-form ref="formRef" :model="data.form"  :rules="data.rules" label-width="100px" style="padding: 0px 10px 20px 10px">
        <el-form-item prop="name" label="姓名" style="margin-top: 15px">
          <el-input v-model="data.form.name" autocomplete="off" />
        </el-form-item>
        <el-form-item prop="avatar" label="头像" style="margin-top: 15px">
          <el-upload
            action = "http://localhost:9999/files/upload"
            :on-success="handleFileSuccess"
             list-type="picture">
            <button type="button">上传头像</button>
          </el-upload>
        </el-form-item>
        <el-form-item prop="sex" label="性别" style="margin-top: 15px">
          <el-input v-model="data.form.sex" autocomplete="off" />
        </el-form-item>
        <el-form-item label="民族" style="margin-top: 15px">
          <el-input v-model="data.form.nation" autocomplete="off" />
        </el-form-item>
        <el-form-item label="生日" style="margin-top: 15px">
          <el-input v-model="data.form.birthDate" autocomplete="off" />
          <el-form-item label="入党日期" style="margin-top: 15px">
            <el-input v-model="data.form.joinDate" autocomplete="off" />
          </el-form-item>
          <el-form-item label="工作日期" style="margin-top: 15px">
            <el-input v-model="data.form.workDate" autocomplete="off" />
          </el-form-item>
          <el-form-item prop="idCard" label="身份证号" style="margin-top: 15px">
            <el-input v-model="data.form.idCard" autocomplete="off" />
          </el-form-item>
          <el-form-item prop="status" label="党籍类别" style="margin-top: 15px">
            <el-input v-model="data.form.status" autocomplete="off" />
          </el-form-item>
          <el-form-item prop="idStatus" label="身份" style="margin-top: 15px">
            <el-input v-model="data.form.idStatus" autocomplete="off" />
          </el-form-item>
          <el-form-item label="党支部id" style="margin-top: 15px">
            <el-input v-model="data.form.branchId" autocomplete="off" />
          </el-form-item>
          <el-form-item prop="phone" label="电话" style="margin-top: 15px">
            <el-input v-model="data.form.phone" autocomplete="off" />
          </el-form-item>
          <el-form-item label="邮箱" style="margin-top: 15px">
            <el-input v-model="data.form.emil" autocomplete="off" />
          </el-form-item>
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
<!--  功能按钮结束-->
</template>
<script setup>
import {reactive, ref} from "vue";
import {Search} from "@element-plus/icons-vue";
import request from "@/utils/request.js";
import {ElMessage, ElMessageBox} from "element-plus";



const data = reactive({
  pageNum:1,
  pageSize: 5,
  total: 0,
  id:null,
  idStatus:null,
  name: null,
  tableData:[],
  formVisible:false,
  form:[],
  rules:{
    sex:[
      {required:true,message:"男/女",trigger:'blur'}//required：是否必填，message，提示词，trigger,trigger:'blur'表单失焦时验证
    ],
    name:[
      {required:true,message:"请填写姓名",trigger:'blur'}
    ],
    idCard:[
      {required:true,message:"请填写身份证号",trigger:'blur'}
    ],
    status:[
      {required:true,message:"在籍/转出/退党",trigger:'blur'}
    ],
    idStatus:[
      {required:true,message:"普通党员/预备党员/宣传委员/组织委员/支部书记",trigger:'blur'}
    ],
    phone:[
      {required:true,message:"请填写手机号", trigger:'blur'}
    ],
    rows:[],
    ids:[]
  }
})
const formRef=ref()

const  load = () => {
  request.get('/admin/selectPage',{
    params:{
      pageNum: data.pageNum,
      pageSize:data.pageSize,
      id:data.id,
      idStatus:data.idStatus,
      name : data.name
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
  data.name=null
  data.id=null
  load()
}

const handleAdd=()=>{
  data.formVisible=true
  data.form={}
}
const add=()=>{
  formRef.value.validate((valid) => {
    if (valid){//进行验证
      request.post('/admin/add',data.form).then(res =>{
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
}
const update=()=>{
  formRef.value.validate((valid) => {
    if (valid){//进行验证
      request.put('/admin/update',data.form).then(res =>{
        if (res.code ==='200'){
          data.formVisible=false
          ElMessage.success('修改成功')
          load()
        }else {
          ElMessage.error(res.msg)
        }
      })
    }
  }).catch(res=>{})
}
const save=()=>{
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
            request.delete('admin/delete/' + id).then(res =>{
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

const deleteBatch = () =>{
  if (data.rows.length===0){
    ElMessage.warning('请选择数据')
    return
  }
  ElMessageBox.confirm(
      '您确定要删除这些数据吗？删除后无法恢复',
      '删除确认',
      {
        confirmButtonText: '是的',
        cancelButtonText: '取消',
        type: 'warning',
      }).then(res=>{
    request.delete('admin/deleteBatch',{data:data.rows}).then(res =>{
      if (res.code ==='200'){
        ElMessage.success('删除成功')
        load()
      }else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(err=>{})
}
const exportDate = ()=>{
  let  idsStr = data.ids.join(",")//将数组转换成字符串
  let url = `http://localhost:9999/admin/export?id=${data.id ===null? '':data.id}`
  +`&name=${data.name === null ?'':data.name}`
  +`&ids=${idsStr}`
  window.open(url)
}
const handleImportSuccess = () =>{
  ElMessage.success("导入成功")
  load()
}
const handleFileSuccess = (res)=>{
  data.form.avatar= res.data;
}
</script>
