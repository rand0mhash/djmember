<template>
  <div class="bg">
    <div style="width: 350px;background-color: #fff4f4;border-radius: 5px; box-shadow:0 0 10px rgba(0,0,0,0.1);padding: 40px 20px" >
      <el-form ref="formRef" :model="data.form" rules="data.rules">
        <div style="margin-bottom: 40px ; text-align:center;font-weight: bold;font-size: 24px">修改密码</div>
        <el-form-item prop="oldpassword"  >
          <el-input size="large" v-model="data.form.oldpassword" autocomplete="off"  prefix-icon="Lock" placeholder="请输入原密码"/>
        </el-form-item>
        <el-form-item prop="newpassword"  >
          <el-input size="large" show-password="true" v-model="data.form.newpassword" autocomplete="off"  prefix-icon="Lock" placeholder="请输入新密码"/>
        </el-form-item>
        <el-form-item prop="newtpassword"  >
          <el-input size="large" show-password="true" v-model="data.form.newtpassword" autocomplete="off"  prefix-icon="Lock" placeholder="请再一次输入新密码"/>
        </el-form-item>
        <div>
          <el-button  style="width: 100%" size="large" type="primary" @click="password">确认修改</el-button>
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
const password=()=>{
  const mergedObject = {
    password: data.form.newpassword,
    idCard: data.user.idCard
  };
  request.post('/password',mergedObject).then(res =>{
    if (res.code ==='200'){
      ElMessage.success('修改成功')
      data.user.password = data.form.newpassword;
      // 将更新后的 user 对象存回本地存储
      localStorage.setItem('code_user', JSON.stringify(data.user));
      router.push('/manager/home')
    }else {
      ElMessage.error(res.msg)
    }
  })
}


const data = reactive({
  user:JSON.parse(localStorage.getItem('code_user')||"{}"),
  form:{},
  rules:{
    oldpassword:[
      {required:true,message:'请输入原密码',trigger:'blur'}
    ],
    newpassword:[
      {required:true,message:'请输入新密码',trigger:'blur'}
    ],
    newtpassword:[
      {required:true,message:'请再次输入新密码',trigger:'blur'}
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
  background-image: url("@/assets/imgs/loginbg2.png");
  background-size: cover;
}
</style>
