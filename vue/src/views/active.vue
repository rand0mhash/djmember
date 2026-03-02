<template>
<div>
  这是活动管理

  <div class="card" >
    <div style="height: 400px"  id="pie"></div>
  </div>
</div>
</template>


<script setup>
import * as echarts from "echarts";
import {onMounted} from "vue";
import request from "@/utils/request.js";

const  loadpie=()=>{
  request.get('/echarts/pie').then(res =>{
    if (res.code==='200'){
      let  charDom = document.getElementById('pie')
      let  myChart = echarts.init(charDom)
      pieOptions.series[0].data=res.data
      myChart.setOption(pieOptions)
    }
  })
}
onMounted(()=>{
  loadpie()
})

let pieOptions = {
  title: {
    text: '各活动开展情况',
    left: 'center'
  },
  tooltip: {
    trigger: 'item'
  },
  legend: {
    orient: 'vertical',
    left: 'left'
  },
  series: [
    {
      name: 'Access From',
      type: 'pie',
      radius: '50%',
      data: [
        { value: 1048, name: '三会一课' },
        { value: 735, name: '讲党课' },
        { value: 484, name: '主题党日' },
        { value: 300, name: '谈心谈话' }
      ],
      emphasis: {
        itemStyle: {
          shadowBlur: 10,
          shadowOffsetX: 0,
          shadowColor: 'rgba(0, 0, 0, 0.5)'
        }
      }
    }
  ]
};



</script>

<style scoped>

</style>