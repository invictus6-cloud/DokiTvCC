<template>
  <div class="category-page">
    <h2>📂 视频分类</h2>
    
    <div class="category-tabs" v-loading="loadingCategories">
      <el-radio-group v-model="activeCategory" @change="loadCategoryVideos">
        <el-radio-button 
          v-for="cat in categories" 
          :key="cat.categoryId" 
          :value="cat.categoryId"
        >
          {{ cat.categoryName }}
        </el-radio-button>
      </el-radio-group>
    </div>

    <div class="video-grid" v-loading="loadingVideos">
      <div v-if="videos.length === 0 && !loadingVideos" class="empty">
        该分类暂无视频
      </div>
      <div v-for="video in videos" :key="video.videoId" class="video-card">
        <div class="cover">
          <img :src="video.coverUrl || 'https://via.placeholder.com/320x180?text=No+Cover'" :alt="video.title" />
        </div>
        <div class="info">
          <h3 class="title">{{ video.title }}</h3>
          <div class="meta">
            <span>👤 {{ video.nickname || '匿名用户' }}</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getCategoryList, getCategoryVideos } from '../api/video'

const categories = ref([])
const videos = ref([])
const activeCategory = ref(1)
const loadingCategories = ref(false)
const loadingVideos = ref(false)

const loadCategories = async () => {
  loadingCategories.value = true
  try {
    const res = await getCategoryList()
    if (res.code === 200) {
      categories.value = res.data || []
      if (categories.value.length > 0) {
        activeCategory.value = categories.value[0].categoryId
        loadCategoryVideos()
      }
    }
  } catch (e) {
    console.error('加载分类失败', e)
  } finally {
    loadingCategories.value = false
  }
}

const loadCategoryVideos = async () => {
  loadingVideos.value = true
  try {
    const res = await getCategoryVideos(activeCategory.value)
    if (res.code === 200) {
      videos.value = res.data || []
    }
  } catch (e) {
    console.error('加载视频失败', e)
  } finally {
    loadingVideos.value = false
  }
}

onMounted(loadCategories)
</script>

<style scoped>
.category-page { padding: 20px; }
h2 { margin-bottom: 20px; color: #333; }
.category-tabs { margin-bottom: 30px; }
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
}
.cover img { width: 100%; height: 160px; object-fit: cover; }
.info { padding: 12px; }
.title { font-size: 14px; font-weight: 500; margin-bottom: 8px; }
.meta { font-size: 12px; color: #999; }
.empty {
  grid-column: 1 / -1;
  text-align: center;
  padding: 60px;
  color: #999;
}
</style>
