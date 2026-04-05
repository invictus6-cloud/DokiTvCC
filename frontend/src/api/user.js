import request from './request'

// 登录
export const login = (data) => request.post('/user/loginPassword', {
  account: data.email,
  password: data.password
})

// 注册
export const register = (data) => request.post('/user/register', {
  account: data.email,
  password: data.password,
  code: data.code,
  nickname: data.nickname
})

// 发送验证码
export const sendCode = (account) => request.get('/user/sendVerificationCode', { params: { account } })

// 获取用户信息
export const getUserInfo = (userId, creatorId) => 
  request.post('/user/info', { userId, creatorId })

// 关注用户
export const followUser = (userId, followUserId) => 
  request.post('/user/follow', { userId, followUserId })

// 取消关注
export const cancelFollow = (userId, followUserId) => 
  request.post('/user/chanel/follow', { userId, followUserId })

// 获取关注列表
export const getFollowingList = (userId) => 
  request.get('/user/following/list', { params: { userId } })

// 获取粉丝列表
export const getFollowersList = (userId) => 
  request.get('/user/followers/list', { params: { userId } })
