<template>
  <div class="profile-page">
    <!-- 用户信息头部 -->
    <div class="profile-header">
      <el-avatar :src="profile.avatar" :size="100">{{ profile.nickname?.[0] }}</el-avatar>
      <div class="user-info">
        <h1>{{ profile.nickname }}</h1>
        <p class="bio">{{ profile.signature || '这个人很懒，什么都没写' }}</p>
        <div class="stats">
          <div class="stat-item" @click="showFollowing">
            <span class="num">{{ profile.followingCount || 0 }}</span>
            <span class="label">关注</span>
          </div>
          <div class="stat-item" @click="showFollowers">
            <span class="num">{{ profile.fansCount || 0 }}</span>
            <span class="label">粉丝</span>
          </div>
          <div class="stat-item">
            <span class="num">{{ profile.likeCount || 0 }}</span>
            <span class="label">获赞</span>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 标签页 -->
    <el-tabs v-model="activeTab" @tab-change="handleTabChange">
      <el-tab-pane label="我的投稿" name="submit">
        <div class="video-grid" v-loading="loading">
          <div 
            v-for="video in submitVideos" 
            :key="video.videoId" 
            class="video-card"
            @click="goToVideo(video.videoId)"
          >
            <el-image :src="video.thumbnail" fit="cover" class="thumb">
              <template #error>
                <div class="image-placeholder">
                  🎥
                </div>
              </template>
            </el-image>
            <div class="duration">{{ formatDuration(video.duration) }}</div>
            <div class="info">
              <p class="title">{{ video.title }}</p>
              <div class="meta">
                <span>{{ video.playCount }} 播放</span>
                <span>{{ formatDate(video.createTime) }}</span>
              </div>
            </div>
          </div>
          <el-empty v-if="!loading && submitVideos.length === 0" description="暂无投稿视频" />
        </div>
      </el-tab-pane>
      
      <el-tab-pane label="我的收藏" name="favorite">
        <div class="video-grid" v-loading="loading">
          <div 
            v-for="video in favoriteVideos" 
            :key="video.videoId" 
            class="video-card"
            @click="goToVideo(video.videoId)"
          >
            <el-image :src="video.thumbnail" fit="cover" class="thumb">
              <template #error>
                <div class="image-placeholder">
                  🎥
                </div>
              </template>
            </el-image>
            <div class="info">
              <p class="title">{{ video.title }}</p>
              <div class="meta">
                <span>{{ video.nickname }}</span>
              </div>
            </div>
          </div>
          <el-empty v-if="!loading && favoriteVideos.length === 0" description="暂无收藏" />
        </div>
      </el-tab-pane>
      
      <el-tab-pane label="点赞视频" name="like">
        <div class="video-grid" v-loading="loading">
          <div 
            v-for="video in likeVideos" 
            :key="video.videoId" 
            class="video-card"
            @click="goToVideo(video.videoId)"
          >
            <el-image :src="video.thumbnail" fit="cover" class="thumb">
              <template #error>
                <div class="image-placeholder">
                  🎥
                </div>
              </template>
            </el-image>
            <div class="info">
              <p class="title">{{ video.title }}</p>
              <div class="meta">
                <span>{{ video.nickname }}</span>
              </div>
            </div>
          </div>
          <el-empty v-if="!loading && likeVideos.length === 0" description="暂无点赞视频" />
        </div>
      </el-tab-pane>
      
      <el-tab-pane label="投币视频" name="coin">
        <div class="video-grid" v-loading="loading">
          <div 
            v-for="video in coinVideos" 
            :key="video.videoId" 
            class="video-card"
            @click="goToVideo(video.videoId)"
          >
            <el-image :src="video.thumbnail" fit="cover" class="thumb">
              <template #error>
                <div class="image-placeholder">
                  🎥
                </div>
              </template>
            </el-image>
            <div class="info">
              <p class="title">{{ video.title }}</p>
              <div class="meta">
                <span>{{ video.nickname }}</span>
              </div>
            </div>
          </div>
          <el-empty v-if="!loading && coinVideos.length === 0" description="暂无投币视频" />
        </div>
      </el-tab-pane>
    </el-tabs>
    
    <!-- 关注/粉丝弹窗 -->
    <el-dialog v-model="showUserList" :title="userListTitle" width="500px">
      <div class="user-list">
        <div v-for="user in userList" :key="user.userId" class="user-item">
          <el-avatar :src="user.avatar" :size="50">{{ user.nickname?.[0] }}</el-avatar>
          <div class="user-detail">
            <span class="name">{{ user.nickname }}</span>
            <span class="fans">{{ user.fansCount }} 粉丝</span>
          </div>
          <el-button 
            v-if="userInfo && user.userId !== userInfo.userId"
            size="small"
            :type="user.follow === 0 ? 'primary' : 'default'"
            @click="handleFollowUser(user)"
          >
            {{ user.follow === 0 ? '关注' : '已关注' }}
          </el-button>
        </div>
        <el-empty v-if="userList.length === 0" description="暂无数据" />
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { 
  getSubmitVideoList, getFavoriteVideoList, getLikeVideoList, getCoinVideoList 
} from '../api/video'
import { 
  getUserInfo, getFollowingList, getFollowersList, followUser, cancelFollow 
} from '../api/user'

const router = useRouter()

const profile = ref({})
const activeTab = ref('submit')
const loading = ref(false)
const submitVideos = ref([])
const favoriteVideos = ref([])
const likeVideos = ref([])
const coinVideos = ref([])

const showUserList = ref(false)
const userListTitle = ref('')
const userList = ref([])

const userInfo = computed(() => {
  const stored = localStorage.getItem('userInfo')
  return stored ? JSON.parse(stored) : null
})

onMounted(() => {
  if (!userInfo.value) {
    ElMessage.warning('请先登录')
    router.push('/')
    return
  }
  
  loadProfile()
  loadSubmitVideos()
})

const loadProfile = async () => {
  try {
    const res = await getUserInfo(userInfo.value.userId, userInfo.value.userId)
    if (res.code === 200) {
      profile.value = res.data
    }
  } catch (e) {
    console.error(e)
  }
}

const loadSubmitVideos = async () => {
  loading.value = true
  try {
    const res = await getSubmitVideoList(userInfo.value.userId)
    if (res.code === 200) {
      submitVideos.value = res.data || []
    }
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const loadFavoriteVideos = async () => {
  loading.value = true
  try {
    const res = await getFavoriteVideoList(userInfo.value.userId)
    if (res.code === 200) {
      favoriteVideos.value = res.data || []
    }
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const loadLikeVideos = async () => {
  loading.value = true
  try {
    const res = await getLikeVideoList(userInfo.value.userId)
    if (res.code === 200) {
      likeVideos.value = res.data || []
    }
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const loadCoinVideos = async () => {
  loading.value = true
  try {
    const res = await getCoinVideoList(userInfo.value.userId)
    if (res.code === 200) {
      coinVideos.value = res.data || []
    }
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const handleTabChange = (tab) => {
  switch (tab) {
    case 'submit':
      if (submitVideos.value.length === 0) loadSubmitVideos()
      break
    case 'favorite':
      if (favoriteVideos.value.length === 0) loadFavoriteVideos()
      break
    case 'like':
      if (likeVideos.value.length === 0) loadLikeVideos()
      break
    case 'coin':
      if (coinVideos.value.length === 0) loadCoinVideos()
      break
  }
}

const showFollowing = async () => {
  userListTitle.value = '关注列表'
  showUserList.value = true
  try {
    const res = await getFollowingList(userInfo.value.userId)
    if (res.code === 200) {
      userList.value = res.data || []
    }
  } catch (e) {
    console.error(e)
  }
}

const showFollowers = async () => {
  userListTitle.value = '粉丝列表'
  showUserList.value = true
  try {
    const res = await getFollowersList(userInfo.value.userId)
    if (res.code === 200) {
      userList.value = res.data || []
    }
  } catch (e) {
    console.error(e)
  }
}

const handleFollowUser = async (user) => {
  try {
    if (user.follow === 0) {
      await followUser(userInfo.value.userId, user.userId)
      user.follow = 1
      ElMessage.success('关注成功')
    } else {
      await cancelFollow(userInfo.value.userId, user.userId)
      user.follow = 0
      ElMessage.success('已取消关注')
    }
  } catch (e) {
    ElMessage.error('操作失败')
  }
}

const goToVideo = (videoId) => {
  router.push(`/video/${videoId}`)
}

const formatDuration = (seconds) => {
  if (!seconds) return '00:00'
  const mins = Math.floor(seconds / 60)
  const secs = Math.floor(seconds % 60)
  return `${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
}

const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleDateString()
}
</script>

<style scoped>
.profile-page {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.profile-header {
  display: flex;
  gap: 30px;
  padding: 30px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  color: #fff;
  margin-bottom: 20px;
}

.user-info h1 {
  margin: 0 0 10px;
}

.bio {
  opacity: 0.8;
  margin-bottom: 20px;
}

.stats {
  display: flex;
  gap: 30px;
}

.stat-item {
  cursor: pointer;
  text-align: center;
}

.stat-item:hover {
  opacity: 0.8;
}

.stat-item .num {
  display: block;
  font-size: 24px;
  font-weight: bold;
}

.stat-item .label {
  font-size: 14px;
  opacity: 0.8;
}

.video-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 20px;
  padding: 20px 0;
}

.video-card {
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
  cursor: pointer;
  transition: transform 0.2s;
  position: relative;
}

.video-card:hover {
  transform: translateY(-5px);
}

.video-card .thumb {
  width: 100%;
  height: 135px;
}

.image-placeholder {
  width: 100%;
  height: 100%;
  background: #f0f0f0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 40px;
  color: #ccc;
}

.duration {
  position: absolute;
  right: 8px;
  top: 110px;
  background: rgba(0,0,0,0.7);
  color: #fff;
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 12px;
}

.video-card .info {
  padding: 12px;
}

.video-card .title {
  margin: 0 0 8px;
  font-size: 14px;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.video-card .meta {
  font-size: 12px;
  color: #999;
}

.video-card .meta span {
  margin-right: 10px;
}

.user-list {
  max-height: 400px;
  overflow-y: auto;
}

.user-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px 0;
  border-bottom: 1px solid #eee;
}

.user-detail {
  flex: 1;
}

.user-detail .name {
  display: block;
  font-weight: bold;
}

.user-detail .fans {
  font-size: 12px;
  color: #999;
}
</style>
