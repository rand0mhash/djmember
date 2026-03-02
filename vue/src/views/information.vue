

<template >
<div class="card">
  <div style="font-size: 15px"> 个人主页</div>
  <el-form ref="formRef" :model="data.user"   label-width="100px" style="padding: 0px 10px 20px 10px">
    <el-form-item prop="name" label="姓名" style="margin-top: 15px">
      <el-input v-model="data.user.name" autocomplete="off" />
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
      <el-input v-model="data.user.sex" autocomplete="off" />
    </el-form-item>
    <el-form-item label="民族" style="margin-top: 15px">
      <el-input v-model="data.user.nation" autocomplete="off" />
    </el-form-item>
    <el-form-item label="生日" style="margin-top: 15px">
      <el-input v-model="data.user.birthDate" autocomplete="off" />
      <el-form-item label="入党日期" style="margin-top: 15px">
        <el-input v-model="data.user.joinDate" autocomplete="off"/>
      </el-form-item>
      <el-form-item label="工作日期" style="margin-top: 15px">
        <el-input v-model="data.user.workDate" autocomplete="off" />
      </el-form-item>
      <el-form-item prop="idCard" label="身份证号" style="margin-top: 15px">
        <el-input v-model="data.user.idCard" autocomplete="off" />
      </el-form-item>
      <el-form-item prop="status" label="党籍类别" style="margin-top: 15px">
        <el-input v-model="data.user.status" autocomplete="off" />
      </el-form-item>m
      <el-form-item prop="idStatus" label="身份" style="margin-top: 15px">
        <el-input v-model="data.user.idStatus" autocomplete="off" />
      </el-form-item>
      <el-form-item label="党支部id" style="margin-top: 15px">
        <el-input v-model="data.user.branchId" autocomplete="off"  style="width: 500px"/>
      </el-form-item>
      <el-form-item prop="phone" label="电话" style="margin-top: 15px">
        <el-input v-model="data.user.phone" autocomplete="off" />
      </el-form-item>
      <el-form-item label="邮箱" style="margin-top: 15px">
        <el-input v-model="data.user.emil" autocomplete="off" />
      </el-form-item>
    </el-form-item>
  </el-form>
  <div style="text-align: center">
  <el-button type="primary" @click="update">  保存</el-button>
  </div>

</div>
</template>

<script setup>
import {reactive} from "vue";
import request from "@/utils/request.js";
import {ElMessage} from "element-plus";

const  data = reactive({
  user: JSON.parse(localStorage.getItem('code_user')||"{}")
})
const  handleFileSuccess =(res)=>{
  data.user.avatar = res.data
}
const update=()=>{
  let url
  url = '/admin/update'
  request.put(url,data.user).then(res=>{
    ElMessage.success('保存成功')
    localStorage.setItem("code_user",JSON.stringify(data.user))
    emit('updateUser')
  })
}
const  emit = defineEmits(['updateUser'])
</script>
