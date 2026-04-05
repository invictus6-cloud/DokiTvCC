<template>
  <div class="video-page">
    <el-row :gutter="20">
      <!-- 左侧：视频播放+弹幕+评论 -->
      <el-col :span="17">
        <div class="video-container">
          <!-- 视频播放器 -->
          <div class="player-wrapper">
            <video 
              ref="videoRef"
              :src="videoSrc" 
              controls 
              @timeupdate="onTimeUpdate"
              @play="onPlay"
              @pause="onPause"
            ></video>
            <!-- 弹幕层 -->
            <div class="danmaku-layer" ref="danmakuLayer">
              <div 
                v-for="danmaku in visibleDanmaku" 
                :key="danmaku.id"
                class="danmaku-item"
                :style="danmaku.style"
              >{{ danmaku.text }}</div>
            </div>
          </div>
          
          <!-- 弹幕发送 -->
          <div class="danmaku-input">
            <el-input 
              v-model="danmakuText" 
              placeholder="发送弹幕..."
              @keyup.enter="sendDanmaku"
              :disabled="!userInfo"
            >
              <template #append>
                <el-button @click="sendDanmaku" :disabled="!userInfo">发送</el-button>
              </template>
            </el-input>
            <span class="online-count">在线: {{ onlineCount }}</span>
          </div>

          <!-- 视频信息 -->
          <div class="video-info">
            <h1>{{ videoInfo.title }}</h1>
            <div class="meta">
              <span>{{ videoInfo.playCount }} 播放</span>
              <span>{{ formatDate(videoInfo.createTime) }}</span>
            </div>
            
            <!-- 互动按钮 -->
            <div class="actions">
              <el-button 
                :type="actionState.like ? 'primary' : 'default'"
                @click="handleLike"
                :disabled="!userInfo"
              >
                👍 {{ videoInfo.likeCount }}
              </el-button>
              <el-button 
                :type="actionState.coin ? 'primary' : 'default'"
                @click="handleCoin"
                :disabled="!userInfo"
              >
                🪙 {{ videoInfo.coinCount }}
              </el-button>
              <el-button 
                :type="actionState.favorite ? 'primary' : 'default'"
                @click="handleFavorite"
                :disabled="!userInfo"
              >
                ⭐ {{ videoInfo.favoriteCount }}
              </el-button>
              <el-button type="danger" @click="handleTriple" :disabled="!userInfo">
                一键三连
              </el-button>
            </div>
            
            <!-- UP主信息 -->
            <div class="author-info">
              <el-avatar :src="videoInfo.avatar" :size="50">{{ videoInfo.nickname?.[0] }}</el-avatar>
              <div class="author-detail">
                <span class="name">{{ videoInfo.nickname }}</span>
                <span class="fans">{{ videoInfo.fansCount }} 粉丝</span>
              </div>
              <el-button 
                v-if="userInfo && userInfo.userId !== videoInfo.userId"
                :type="followState === 0 ? 'primary' : 'default'"
                @click="handleFollow"
              >
                {{ followState === 0 ? '关注' : followState === 1 ? '已关注' : '互相关注' }}
              </el-button>
            </div>
            
            <div class="description">
              <p>{{ videoInfo.description }}</p>
              <div class="tags">
                <el-tag v-for="tag in videoInfo.tags?.split(',')" :key="tag" size="small">{{ tag }}</el-tag>
              </div>
            </div>
          </div>
          
          <!-- 评论区 -->
          <div class="comment-section">
            <h3>评论 ({{ comments.length }})</h3>
            <div class="comment-input" v-if="userInfo">
              <el-input 
                v-model="commentText" 
                type="textarea" 
                :rows="2" 
                placeholder="发表评论..."
              />
              <el-button type="primary" @click="submitComment">发布评论</el-button>
            </div>
            <div v-else class="login-tip">
              <el-button type="primary" link>登录后发表评论</el-button>
            </div>
            
            <div class="comment-list">
              <div v-for="comment in comments" :key="comment.commentId" class="comment-item">
                <el-avatar :src="comment.avatar" :size="40">{{ comment.nickname?.[0] }}</el-avatar>
                <div class="comment-content">
                  <div class="comment-header">
                    <span class="name">{{ comment.nickname }}</span>
                    <span class="time">{{ formatDate(comment.createTime) }}</span>
                  </div>
                  <p>{{ comment.content }}</p>
                </div>
              </div>
            </div>
          </div>
        </div>
      </el-col>
      
      <!-- 右侧：推荐视频 -->
      <el-col :span="7">
        <div class="recommend-section">
          <h3>推荐视频</h3>
          <div 
            v-for="video in recommendVideos" 
            :key="video.videoId" 
            class="recommend-item"
            @click="goToVideo(video.videoId)"
          >
            <el-image :src="video.thumbnail" fit="cover" class="thumb" />
            <div class="info">
              <p class="title">{{ video.title }}</p>
              <span class="author">{{ video.nickname }}</span>
              <span class="play">{{ video.playCount }} 播放</span>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { 
  getVideoDetail, getCommentList, createComment,
  likeVideo, cancelLikeVideo, coinVideo, favoriteVideo, cancelFavoriteVideo, tripleAction
} from '../api/video'
import { followUser, cancelFollow } from '../api/user'

const route = useRoute()
const router = useRouter()

const videoRef = ref(null)
const danmakuLayer = ref(null)
const videoInfo = ref({})
const comments = ref([])
const recommendVideos = ref([])
const actionState = ref({ like: false, coin: false, favorite: false, likeId: null, favoriteId: null })
const followState = ref(0)

const danmakuText = ref('')
const commentText = ref('')
const onlineCount = ref(0)
const currentTime = ref(0)
const isPlaying = ref(false)

const userInfo = computed(() => {
  const stored = localStorage.getItem('userInfo')
  return stored ? JSON.parse(stored) : null
})

// 转换MinIO URL为代理地址
const videoSrc = computed(() => {
  const url = videoInfo.value.fileUrl
  if (!url) return ''
  // 将 http://127.0.0.1:9000 替换为 /minio
  return url.replace(/^http:\/\/127\.0\.0\.1:9000/, '/minio')
})

// 弹幕相关
const allDanmaku = ref([])
const visibleDanmaku = ref([])
let ws = null
let danmakuId = 0

// 初始化WebSocket
const initWebSocket = () => {
  const videoId = route.params.id
  ws = new WebSocket(`ws://127.0.0.1:9101/ws/${videoId}`)
  
  ws.onopen = () => {
    console.log('WebSocket connected')
  }
  
  ws.onmessage = (event) => {
    const data = JSON.parse(event.data)
    if (data.type === 1) { // 在线人数
      onlineCount.value = data.data
    } else if (data.type === 2) { // 弹幕消息
      addDanmaku(data.data)
    } else if (data.type === 3) { // 需要登录
      ElMessage.warning(data.data)
    }
  }
  
  ws.onclose = () => {
    console.log('WebSocket closed')
  }
}

const addDanmaku = (bullet) => {
  const id = danmakuId++
  const track = id % 8
  const item = {
    id,
    text: bullet.text,
    playbackTime: bullet.playbackTime,
    style: {
      top: `${track * 30 + 10}px`,
      animationDuration: '8s',
      animationDelay: '0s'
    }
  }
  allDanmaku.value.push(item)
  if (Math.abs(currentTime.value - bullet.playbackTime) < 2) {
    showDanmaku(item)
  }
}

const showDanmaku = (item) => {
  visibleDanmaku.value.push(item)
  setTimeout(() => {
    visibleDanmaku.value = visibleDanmaku.value.filter(d => d.id !== item.id)
  }, 8000)
}

const sendDanmaku = () => {
  if (!danmakuText.value.trim() || !userInfo.value) return
  
  const message = JSON.stringify({
    userId: userInfo.value.userId,
    videoId: route.params.id,
    content: danmakuText.value,
    playbackTime: Math.floor(currentTime.value)
  })
  
  if (ws && ws.readyState === WebSocket.OPEN) {
    ws.send(message)
    danmakuText.value = ''
  }
}

const onTimeUpdate = () => {
  if (videoRef.value) {
    currentTime.value = videoRef.value.currentTime
  }
}

const onPlay = () => { isPlaying.value = true }
const onPause = () => { isPlaying.value = false }

// 加载视频数据
const loadVideoData = async () => {
  const videoId = route.params.id  // 保持字符串，避免精度丢失
  const userId = userInfo.value?.userId || 0
  
  try {
    const res = await getVideoDetail(videoId, userId)
    if (res.code === 200) {
      const data = res.data
      videoInfo.value = data.videoDetailsResponse || {}
      recommendVideos.value = data.videoRecommendListResponse || []
      followState.value = data.follow || 0
      
      if (data.tripleActionResponse) {
        actionState.value = {
          like: data.tripleActionResponse.like,
          coin: data.tripleActionResponse.coin,
          favorite: data.tripleActionResponse.favorite,
          likeId: data.tripleActionResponse.likeId,
          favoriteId: data.tripleActionResponse.favoriteId
        }
      }
      
      // 加载历史弹幕
      if (data.onlineBulletList) {
        data.onlineBulletList.forEach(b => {
          const id = danmakuId++
          allDanmaku.value.push({
            id,
            text: b.text,
            playbackTime: b.playbackTime
          })
        })
      }
    }
    
    // 加载评论
    const commentRes = await getCommentList(videoId)
    if (commentRes.code === 200) {
      comments.value = commentRes.data || []
    }
  } catch (e) {
    console.error(e)
  }
}

// 互动操作
const handleLike = async () => {
  if (!userInfo.value) return
  try {
    if (actionState.value.like) {
      await cancelLikeVideo(route.params.id, userInfo.value.userId, actionState.value.likeId)
      actionState.value.like = false
      videoInfo.value.likeCount--
    } else {
      const res = await likeVideo(route.params.id, userInfo.value.userId)
      if (res.code === 200) {
        actionState.value.like = true
        actionState.value.likeId = res.data
        videoInfo.value.likeCount++
      }
    }
  } catch (e) {
    ElMessage.error('操作失败')
  }
}

const handleCoin = async () => {
  if (!userInfo.value || actionState.value.coin) return
  try {
    const res = await coinVideo(route.params.id, userInfo.value.userId)
    if (res.code === 200) {
      actionState.value.coin = true
      videoInfo.value.coinCount++
      ElMessage.success('投币成功')
    }
  } catch (e) {
    ElMessage.error('投币失败')
  }
}

const handleFavorite = async () => {
  if (!userInfo.value) return
  try {
    if (actionState.value.favorite) {
      await cancelFavoriteVideo(route.params.id, userInfo.value.userId, actionState.value.favoriteId)
      actionState.value.favorite = false
      videoInfo.value.favoriteCount--
    } else {
      const res = await favoriteVideo(route.params.id, userInfo.value.userId)
      if (res.code === 200) {
        actionState.value.favorite = true
        actionState.value.favoriteId = res.data
        videoInfo.value.favoriteCount++
      }
    }
  } catch (e) {
    ElMessage.error('操作失败')
  }
}

const handleTriple = async () => {
  if (!userInfo.value) return
  try {
    const res = await tripleAction(route.params.id, userInfo.value.userId)
    if (res.code === 200) {
      actionState.value.like = true
      actionState.value.coin = true
      actionState.value.favorite = true
      ElMessage.success('三连成功！')
      loadVideoData()
    }
  } catch (e) {
    ElMessage.error('三连失败')
  }
}

const handleFollow = async () => {
  if (!userInfo.value) return
  try {
    if (followState.value === 0) {
      await followUser(userInfo.value.userId, videoInfo.value.userId)
      followState.value = 1
      ElMessage.success('关注成功')
    } else {
      await cancelFollow(userInfo.value.userId, videoInfo.value.userId)
      followState.value = 0
      ElMessage.success('已取消关注')
    }
  } catch (e) {
    ElMessage.error('操作失败')
  }
}

const submitComment = async () => {
  if (!commentText.value.trim() || !userInfo.value) return
  try {
    const res = await createComment(
      route.params.id, 
      userInfo.value.userId, 
      commentText.value
    )
    if (res.code === 200) {
      comments.value.unshift(res.data)
      commentText.value = ''
      ElMessage.success('评论成功')
    }
  } catch (e) {
    ElMessage.error('评论失败')
  }
}

const goToVideo = (videoId) => {
  router.push(`/video/${videoId}`)
}

const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleDateString()
}

watch(() => route.params.id, () => {
  if (route.params.id) {
    loadVideoData()
    if (ws) ws.close()
    initWebSocket()
  }
})

onMounted(() => {
  loadVideoData()
  initWebSocket()
})

onUnmounted(() => {
  if (ws) ws.close()
})
</script>

<style scoped>
.video-page {
  max-width: 1400px;
  margin: 0 auto;
  padding: 20px;
}

.player-wrapper {
  position: relative;
  background: #000;
  border-radius: 8px;
  overflow: hidden;
}

.player-wrapper video {
  width: 100%;
  display: block;
}

.danmaku-layer {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  overflow: hidden;
}

.danmaku-item {
  position: absolute;
  white-space: nowrap;
  color: #fff;
  font-size: 18px;
  text-shadow: 1px 1px 2px rgba(0,0,0,0.8);
  animation: danmaku-move linear forwards;
  right: -100%;
}

@keyframes danmaku-move {
  from { transform: translateX(0); }
  to { transform: translateX(calc(-100vw - 100%)); }
}

.danmaku-input {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 10px 0;
}

.danmaku-input .el-input {
  flex: 1;
}

.online-count {
  color: #999;
  font-size: 14px;
}

.video-info {
  padding: 20px 0;
}

.video-info h1 {
  margin: 0 0 10px;
  font-size: 20px;
}

.meta {
  color: #999;
  font-size: 14px;
}

.meta span {
  margin-right: 15px;
}

.actions {
  margin: 20px 0;
  display: flex;
  gap: 10px;
}

.author-info {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px;
  background: #f5f5f5;
  border-radius: 8px;
  margin: 15px 0;
}

.author-detail {
  flex: 1;
}

.author-detail .name {
  display: block;
  font-weight: bold;
}

.author-detail .fans {
  color: #999;
  font-size: 12px;
}

.description {
  color: #666;
  line-height: 1.6;
}

.tags {
  margin-top: 10px;
}

.tags .el-tag {
  margin-right: 5px;
}

.comment-section {
  margin-top: 30px;
}

.comment-input {
  margin: 15px 0;
}

.comment-input .el-button {
  margin-top: 10px;
}

.comment-list {
  margin-top: 20px;
}

.comment-item {
  display: flex;
  gap: 15px;
  padding: 15px 0;
  border-bottom: 1px solid #eee;
}

.comment-content {
  flex: 1;
}

.comment-header {
  margin-bottom: 5px;
}

.comment-header .name {
  font-weight: bold;
  margin-right: 10px;
}

.comment-header .time {
  color: #999;
  font-size: 12px;
}

.recommend-section h3 {
  margin-bottom: 15px;
}

.recommend-item {
  display: flex;
  gap: 10px;
  padding: 10px 0;
  cursor: pointer;
  border-bottom: 1px solid #eee;
}

.recommend-item:hover {
  background: #f9f9f9;
}

.recommend-item .thumb {
  width: 120px;
  height: 70px;
  border-radius: 4px;
}

.recommend-item .info {
  flex: 1;
}

.recommend-item .title {
  margin: 0;
  font-size: 14px;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.recommend-item .author,
.recommend-item .play {
  font-size: 12px;
  color: #999;
  margin-right: 10px;
}

.login-tip {
  padding: 20px;
  text-align: center;
  background: #f5f5f5;
  border-radius: 8px;
}
</style>
