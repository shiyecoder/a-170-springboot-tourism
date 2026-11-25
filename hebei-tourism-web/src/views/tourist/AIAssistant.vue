<template>
  <div class="ai-assistant">
    <div class="page-card">
      <h2 class="page-title"><el-icon><MagicStick /></el-icon> AI智能旅游助手</h2>
      <p class="page-desc">将推荐、讲解和客服拆分为独立页面，支持流式输出</p>
      <el-tabs v-model="activeTab" class="ai-tabs" @tab-click="onTabClick">
        <el-tab-pane label="智能推荐" name="recommend" />
        <el-tab-pane label="AI导游讲解" name="guide" />
        <el-tab-pane label="智能客服" name="chat" />
      </el-tabs>
    </div>
    <router-view />
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()

const activeTab = computed({
  get() {
    if (route.path.includes('/ai/guide')) return 'guide'
    if (route.path.includes('/ai/chat')) return 'chat'
    return 'recommend'
  },
  set() {}
})

function onTabClick(tab) {
  router.push(`/ai/${tab.props.name}`)
}
</script>

<style scoped>
.page-desc { color: #909399; margin-top: 4px; }
.ai-tabs { margin-top: 12px; }
</style>
