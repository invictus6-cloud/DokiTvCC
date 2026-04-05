<template>
  <div class="search-page">
    <h2>🔍 搜索</h2>
    
    <div class="search-box">
      <el-input 
        v-model="keyword" 
        placeholder="搜索视频或用户..." 
        size="large"
        @keyup.enter="handleSearch"
      >
        <template #append>
          <el-button @click="handleSearch">搜索</el-button>
        </template>
      </el-input>
    </div>

    <el-tabs v-model="activeTab" @tab-change="handleSearch">
      <el-tab-pane label="视频" name="video">
        <div class="video-grid" v-loading="loading">
          <div v-if="videos.length === 0 && !loading && searched" class="empty">
            未找到相关视频
          </div>
          <div v-for="video in videos" :key="video.videoId" class="video-card">
            <div class="cover">
              <img :src="video.coverUrl || 'https://via.placeholder.com/320x180?text=No+Cover'" :alt="video.title" />
            </div>
            <div class="info">
              <h3 class="title">{{ video.title }}</h3>
              <p class="desc">{{ video.description || '暂无简介' }}</p>
            </div>
          </div>
        </div>
      </el-tab-pane>
      
      <el-tab-pane label="用户" name="user">
        <div class="user-list" v-loading="loading">
          <div v-if="users.length === 0 && !loading && searched" class="empty">
            未找到相关用户
          </div>
          <div v-for="user in users" :key="user.userId" class="user-card">
            <el-avatar :size="60" :src="user.avatar">
              {{ user.nickname?.charAt(0) || 'U' }}
            </el-avatar>
            <div class="user-info">
              <h3>{{ user.nickname || '匿名用户' }}</h3>
              <p>{{ user.description || '这个人很懒，什么都没写~' }}</p>
            </div>
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { searchVideo, searchUser } from '../api/video'

const keyword = ref('')
const activeTab = ref('video')
const videos = ref([])
const users = ref([])
const loading = ref(false)
const searched = ref(false)

const handleSearch = async () => {
  if (!keyword.value.trim()) return
  
  loading.value = true
  searched.value = true
  
  try {
    if (activeTab.value === 'video') {
      const res = await searchVideo(keyword.value)
      if (res.code === 200) {
        videos.value = res.data || []
      }
    } else {
      const res = await searchUser(keyword.value)
      if (res.code === 200) {
        users.value = res.data || []
      }
    }
  } catch (e) {
    console.error('搜索失败', e)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.search-page { padding: 20px; }
h2 { margin-bottom: 20px; color: #333; }
.search-box { max-width: 600px; margin-bottom: 30px; }
.video-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
  margin-top: 20px;
}
.video-card {
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}
.cover img { width: 100%; height: 160px; object-fit: cover; }
.info { padding: 12px; }
.title { font-size: 14px; font-weight: 500; margin-bottom: 8px; }
.desc { font-size: 12px; color: #999; }
.user-list { margin-top: 20px; }
.user-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: #fff;
  border-radius: 8px;
  margin-bottom: 12px;
}
.user-info h3 { font-size: 16px; margin-bottom: 4px; }
.user-info p { font-size: 14px; color: #999; }
.empty {
  text-align: center;
  padding: 60px;
  color: #999;
}
</style>
