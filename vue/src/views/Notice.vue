<template>
<div>
      <div class="card" style="margin-right: 5px">
        <el-input clearable @clear="load" style="width: 260px;margin-right:5px" v-model="data.title" placeholder="请输入公告名称进行查询" :prefix-icon="Search"></el-input>
        <el-input clearable @clear="load" style="width: 260px;margin-right:5px" v-model="data.person" placeholder="请输入发布人进行查询" :prefix-icon="Search"></el-input>
        <el-button type="primary" @click="load">查询</el-button>
        <el-button type="info" @click="reset">重置</el-button>
      </div>

  <div>
    <div class="card" style="margin-right: 5px;margin-top: 5px;">
      <el-button type="primary" @click="handleAdd">新增</el-button>
    </div>
    <div  class="card" style="margin-right: 5px;margin-top: 5px;">
      <el-table fit="true" :data="data.tableDate"   @selection-change="handleSelectionChange" style="width: fit-content" :fit="true" highlight-current-row="true" >
        <el-table-column :min-width="55" fixed prop="date" type="selection"   />
        <el-table-column prop="title" label="标题" width="200px"/>
        <el-table-column prop="content" label="公告内容" width="400px"/>
        <el-table-column prop="time" label="发布时间" width="200px"/>
        <el-table-column prop="person" label="发布人" width="150px"/>
        <el-table-column label="操作" width="100px"  fixed="right">
          <template #default="scope">
            <el-button icon="Edit" type="info" circle="true" @click="handleEdit(scope.row)"></el-button>
            <el-button icon="Delete" type="danger" circle="true" @click="del(scope.row.id)"></el-button>
          </template>

        </el-table-column>
      </el-table>
    </div>
    <el-dialog  v-model="data.formVisible" title="公告信息" width="40%" destroy-on-close="true">
      <el-form ref="formRef" :model="data.form"  :rules="data.rules" label-width="100px" style="padding: 0px 10px 20px 10px">
        <el-form-item prop="title" label="公告标题" style="margin-top: 15px">
          <el-input v-model="data.form.title" autocomplete="off" />
        </el-form-item>
        <el-form-item  prop="content" label="公告内容" style="margin-top: 15px">
          <el-input type="textarea" :rows="3" v-model="data.form.content" autocomplete="off" />
        </el-form-item>
        <el-form-item  prop="person" label="公告人" style="margin-top: 15px">
          <el-input  v-model="data.form.person" autocomplete="off" />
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
</div>
</template>

<script setup>
import {ElMessage, ElMessageBox} from "element-plus";
import {Search} from "@element-plus/icons-vue";
import {reactive,ref} from "vue";
import request from "@/utils/request.js";

const formRef=ref()


const data = reactive({
  user:JSON.parse(localStorage.getItem('code_user')||"{}"),
  title:null,
  pageSize:5,
  pageNum:1,
  total:0,
  tableDate:[],
  form:{},
  formVisible:false,
  id:null,
  rules:{
    title:[
      {require:true,massage:'请输入公告标题',trigger:'blue'}
    ],
    content:[
      {require:true,massage:'请输入公告内容',trigger:'blue'}
    ]

  }
})
const load = ()=>{
  request.get('/notice/selectPage',{
    params:{
      pageNum:data.pageNum,
      pageSize:data.pageSize,
      title:data.title,
      id:data.id,
      person:data.person
    }
  }).then(res =>{
    if (res.code === '200'){
      data.tableDate = res.data.list
      data.total= res.data.list
    }else {
      ElMessage.error(res.msg)
    }
  })
}
load()

const handleAdd=()=>{
data.form={}
  data.formVisible=true
}
const add=()=>{
  request.post('/notice/add',data.form).then(res=>{
    if (res.code==='200'){
      ElMessage.success('新增成功')
      data.formVisible=false
      load()
    }
  })
}
const save=()=>{
  formRef.value.validate(valid =>{
    if(valid){
      data.form.person = data.user.name;
     data.form.id?update(): add()
    }
  })
}
const handleSelectionChange = (rows) => {//rows是实际选择的数组
  data.rows = rows
  data.ids = data.rows.map(v => v.id)//map可以将一个对象的数组转换成一个纯数字的数组
}

const handleEdit=(row)=>{
  data.form=JSON.parse(JSON.stringify(row))
  data.formVisible=true
}

const update=()=>{
  request.put('/admin/update',data.form).then(res=>{
    if(res.code==='200') {
      ElMessage.success('更新成功')
      data.formVisible = false
      load()
    }else{
      ElMessage.error(res.msg)
    }
  })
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
    request.delete('notice/delete/' + id).then(res =>{
      if (res.code ==='200'){
        ElMessage.success('删除成功')
        load()
      }else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(err=>{})
}
const reset = () => {
  data.person = null;
  data.title = null;
  load();
};
</script>

<style>

</style>