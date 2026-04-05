import request from './request'
import axios from 'axios'

// 检查文件是否已存在（秒传）
export const checkFileExistence = (fileHash) => 
  request.get('/file/check', { params: { fileHash } })

// 获取分片上传URL
export const getUploadUrls = (fileHash, chunkCount) => 
  request.post('/file/get/upload/urls', { fileHash, chunkCount })

// 获取上传进度（已上传的分片）
export const getUploadProgress = (fileHash) => 
  request.get('/file/get/upload/progress', { params: { fileHash } })

// 合并分片
export const mergeChunk = (fileHash, chunkCount, fileType) => 
  request.post('/file/merge/chunk', { fileHash, chunkCount, fileType })

// 上传单个分片到MinIO预签名URL
export const uploadChunk = (url, chunk, onProgress) => {
  return axios.put(url, chunk, {
    headers: { 'Content-Type': 'application/octet-stream' },
    onUploadProgress: onProgress
  })
}
