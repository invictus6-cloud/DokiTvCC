import request from './request'

// 获取视频列表
export const getVideoList = (current = 1, pageSize = 12) => 
  request.get('/video/list', { params: { current, pageSize } })

// 获取视频详情
export const getVideoDetail = (videoId, userId) => 
  request.post('/video/detail', { videoId, userId })

// 获取分类列表
export const getCategoryList = () => request.get('/category')

// 获取分类下的视频
export const getCategoryVideos = (categoryId) => 
  request.get('/category/list', { params: { categoryId } })

// 搜索视频
export const searchVideo = (keyword) => 
  request.get('/search/video', { params: { searchText: keyword } })

// 搜索用户
export const searchUser = (keyword) => 
  request.get('/search/user', { params: { searchText: keyword } })

// 点赞视频
export const likeVideo = (videoId, userId) => 
  request.post('/video/like', { videoId, userId })

// 取消点赞
export const cancelLikeVideo = (videoId, userId, likeId) => 
  request.post('/video/cancel/like', { videoId, oderId: likeId, userId })

// 投币
export const coinVideo = (videoId, userId) => 
  request.post('/video/coin', { videoId, userId })

// 收藏视频
export const favoriteVideo = (videoId, userId) => 
  request.post('/video/favorite', { videoId, userId })

// 取消收藏
export const cancelFavoriteVideo = (videoId, userId, favoriteId) => 
  request.post('/video/cancel/favorite', { videoId, oderId: favoriteId, userId })

// 一键三连
export const tripleAction = (videoId, userId) => 
  request.post('/video/triple/action', { videoId, userId })

// 获取评论列表
export const getCommentList = (videoId) => 
  request.get('/video/comment/list', { params: { videoId } })

// 创建评论
export const createComment = (videoId, userId, content, parentCommentId = null) => 
  request.post('/video/create/comment', { videoId, userId, content, parentCommentId })

// 删除评论
export const deleteComment = (videoId, userId, commentId) => 
  request.post('/video/delete/comment', { videoId, userId, oderId: commentId })

// 获取用户提交的视频列表
export const getSubmitVideoList = (userId) => 
  request.get('/video/submit/list', { params: { userId } })

// 获取用户收藏的视频
export const getFavoriteVideoList = (userId) => 
  request.get('/video/favorite/list', { params: { userId } })

// 获取用户点赞的视频
export const getLikeVideoList = (userId) => 
  request.get('/video/like/list', { params: { userId } })

// 获取用户投币的视频
export const getCoinVideoList = (userId) => 
  request.get('/video/coin/list', { params: { userId } })

// 提交视频
export const submitVideo = (formData) => 
  request.post('/video/submit', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
