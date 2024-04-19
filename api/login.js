import request from '@/utils/request'
import { isEmail } from '@/utils/common'

// 登录方法
export function login(username, password, code, uuid) {
  const data = {
    password,
    code,
    uuid
  }
  if (isEmail(username)) {
    data.email = username
  } else {
    data.phonenumber = username
  }
  return request({
    'url': '/tai-auth/login',
    headers: {
      isToken: false
    },
    'method': 'post',
    'data': data
  })
}

// 注册方法
export function register(data) {
  return request({
    url: '/register',
    headers: {
      isToken: false
    },
    method: 'post',
    data: data
  })
}

// 获取用户详细信息
export function getInfo() {
  return request({
    'url': '/apartment/member/getInfo',
    'method': 'get'
  })
}

// 退出方法
export function logout() {
  return request({
    'url': '/logout',
    'method': 'post'
  })
}

// 获取验证码
export function getCodeImg() {
  return request({
    'url': '/code',
    headers: {
      isToken: false
    },
    method: 'get',
    timeout: 20000
  })
}
