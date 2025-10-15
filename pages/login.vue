<template>
  <view class="normal-login-container">
    <view class="logo-content align-center justify-center flex ly-flex-col">
      <image style="width: 160rpx;height: 160rpx;border-radius: 50%;" :src="globalConfig.appInfo.logo" mode="scaleToFill">
      </image>
      <text class="title">怀慈医录</text>
	  <text class="app-description">随时随地记录，让中医病案管理更简单</text>
    </view>
    <view class="login-form-content">
      <view class="input-item flex align-center">
        <view class="iconfont icon-user icon"></view>
        <input v-model="loginForm.username" class="input" type="text" placeholder="请输入账号" maxlength="30" />
      </view>
      <view class="input-item flex align-center">
        <view class="iconfont icon-password icon"></view>
        <input v-model="loginForm.password" type="password" class="input" placeholder="请输入密码" maxlength="20" />
      </view>
	  <!-- <view class="xieyi text-center">
		<checkbox-group @change="checkboxChange">
		    <checkbox value="agree" />
			<text class="text-grey1">已阅读并同意</text>
			<text @click="handleUserAgrement" class="text-blue">《用户协议》</text>
			<text @click="handlePrivacy" class="text-blue">《隐私协议》</text>
		</checkbox-group>
	  </view> -->
	  <view class="action-btn">
	    <button @click="handleLogin" class="login-btn cu-btn block bg-blue lg round">登录</button>
		<button @click="handleWxLogin" class="login-btn cu-btn block bg-white lg round">微信登录</button>
	  </view>
      
    </view>
     
  </view>
</template>

<script setup>
  import { ref, getCurrentInstance } from "vue"
  import { onLoad } from  "@dcloudio/uni-app"
  import { getToken } from '@/utils/auth'
  import { getCodeImg } from '@/api/login'
  import { useConfigStore, useUserStore } from '@/store'

  const { proxy } = getCurrentInstance()
  const globalConfig = useConfigStore().config
  // 协议同意开关
  const agreement = ref(true);
  const agreementsOps=[{"value": 'agree',"text": ""}];
  // 用户注册开关
  const register = ref(false)
  const loginForm = ref({
    username: "",
    password: ""
  })

  // 用户注册
  function handleUserRegister() {
    proxy.$tab.redirectTo(`/pages/register`)
  }

  // 隐私协议
  function handlePrivacy() {
    // let site = globalConfig.appInfo.agreements[0]
    // proxy.$tab.navigateTo(`/pages/common/webview/index?title=${site.title}&url=${site.url}`)
	proxy.$tab.navigateTo(`/pages/common/agreements/privacy`)
  }

  // 用户协议
  function handleUserAgrement() {
    // let site = globalConfig.appInfo.agreements[1]
    // proxy.$tab.navigateTo(`/pages/common/webview/index?title=${site.title}&url=${site.url}`)
	proxy.$tab.navigateTo(`/pages/common/agreements/services`)
  }

//agree 
  function checkboxChange(e) {
      // e.detail.value 是一个数组，包含所有选中的值
      agreement.value = e.detail.value.includes('agree');
	}

  // 登录方法
  async function handleLogin() {
	  if(!agreement.value){
	  	  proxy.$modal.msgError("请勾选同意协议");
	  	  return;
	  }
	  
    if (loginForm.value.username === "") {
      proxy.$modal.msgError("请输入账号")
    } else if (loginForm.value.password === "") {
      proxy.$modal.msgError("请输入密码")
    }  else {
      //proxy.$modal.loading("登录中，请耐心等待...")
      pwdLogin()
    }
  }

  // 密码登录
  async function pwdLogin() {
    useUserStore().login(loginForm.value).then((res) => {
      proxy.$modal.closeLoading()
      loginSuccess()
    }).catch(() => {

    })
  }
  // handleWxLogin
async function handleWxLogin() {
  // #ifdef MP-WEIXIN
  // uni.showLoading({
  // 	title:'登录中...'
  // })
  
  if(!agreement.value){
	  proxy.$modal.msgError("请勾选同意协议");
	  return;
  }
  
  proxy.$modal.loading("登录中...")
  uni.login({
    provider: 'weixin',
    success: async (loginRes) => {
      // 获取用户信息
      uni.getUserInfo({
        // desc: '用于完善会员资料',
        success: async (userRes) => {
          const userInfo = {
            code: loginRes.code,
            nickname: userRes.userInfo.nickName,
            avatar: userRes.userInfo.avatarUrl
          }
          // console.log('用户信息', userInfo)
          // 调用后端登录接口
          await wxLogin(userInfo)
        },
        fail: (err) => {
          console.error('获取用户信息失败', err)
		  proxy.$modal.closeLoading()
          proxy.$modal.msgError("获取用户信息失败")
        }
      })
    },
    fail: (err) => {
      console.error('微信登录失败', err)
	   proxy.$modal.closeLoading()
      proxy.$modal.msgError("微信登录失败")
    }
  })
  // #endif
  
  // 非微信小程序环境提示
  // #ifndef MP-WEIXIN
  proxy.$modal.msgError("请在微信小程序中使用微信登录")
  // #endif
}
// 微信登录
async function wxLogin(userInfo) {
  // 假设你有一个 wxLogin API 函数
  try {
    const res = await useUserStore().wxLogin(userInfo)
    proxy.$modal.closeLoading()
    loginSuccess(res)
  } catch (error) {
    console.error('微信登录失败', error)
    proxy.$modal.closeLoading()
    proxy.$modal.msgError(error.message || "微信登录失败")
  }
}
  // 登录成功后，处理函数
  function loginSuccess(result) {
    // 设置用户信息
    useUserStore().getInfo().then(res => {
      proxy.$tab.reLaunch('/pages/index')
    })
  }

  onLoad(() => { 
    if (getToken()) {
      proxy.$tab.reLaunch('/pages/index')
    }
  })

</script>

<style lang="scss" scoped>
  page {
    background-color: #ffffff;
  }

  .normal-login-container {
    width: 100%;

    .logo-content {
      width: 100%;
      font-size: 21px;
      text-align: center;
      padding-top: 15%;

      image {
        border-radius: 4px;
      }

      .title {
		margin-top: 24rpx;
		font-size: 36rpx;
      }
	  .app-description{
		margin-top: 24rpx;
		font-size: 28rpx;
		color: #777777;
	  }
    }

    .login-form-content {
      text-align: center;
      margin: 20px auto;
      margin-top: 15%;
      width: 80%;

      .input-item {
        margin: 20px auto;
        background-color: #f5f6f7;
        height: 45px;
        border-radius: 20px;

        .icon {
          font-size: 38rpx;
          margin-left: 10px;
          color: #999;
        }

        .input {
          width: 100%;
          font-size: 14px;
          line-height: 20px;
          text-align: left;
          padding-left: 15px;
        }

      }

      .login-btn {
        margin-top: 20px;
        height: 45px;
      }
      
      .reg {
        margin-top: 15px;
      }
      
      .xieyi {
        color: #333;
        margin-top: 20px;
      }
      
      .login-code {
        height: 38px;
        float: right;
      
        .login-code-img {
          height: 38px;
          position: absolute;
          margin-left: 10px;
          width: 200rpx;
        }
      }
    }
  }
</style>
