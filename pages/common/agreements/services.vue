<template>
  <view class="container">
    <!-- 协议内容 -->
    <scroll-view 
      class="agreement-content" 
      scroll-y="true"
    >
      <!-- 标题区域（非固定） -->
      <view class="header">
        <view class="title">用户服务协议</view>
      </view>
      
      <view class="section">
        <view class="section-title">服务条款确认与接纳</view>
        <view class="section-content">欢迎使用我们的服务！
		怀慈医录 拥有产品及相关软件的所有权和运作权，享有对其产品上的一切活动的监督、提示、检查、纠正及处罚等权利。用户通过注册登录程序阅读本服务条款，首次点击"登录"按钮完成注册，即表示用户与 怀慈医录 已达成协议，自愿接受本服务条款的所有内容。如果用户不同意服务条款的条件，则不能获得使用 怀慈医录 服务以及注册成为 怀慈医录 用户的权利。
		</view>
      </view>
      
      <view class="section">
        <view class="section-title">服务内容</view>
        <view class="section-content">我们为您提供包括但不限于信息展示、交易处理、客户服务等功能。服务的具体内容由我们根据实际情况提供，我们保留变更、中断或终止部分服务的权利。</view>
      </view>
      
      <view class="section">
        <view class="section-title">用户注册</view>
        <view class="section-content">您确认，在您完成注册程序时，您应当是具备完全民事权利能力和完全民事行为能力的自然人、法人或其他组织。</view>
        <view class="highlight">
          <view class="important">重要提示：您有义务提供真实、准确、完整和反映当前情况的资料。如资料有任何变动，必须及时更新。</view>
        </view>
      </view>      
      
      <view class="section">
        <view class="section-title">使用规则</view>
        <view class="section-content">您同意遵守中华人民共和国相关法律法规，不得利用本服务从事违法违规活动，包括但不限于：</view>
        <view class="section-content">1. 发布、传播违法和不良信息；</view>
        <view class="section-content">2. 侵犯他人知识产权或其他合法权益；</view>
		<view class="section-content">3. 用户须对在 怀慈医录 的注册信息的真实性、合法性、有效性承担全部责任，用户不得冒充他人；不得利用他人的名义发布任何信息；不得恶意使用注册帐户导致其他用户误认；否则 RuoYi 有权立即停止提供服务，收回其账号并由用户独自承担由此而产生的一切法律责任；</view>
        <view class="section-content">4. 进行任何可能对互联网正常运转造成不利影响的行为；</view>
		<view class="section-content">5. 用户不得使用 怀慈医录 服务发送或传播敏感信息和违反国家法律制度的信息，包括但不限于下列信息:
		反对宪法所确定的基本原则的；
		危害国家安全，泄露国家秘密，颠覆国家政权，破坏国家统一的；
		损害国家荣誉和利益的；
		煽动民族仇恨、民族歧视，破坏民族团结的；
		破坏国家宗教政策，宣扬邪教和封建迷信的；
		散布谣言，扰乱社会秩序，破坏社会稳定的；
		散布淫秽、色情、赌博、暴力、凶杀、恐怖或者教唆犯罪的；
		侮辱或者诽谤他人，侵害他人合法权益的；
		含有法律、行政法规禁止的其他内容的。</view>
      </view>
      
	  <view class="section">
	    <view class="section-title">隐私保护</view>
	    <view class="section-content">怀慈医录 非常重视对用户隐私权的保护，承诺不会在未获得用户许可的情况下擅自将用户的个人资料信息出租或出售给任何第三方，但以下情况除外:</view>
	  		 <view class="section-content">1. 您同意让第三方共享资料；</view>
	  		 <view class="section-content">2. 您同意公开你的个人资料，享受为您提供的产品和服务；</view>
	  		 <view class="section-content">3. 本站需要听从法庭传票、法律命令或遵循法律程序；</view>
	  		 <view class="section-content">4. 本站发现您违反了本站服务条款或本站其它使用规定。</view>
	  </view>
	  
      <view class="section">
        <view class="section-title">免责声明</view>
        <view class="section-content">您理解并同意，因网络环境特殊性，我们不担保服务不会中断，对服务的及时性、安全性、准确性也都不作担保。</view>
        <view class="highlight">
          <view class="important">重要提示：因不可抗力、计算机病毒或黑客攻击等造成的服务中断或不能满足用户要求而造成的损失，我们不承担任何责任。</view>
        </view>
      </view>
      
      <view class="section">
        <view class="section-title">协议修改</view>
        <view class="section-content">我们有权随时修改本协议的任何条款。一旦本协议的内容发生变动，我们将通过适当方式向用户提示修改内容。</view>
      </view>
      
      <view class="section">
        <view class="section-title">法律管辖</view>
        <view class="section-content">本协议的订立、执行和解释及争议的解决均应适用中华人民共和国法律。</view>
      </view>
      
      <view class="section">
        <view class="section-title">其他规定</view>
        <view class="section-content">如本协议中的任何条款因任何原因被认定为无效或不可执行，则该条款应被撤销，但其余条款仍具有法律效力。</view>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
// 纯展示页面，无需交互逻辑
</script>

<style lang="scss" scoped>
.container {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #f5f7fa;
}

/* 标题区域 */
.header {
  padding: 20px 15px;
  background: #fff;
  border-bottom: 1px solid #eee;
}

.title {
  font-size: 22px;
  font-weight: bold;
  text-align: center;
  color: #333;
}

/* 协议内容区域 */
.agreement-content {
  flex: 1;
  padding: 15px;
  background: #fff;
}

.section {
  margin-bottom: 25px;
  padding: 15px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 12px;
  color: #1a1a1a;
  position: relative;
  padding-left: 12px;
}

.section-title::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 4px;
  height: 16px;
  background: #2979ff;
  border-radius: 2px;
}

.section-content {
  font-size: 15px;
  color: #555;
  line-height: 1.6;
}

.highlight {
  background: #f0f7ff;
  padding: 12px;
  border-radius: 8px;
  margin: 15px 0;
  border-left: 3px solid #2979ff;
}

.important {
  color: #ff5252;
  font-weight: 500;
}
</style>
