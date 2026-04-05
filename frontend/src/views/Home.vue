<template>
  <div class="home">
    <h2>🎬 热门视频</h2>
    <div class="video-grid" v-loading="loading">
      <div v-if="videos.length === 0 && !loading" class="empty">
        暂无视频，快去上传第一个视频吧！
      </div>
      <div v-for="video in videos" :key="video.videoId" class="video-card" @click="goToVideo(video.videoId)">
        <div class="cover">
          <img :src="video.coverUrl || 'https://via.placeholder.com/320x180?text=No+Cover'" :alt="video.title" />
          <span class="duration">{{ formatDuration(video.duration) }}</span>
        </div>
        <div class="info">
          <h3 class="title">{{ video.title }}</h3>
          <div class="meta">
            <span>👤 {{ video.nickname || '匿名用户' }}</span>
            <span>👁 {{ video.viewCount || 0 }}</span>
          </div>
        </div>
      </div>
    </div>
    
    <div class="pagination" v-if="videos.length > 0">
      <el-pagination 
        v-model:current-page="currentPage"
        :page-size="pageSize"
        :total="100"
        layout="prev, pager, next"
        @current-change="loadVideos"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getVideoList } from '../api/video'

const router = useRouter()

const videos = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = 12

const loadVideos = async () => {
  loading.value = true
  try {
    const res = await getVideoList(currentPage.value, pageSize)
    if (res.code === 200) {
      videos.value = res.data || []
    }
  } catch (e) {
    console.error('加载视频失败', e)
  } finally {
    loading.value = false
  }
}

const formatDuration = (seconds) => {
  if (!seconds) return '00:00'
  const min = Math.floor(seconds / 60)
  const sec = Math.floor(seconds % 60)
  return `${min.toString().padStart(2, '0')}:${sec.toString().padStart(2, '0')}`
}

const goToVideo = (videoId) => {
  router.push(`/video/${videoId}`)
}

onMounted(loadVideos)
</script>

<style scoped>
.home { padding: 20px; }
h2 { margin-bottom: 20px; color: #333; }
.video-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}
.video-card {
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
  cursor: pointer;
  transition: transform 0.2s;
}
.video-card:hover { transform: translateY(-4px); }
.cover { position: relative; }
.cover img { width: 100%; height: 160px; object-fit: cover; }
.duration {
  position: absolute;
  bottom: 8px;
  right: 8px;
  background: rgba(0,0,0,0.7);
  color: #fff;
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 12px;
}
.info { padding: 12px; }
.title {
  font-size: 14px;
  font-weight: 500;
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.meta { font-size: 12px; color: #999; display: flex; gap: 12px; }
.pagination { margin-top: 30px; display: flex; justify-content: center; }
.empty {
  grid-column: 1 / -1;
  text-align: center;
  padding: 60px;
  color: #999;
  font-size: 16px;
}
</style>
