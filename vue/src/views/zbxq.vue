<template>
<!--  表格开始-->
  <div  class="card" style="margin-right: 5px;margin-top: 5px;">
    支部风采
  </div>
  <div  class="card" style="margin-right: 5px;margin-top: 5px;">
    山东建筑大学理学院信息与计算科学党支部
  </div>

  <div  class="card" style="margin-right: 5px;margin-top: 5px;">
    <span>支部委员会委员</span>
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
    </el-table>
  </div>
<!--  表格结束-->

<!--  功能按钮开始-->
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
  idStatus: null,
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

const load = () => {
  request.get('/admin/selectByStatus') // 无参数
      .then(res => {
        if (res.code === '200') {
          data.tableData = res.data; // 直接使用 res.data
          data.total = res.data.length; // 若无分页总数，使用列表长度
        } else {
          ElMessage.error(res.msg);
        }
      })
      .catch(error => {
        ElMessage.error('加载数据失败，请稍后重试');
        console.error('加载数据失败:', error);
      });
};
load()

const handleSelectionChange = (rows) => {//rows是实际选择的数组
  data.rows = rows
  data.ids = data.rows.map(v => v.id)//map可以将一个对象的数组转换成一个纯数字的数组
}

</script>
