<template>
  <div class="upload-page">
    <el-card>
      <template #header>
        <h2>上传视频</h2>
      </template>
      
      <el-form :model="form" label-width="100px">
        <!-- 视频上传 -->
        <el-form-item label="视频文件" required>
          <div class="upload-area" v-if="!videoFile">
            <input 
              type="file" 
              ref="videoInput"
              accept="video/*" 
              @change="handleVideoSelect"
              style="display: none"
            />
            <el-button type="primary" size="large" @click="$refs.videoInput.click()">
              📁 选择视频文件
            </el-button>
            <p class="tip">支持 MP4, AVI, MOV 等格式，最大 2GB</p>
          </div>
          
          <div v-else class="video-selected">
            <div class="file-info">
              🎥
              <span>{{ videoFile.name }}</span>
              <span class="size">{{ formatSize(videoFile.size) }}</span>
              <el-button type="danger" link @click="removeVideo">移除</el-button>
            </div>
            
            <!-- 上传进度 -->
            <div v-if="uploading" class="progress-area">
              <el-progress :percentage="uploadProgress" :status="uploadStatus" />
              <p class="status-text">{{ statusText }}</p>
            </div>
          </div>
        </el-form-item>
        
        <!-- 封面上传 -->
        <el-form-item label="视频封面" required>
          <div class="cover-upload">
            <input 
              type="file" 
              ref="coverInput"
              accept="image/*" 
              @change="handleCoverSelect"
              style="display: none"
            />
            <div v-if="coverPreview" class="cover-preview" @click="$refs.coverInput.click()">
              <img :src="coverPreview" />
              <div class="mask">点击更换</div>
            </div>
            <div v-else class="cover-placeholder" @click="$refs.coverInput.click()">
              ➕
              <span>上传封面</span>
            </div>
          </div>
        </el-form-item>
        
        <!-- 视频信息 -->
        <el-form-item label="标题" required>
          <el-input v-model="form.title" placeholder="请输入视频标题" maxlength="80" show-word-limit />
        </el-form-item>
        
        <el-form-item label="分类" required>
          <el-select v-model="form.categoryId" placeholder="选择分类">
            <el-option 
              v-for="cat in categories" 
              :key="cat.categoryId" 
              :label="cat.categoryName" 
              :value="cat.categoryId" 
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="标签">
          <el-input v-model="form.tags" placeholder="多个标签用逗号分隔" />
        </el-form-item>
        
        <el-form-item label="简介">
          <el-input 
            v-model="form.description" 
            type="textarea" 
            :rows="4" 
            placeholder="介绍一下你的视频内容..."
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
        
        <el-form-item>
          <el-button 
            type="primary" 
            size="large" 
            @click="submitVideo"
            :loading="submitting"
            :disabled="!canSubmit"
          >
            发布视频
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import SparkMD5 from 'spark-md5'
import { getCategoryList, submitVideo as submitVideoApi } from '../api/video'
import { checkFileExistence, getUploadUrls, uploadChunk, mergeChunk } from '../api/file'

const router = useRouter()

const videoFile = ref(null)
const coverFile = ref(null)
const coverPreview = ref('')
const categories = ref([])
const uploading = ref(false)
const uploadProgress = ref(0)
const uploadStatus = ref('')
const statusText = ref('')
const submitting = ref(false)
const fileUrl = ref('')

const form = ref({
  title: '',
  categoryId: null,
  tags: '',
  description: ''
})

const userInfo = computed(() => {
  const stored = localStorage.getItem('userInfo')
  return stored ? JSON.parse(stored) : null
})

const canSubmit = computed(() => {
  return videoFile.value && 
         coverFile.value && 
         form.value.title && 
         form.value.categoryId &&
         fileUrl.value
})

// 加载分类
onMounted(async () => {
  if (!userInfo.value) {
    ElMessage.warning('请先登录')
    router.push('/')
    return
  }
  
  try {
    const res = await getCategoryList()
    if (res.code === 200) {
      categories.value = res.data || []
    }
  } catch (e) {
    console.error(e)
  }
})

const handleVideoSelect = async (e) => {
  const file = e.target.files[0]
  if (!file) return
  
  if (file.size > 2 * 1024 * 1024 * 1024) {
    ElMessage.error('文件大小不能超过2GB')
    return
  }
  
  videoFile.value = file
  
  // 开始上传
  await uploadVideo(file)
}

const handleCoverSelect = (e) => {
  const file = e.target.files[0]
  if (!file) return
  
  coverFile.value = file
  coverPreview.value = URL.createObjectURL(file)
}

const removeVideo = () => {
  videoFile.value = null
  fileUrl.value = ''
  uploadProgress.value = 0
}

// 计算文件MD5
const calculateMD5 = (file) => {
  return new Promise((resolve) => {
    const chunkSize = 2 * 1024 * 1024
    const chunks = Math.ceil(file.size / chunkSize)
    const spark = new SparkMD5.ArrayBuffer()
    const reader = new FileReader()
    let currentChunk = 0
    
    reader.onload = (e) => {
      spark.append(e.target.result)
      currentChunk++
      
      if (currentChunk < chunks) {
        loadNext()
      } else {
        resolve(spark.end())
      }
    }
    
    const loadNext = () => {
      const start = currentChunk * chunkSize
      const end = Math.min(start + chunkSize, file.size)
      reader.readAsArrayBuffer(file.slice(start, end))
    }
    
    loadNext()
  })
}

// 上传视频
const uploadVideo = async (file) => {
  uploading.value = true
  statusText.value = '计算文件MD5...'
  
  try {
    // 1. 计算MD5
    const fileHash = await calculateMD5(file)
    statusText.value = '检查文件是否已存在...'
    
    // 2. 检查秒传
    try {
      const checkRes = await checkFileExistence(fileHash)
      if (checkRes.code === 200 && checkRes.data) {
        fileUrl.value = checkRes.data
        uploadProgress.value = 100
        uploadStatus.value = 'success'
        statusText.value = '秒传成功！'
        ElMessage.success('文件已存在，秒传成功！')
        return
      }
    } catch (e) {
      // 文件不存在，继续上传
    }
    
    // 3. 分片上传
    const CHUNK_SIZE = 5 * 1024 * 1024 // 5MB
    const chunks = Math.ceil(file.size / CHUNK_SIZE)
    
    statusText.value = '获取上传地址...'
    const urlsRes = await getUploadUrls(fileHash, chunks)
    if (urlsRes.code !== 200) {
      throw new Error('获取上传地址失败')
    }
    
    const urls = urlsRes.data
    statusText.value = '上传中...'
    
    // 并发上传分片
    let uploadedChunks = 0
    const uploadPromises = []
    
    for (let i = 0; i < chunks; i++) {
      const start = i * CHUNK_SIZE
      const end = Math.min(start + CHUNK_SIZE, file.size)
      const chunk = file.slice(start, end)
      
      const promise = uploadChunk(urls[i], chunk)
        .then(() => {
          uploadedChunks++
          uploadProgress.value = Math.floor((uploadedChunks / chunks) * 90)
        })
      
      uploadPromises.push(promise)
      
      // 控制并发数
      if (uploadPromises.length >= 3) {
        await Promise.race(uploadPromises)
        uploadPromises.splice(0, uploadPromises.findIndex(p => p.then(() => true)))
      }
    }
    
    await Promise.all(uploadPromises)
    
    // 4. 合并分片
    statusText.value = '合并文件...'
    const fileType = file.name.split('.').pop()
    const mergeRes = await mergeChunk(fileHash, chunks, fileType)
    if (mergeRes.code === 200) {
      fileUrl.value = mergeRes.data
      uploadProgress.value = 100
      uploadStatus.value = 'success'
      statusText.value = '上传完成！'
      ElMessage.success('视频上传成功')
    } else {
      throw new Error('合并失败')
    }
    
  } catch (e) {
    console.error(e)
    uploadStatus.value = 'exception'
    statusText.value = '上传失败'
    ElMessage.error('上传失败，请重试')
  }
}

// 获取视频时长
const getVideoDuration = (file) => {
  return new Promise((resolve) => {
    const video = document.createElement('video')
    video.preload = 'metadata'
    video.onloadedmetadata = () => {
      resolve(video.duration)
      URL.revokeObjectURL(video.src)
    }
    video.src = URL.createObjectURL(file)
  })
}

// 提交视频
const submitVideo = async () => {
  if (!canSubmit.value) return
  
  submitting.value = true
  
  try {
    const duration = await getVideoDuration(videoFile.value)
    
    const formData = new FormData()
    formData.append('fileUrl', fileUrl.value)
    formData.append('userId', userInfo.value.userId)
    formData.append('file', coverFile.value)
    formData.append('title', form.value.title)
    formData.append('type', 1) // 视频类型
    formData.append('duration', duration)
    formData.append('categoryId', form.value.categoryId)
    formData.append('tags', form.value.tags || '视频')
    formData.append('description', form.value.description || '暂无简介')
    
    const res = await submitVideoApi(formData)
    if (res.code === 200) {
      ElMessage.success('视频发布成功！')
      router.push('/profile')
    } else {
      ElMessage.error(res.message || '发布失败')
    }
  } catch (e) {
    console.error(e)
    ElMessage.error('发布失败')
  } finally {
    submitting.value = false
  }
}

const formatSize = (bytes) => {
  if (bytes < 1024) return bytes + ' B'
  if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(2) + ' KB'
  if (bytes < 1024 * 1024 * 1024) return (bytes / 1024 / 1024).toFixed(2) + ' MB'
  return (bytes / 1024 / 1024 / 1024).toFixed(2) + ' GB'
}
</script>

<style scoped>
.upload-page {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
}

.upload-area {
  text-align: center;
  padding: 60px 20px;
  border: 2px dashed #ddd;
  border-radius: 8px;
  background: #fafafa;
}

.upload-area .tip {
  margin-top: 10px;
  color: #999;
}

.video-selected {
  padding: 20px;
  background: #f5f5f5;
  border-radius: 8px;
}

.file-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.file-info .size {
  color: #999;
}

.progress-area {
  margin-top: 15px;
}

.status-text {
  margin-top: 5px;
  color: #666;
  font-size: 14px;
}

.cover-upload {
  width: 200px;
}

.cover-preview,
.cover-placeholder {
  width: 200px;
  height: 120px;
  border-radius: 8px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
}

.cover-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-preview .mask {
  position: absolute;
  inset: 0;
  background: rgba(0,0,0,0.5);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s;
}

.cover-preview:hover .mask {
  opacity: 1;
}

.cover-placeholder {
  border: 2px dashed #ddd;
  background: #fafafa;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #999;
}

.cover-placeholder .el-icon {
  font-size: 30px;
  margin-bottom: 5px;
}
</style>
