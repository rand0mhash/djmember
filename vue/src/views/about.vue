<template>
  <div>
    <div class="container">
      <h2>党员发展符合年限统计</h2>
      <div class="status-list">
        <!-- 遍历每个状态 -->
        <div v-for="item in statusData" :key="item.name" class="status-item">
          <!-- 状态标题和人数 -->
          <div class="status-header">
            <span class="status-name">{{ item.name }}</span>
            <span class="status-count">({{ item.value }}人)</span>
          </div>

          <!-- 人员名单 -->
          <div class="member-list">
            <div v-if="item.people.length === 0" class="no-data">暂无人员</div>
            <div v-else v-for="(member, index) in item.people" :key="index" class="member-item">
              {{ index + 1 }}. {{ member }}
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from "vue";
import request from "@/utils/request.js";

const statusData = ref([]); // 响应式数据存储

const loadData = () => {
  request.get('/echarts/statusCount').then(res => {
    if (res.code === '200') {
      statusData.value = res.data.map(item => ({
        name: item.name,
        value: item.value,
        people: item.people || []
      }));
    }
  });
}

onMounted(() => {
  loadData();
});
</script>

<style scoped>
.container {
  max-width: 800px;
  margin: 20px auto;
  padding: 20px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.1);
}

h2 {
  text-align: center;
  color: #333;
  margin-bottom: 30px;
}

.status-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.status-item {
  border: 1px solid #eee;
  border-radius: 6px;
  padding: 15px;
  background: #f9f9f9;
}

.status-header {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
  padding-bottom: 10px;
  border-bottom: 1px solid #eee;
}

.status-name {
  font-weight: bold;
  color: #2c3e50;
  font-size: 16px;
}

.status-count {
  margin-left: 10px;
  color: #666;
  font-size: 14px;
}

.member-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(120px, 1fr));
  gap: 8px;
}

.member-item {
  padding: 6px 10px;
  background: #fff;
  border-radius: 4px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.1);
  font-size: 14px;
}

.no-data {
  color: #999;
  font-style: italic;
  padding: 10px;
  text-align: center;
}
</style>