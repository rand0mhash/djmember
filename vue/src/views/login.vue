<template>
  <div class="bg">
    <div style="width: 350px;background-color: #fff4f4;border-radius: 5px; box-shadow:0 0 10px rgba(0,0,0,0.1);padding: 40px 20px" >
      <el-form ref="formRef" :model="data.form" rules="data.rules">
        <div style="margin-bottom: 40px ; text-align:center;font-weight: bold;font-size: 24px">欢迎登陆</div>
        <el-form-item prop="idCard"  >
          <el-input size="large" v-model="data.form.idCard" autocomplete="off"  prefix-icon="User"/>
        </el-form-item>
        <el-form-item prop="password"  >
          <el-input size="large" show-password="true" v-model="data.form.password" autocomplete="off"  prefix-icon="Lock"/>
        </el-form-item>
        <div>
          <el-button  style="width: 100%" size="large" type="primary" @click="login">登录</el-button>
        </div>
        <div style="text-align:right">
          忘记密码？请<a style="color:blue" href="@/retrieve">修改密码</a>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import {pushScopeId, reactive, ref} from "vue";
import request from "@/utils/request.js";
import {ElMessage} from "element-plus";
import router from "@/router/index.js";
const formRef = ref()
const login=()=>{
  request.post('/login',data.form).then(res =>{
    if (res.code ==='200'){
      //存储用户信息
      localStorage.setItem("code_user",JSON.stringify(res.data||{}))
      router.push('/manager/home')
      ElMessage.success('登录成功')
    }else {
      ElMessage.error(res.msg)
    }
  })
}

const data = reactive({
  form:{},
  rules:{
    idCard:[
      {required:true,message:'请输入账号',trigger:'blur'}
    ],
    password:[
      {required:true,message:'请输入密码',trigger:'blur'}
    ]
  }
})
</script>


<style >
.bg{
  width: 100vh;
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  overflow: hidden;
  background-image: url("@/assets/imgs/login.jpg");
  background-size: cover;
}
</style>

