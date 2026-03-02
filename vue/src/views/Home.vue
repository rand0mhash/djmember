<template>
  <div>
    <div class="card">
      心中有信仰，才能有力量
    </div>
    <div class="card" style="margin-top: 20px">
      <div style="font-size: 20px;margin-bottom: 20px">系统公告</div>

      <el-timeline style="max-width: 600px">
        <el-timeline-item
            v-for="item in data.noticeData"
            :key="item.id"
            :timestamp="item.time"
            placement="top"
        >
          <el-card>
            <h4>{{ item.title }}</h4>
            <p>{{ item.content }}</p>
            <div style="margin-top: 15px; display: flex; align-items: center; gap: 10px">
              <el-tag type="success">已确认：{{ item.confirmedCount }}人</el-tag>
              <el-tag type="info">未确认：{{ item.total - item.confirmedCount }}人</el-tag>
              <el-button
                  @click="handleConfirm(item.id)"
                  :disabled="item.isConfirmed || data.loading"
                  type="primary"
              >
                {{ item.isConfirmed ? '已确认' : '确认' }}
              </el-button>

            </div>
          </el-card>
        </el-timeline-item>
      </el-timeline>
    </div>
  </div>
</template>

<script setup>
import {reactive, onMounted} from "vue";
import request from "@/utils/request.js";
import {ElMessage} from "element-plus";

const data = reactive({
  user: JSON.parse(localStorage.getItem('code_user') || "{}"),
  noticeData: [],
  loading: false
});

const loadNotices = async () => {
  try {
    data.loading = true;
    const res = await request.get('/notice/selectAll');
    if (res.code === "200" && Array.isArray(res.data)) {
      data.noticeData = await Promise.all(
          res.data.map(async notice => {
            try {
              const confirmRes = await request.get('/confirm/status', {
                params: {
                  noticeId: notice.id,
                  userId: data.user?.id || 0 // 处理未登录情况
                }
              });
              // 使用可选链和默认值处理空数据
              return {
                ...notice,
                confirmedCount: confirmRes.data?.confirmedCount || 0,
                total: confirmRes.data?.totalMembers || 0,
                isConfirmed: confirmRes.data?.isConfirmed || false
              };
            } catch (error) {
              ElMessage.error(`公告 ${notice.id} 确认状态加载失败: ${error.message}`);
              return {
                ...notice,
                confirmedCount: 0,
                total: 0,
                isConfirmed: false
              };
            }
          })
      );
    }
  } catch (error) {
    ElMessage.error("加载公告失败: " + error.message);
  } finally {
    data.loading = false;
  }
};

const handleConfirm = async (noticeId) => {
  if (!data.user?.id) {
    ElMessage.error("请先登录");
    return;
  }
  try {
    data.loading = true;
    // 关键：使用 POST 请求，并通过 data 传递请求体
    await request.post('/confirm/add', {
      userId: data.user.id,
      noticeId: noticeId

    });
    ElMessage.success("确认成功");
    await loadNotices();
  } catch (error) {
    console.error("确认失败:", error);
    ElMessage.error("确认失败: " + (error.response?.data?.msg || "网络错误"));
  } finally {
    data.loading = false;
  }
};

onMounted(() => {
  loadNotices();
});
</script>