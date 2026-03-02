
<template>
<div>
 <!--头部区域开始-->
  <!--logo，标题区域开始-->
  <div style="height: 60px;display: flex">
    <div style="width: 300px; display: flex;align-items: center;padding-left: 20px;background-color: #f40002">
    <img style="width: 40px;height: 40px;border-radius: 50%" src="@/assets/imgs/logo.jpg">
      <div style="font-size: 24px;font-weight: bold;color:#faf408" >
      党支部管理系统
      </div>
    </div>
      <!--logo，标题区域结束-->
      <!--页面路由显示区-->

    <div style="flex:1; display: flex; align-items: center; padding-left: 20px; border-bottom: 1px solid #ddd; background-color: #f40002; color: yellow">
      <span style="margin-right: 5px; cursor: pointer" @click="router.push('/manager/home')">首页</span>
      <!-- 确保动态内容直接暴露在父级 div 中 -->
      {{ router.currentRoute.value.name }}
    </div>
<!--    页面路由显示结束-->
    <!--头像姓名区-->
    <div style="width: fit-content;display: flex;align-items: center;padding-right: 20px;border-bottom:  1px solid #ddd">
      <el-dropdown @command="handleCommand">
        <div style="display: flex;align-items: center">
          <img v-if="data.user?.avatar" style="width: 40px;height: 40px;border-radius: 50%" :src="data.user?.avatar">
          <img v-else style="width: 40px;height: 40px;border-radius: 50%" src="@/assets/imgs/404.jpg">

          <span style="margin-right: 10px">{{data.user?.name}}</span>
          <el-icon class="el-icon--right">
            <arrow-down />
          </el-icon>
        </div>
        <template #dropdown>
          <el-dropdown-menu >
          <el-dropdown-item command="information">个人信息</el-dropdown-item>
          <el-dropdown-item command="password">修改密码</el-dropdown-item>
          <el-dropdown-item @click="logout">退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </div>

  <!--头部区域结束-->

  <!--下方区域开始-->
  <div style="display: flex">
<!--  菜单区域开始-->
  <div style="width: 300px;">
        <el-menu router :default-openeds="['1']" :default-active="router.currentRoute.value.path" style="min-height: calc(100vh - 60px)">
          <el-menu-item index="/manager/home">
            <el-icon><House /></el-icon>
            <span>首页</span>

          </el-menu-item>
          <el-menu-item index="/manager/zbxq"   >
            <el-icon><House /></el-icon>
            <span>支部详情</span>
          </el-menu-item>
          <el-sub-menu index="1"  v-if="data.user.idStatus==='支部书记'||data.user.idStatus==='宣传委员'||data.user.idStatus==='组织委员'" >
            <template #title >
              <el-icon><User/></el-icon>
              <span>党员信息管理</span>
            </template>
            <el-menu-item index="/manager/admin" v-if="data.user.idStatus==='支部书记'">党员信息</el-menu-item>
            <el-menu-item index="/manager/about" v-if="data.user.idStatus==='支部书记'">党员发展</el-menu-item>
            <el-menu-item index="/manager/notice" v-if="data.user.idStatus==='支部书记'||data.user.idStatus==='宣传委员'||data.user.idStatus==='组织委员'">系统公告</el-menu-item>
          </el-sub-menu>
          <el-sub-menu index="2">
            <template #title>
              <el-icon><List /></el-icon>
              <span>学习资料库</span>
            </template>
            <el-menu-item index="/manager/study">学习资源</el-menu-item>
          </el-sub-menu>
          <el-sub-menu index="3">
            <template #title>
              <el-icon><LocationInformation /></el-icon>
              <span>党建活动</span>
            </template>
            <el-menu-item index="/manager/activity">活动详情</el-menu-item>
            <el-menu-item index="/manager/active" v-if="data.user.idStatus==='支部书记'||data.user.idStatus==='宣传委员'">活动管理</el-menu-item>
          </el-sub-menu>

        </el-menu>

  </div>

  <!--  菜单区域结束-->

<!--  数据显示区域开始-->
  <div style="flex: 1;width: 0;padding: 10px;background-color: #ffdbdb">
    <RouterView @updateUser="updateUser" />
  </div>
  <!--  数据显示区域结束-->
  <!--下方区域结束-->
  </div>

</div>
</template>

<script setup>
import { useRouter } from 'vue-router';
import { reactive } from 'vue';

const updateUser=()=>{
  data.user = JSON.parse(localStorage.getItem("code_user")||'{}')

}

const  data = reactive({
  user: JSON.parse(localStorage.getItem('code_user')||"{}")
})
// 声明路由实例（唯一声明）
const router = useRouter();

const handleCommand = (command) => {
  // 根据命令跳转不同路由
  switch (command) {
    case 'information':
      router.push('/manager/information');
      break;
    case 'password':
      router.push('/manager/password');
      break;
  }
};
const logout=()=>{
  localStorage.removeItem('code_user')
  location.href='/login'
}
let userStr = localStorage.getItem('code_user')
if (userStr){
  let user = JSON.parse(userStr)
  if (user.name===null){
    location.href='/login'
  }
}else {
  location.href='/login'
}
</script>

<style>
.el-menu{
  background-color: #f40002;
  border-color: #f40002;
}
.el-menu-item{
  color: #faf408;
}
.span{
  color: #faf408;
}
.el-sub-menu__title{
  color: #faf408;
}
.el-sub-menu__title:hover {
  background-color: #f40002;
}
.el-menu-item:hover{
  background-color: #e86a6a;
  color: #faf408;
}
.el-menu-item.is-active{
  color: #f40002;
  background-color: #faf408;
}
.el-tooltip__trigger{
  outline: none;
}
.el-dropdown{
  cursor: pointer;
}
.el-menu--inline .el-menu-item{
  padding-left: 55px !important;
}
</style>
