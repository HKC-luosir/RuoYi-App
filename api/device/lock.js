import request from '@/utils/request'
import { AES_Decrypt } from "../../utils/crypto.js"

const CLIENT_ID = "7946f0d923934a61baefb3303de4d132";
const CLIENT_SECRET = "56d9721abbc3d22a58452c24131a5554";

// 用户登录
export function updateUserPwd(params) {
  const data = {
    "client_id": CLIENT_ID,
    "client_secret": CLIENT_SECRET,
    "grant_type": "password",
    "redirect_uri": "http://www.sciener.cn",
	...params
  }
  return request({
    url: '/oauth2/token',
    method: 'POST',
    params: data
  })
}