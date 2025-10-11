<template>
  <view class="container">
    <!-- 顶部导航栏 -->
    <!-- <view class="nav-bar">
      <view class="back-btn" @click="goBack">
        <view class="back-icon"></view>
      </view>
      <view class="title">用户隐私协议</view>
    </view> -->
    
    <!-- 协议内容 -->
    <scroll-view class="agreement-content" scroll-y="true">
      <h2>用户隐私协议</h2>
      
      <p>欢迎使用我们的服务！我们深知个人信息对您的重要性，并会尽全力保护您的个人信息安全可靠。我们致力于维持您对我们的信任，恪守以下原则，保护您的个人信息：权责一致原则、目的明确原则、选择同意原则、最少够用原则、确保安全原则、主体参与原则、公开透明原则等。同时，我们承诺，我们将按业界成熟的安全标准，采取相应的安全保护措施来保护您的个人信息。</p>
      
      <h3>一、我们如何收集和使用您的个人信息</h3>
      <p>个人信息是指以电子或者其他方式记录的能够单独或者与其他信息结合识别特定自然人身份或者反映特定自然人活动情况的各种信息。</p>
      <p>我们仅会出于本政策所述的以下目的，收集和使用您的个人信息：</p>
      <p>1. <span class="highlight">账号注册</span>：当您注册账号时，我们可能会收集您的手机号码，用于创建账号和登录验证。</p>
      <p>2. <span class="highlight">服务功能</span>：在您使用服务过程中，为向您提供更便捷的服务，我们可能会收集您的设备信息、位置信息、日志信息等。</p>
      <p>3. <span class="highlight">安全保障</span>：为提高您使用我们服务的安全性，保护您或其他用户的人身财产安全免遭侵害，我们会收集必要的设备信息、日志信息等。</p>
      
      <h3>二、我们如何使用Cookie和同类技术</h3>
      <p>为使您获得更轻松的访问体验，您使用我们的服务时，我们可能会通过小型数据文件识别您的身份，这么做可帮您省去重复输入注册信息的步骤。您有权接受或拒绝Cookie，如果浏览器自动接收Cookie，您可以根据自己的需要修改浏览器的设置以拒绝Cookie。</p>
      
      <h3>三、我们如何共享、转让、公开披露您的个人信息</h3>
      <p>1. <span class="important">共享</span>：我们不会与任何公司、组织和个人共享您的个人信息，但以下情况除外：</p>
      <p>（1）在获取明确同意的情况下共享；</p>
      <p>（2）根据法律法规规定，或按政府主管部门的强制性要求；</p>
      <p>（3）与授权合作伙伴共享：仅为实现本隐私政策中声明的目的，我们的某些服务将由授权合作伙伴提供。</p>
      <p>2. <span class="important">转让</span>：我们不会将您的个人信息转让给任何公司、组织和个人，但以下情况除外：</p>
      <p>（1）在获取明确同意的情况下转让；</p>
      <p>（2）在涉及合并、收购或破产清算时，如涉及到个人信息转让，我们会要求新的持有您个人信息的公司、组织继续受此隐私政策的约束。</p>
      <p>3. <span class="important">公开披露</span>：我们仅会在以下情况下，公开披露您的个人信息：</p>
      <p>（1）获得您明确同意后；</p>
      <p>（2）基于法律的披露：在法律、法律程序、诉讼或政府主管部门强制性要求的情况下。</p>
      
      <h3>四、我们如何保护您的个人信息</h3>
      <p>1. 我们已使用符合业界标准的安全防护措施保护您提供的个人信息，防止数据遭到未经授权访问、公开披露、使用、修改、损坏或丢失。</p>
      <p>2. 我们会采取一切合理可行的措施，确保未收集无关的个人信息。</p>
      <p>3. 互联网并非绝对安全的环境，我们强烈建议您不要使用非我们推荐的通信方式发送个人信息。</p>
      
      <h3>五、您的权利</h3>
      <p>按照中国相关的法律、法规、标准，以及其他国家、地区的通行做法，我们保障您对自己的个人信息行使以下权利：</p>
      <p>1. <span class="highlight">访问您的个人信息</span>：您有权访问您的个人信息，法律法规规定的例外情况除外。</p>
      <p>2. <span class="highlight">更正您的个人信息</span>：当您发现我们处理的关于您的个人信息有错误时，您有权要求我们做出更正。</p>
      <p>3. <span class="highlight">删除您的个人信息</span>：在以下情形中，您可以向我们提出删除个人信息的请求。</p>
      <p>4. <span class="highlight">改变您授权同意的范围</span>：每个业务功能需要一些基本的个人信息才能得以完成。对于额外收集的个人信息的收集和使用，您可以随时给予或收回您的授权同意。</p>
      
      <h3>六、本政策如何更新</h3>
      <p>我们的隐私政策可能变更。未经您明确同意，我们不会削减您按照本隐私政策所应享有的权利。我们会在本页面上发布对本政策所做的任何变更。</p>
      <p>对于重大变更，我们还会提供更为显著的通知（包括我们会通过公示的方式进行通知甚至向您提供弹窗提示）。</p>
      
      <h3>七、如何联系我们</h3>
      <p>如果您对本隐私政策有任何疑问、意见或建议，可以通过以下方式与我们联系：</p>
      <p>邮箱：mym1227@sina.com</p>
    </scroll-view>
  </view>
</template>

<script setup>
// 返回上一页
const goBack = () => {
  uni.navigateBack()
}
</script>

<style lang="scss" scoped>
.container {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background-color: #f8f9fa;
}

/* 顶部导航栏 */
.nav-bar {
  height: 44px;
  background-color: #fff;
  display: flex;
  align-items: center;
  padding: 0 16px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05);
  position: relative;
  z-index: 10;
}

.back-btn {
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 12px;
}

.back-icon {
  width: 18px;
  height: 18px;
  border-left: 2px solid #333;
  border-bottom: 2px solid #333;
  transform: rotate(45deg);
}

.title {
  font-size: 17px;
  font-weight: 600;
  color: #333;
  flex: 1;
  text-align: center;
}

/* 协议内容区域 */
.agreement-content {
  flex: 1;
  padding: 20px 16px;
  background-color: #fff;
  line-height: 1.6;
  font-size: 15px;
  color: #333;
}

.agreement-content h2 {
  font-size: 18px;
  margin: 24px 0 12px;
  color: #1a1a1a;
  font-weight: 600;
  text-align: center;
}

.agreement-content h3 {
  font-size: 16px;
  margin: 20px 0 10px;
  color: #1a1a1a;
  font-weight: 600;
}

.agreement-content p {
  margin-bottom: 12px;
  text-align: justify;
}

.highlight {
  background-color: #fff8e1;
  padding: 2px 4px;
  border-radius: 2px;
  font-weight: 500;
}

.important {
  color: #e53935;
  font-weight: 500;
}

/* 适配安全区域 */
.safe-area-bottom {
  padding-bottom: constant(safe-area-inset-bottom);
  padding-bottom: env(safe-area-inset-bottom);
}
</style>
