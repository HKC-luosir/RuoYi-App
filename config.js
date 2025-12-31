// 应用全局配置
export default {
	//本地环境
  // baseUrl: 'http://127.0.0.1:8000',
  //线上测试
  // baseUrl: 'http://8.156.79.168:8000',
  //正式环境
  baseUrl: 'https://huaici.wecarry.cn',
  // 应用信息
  appInfo: {
    // 应用名称
    name: "怀慈医录",
    // 应用版本
    version: "1.2.0",
    // 应用logo
    logo: "/static/images/logo.png",
    // 官方网站
    site_url: "http://ruoyi.vip",
    // 政策协议
    agreements: [{
        title: "隐私政策",
        url: "https://ruoyi.vip/protocol.html"
      },
      {
        title: "用户服务协议",
        url: "https://ruoyi.vip/protocol.html"
      }
    ]
  }
}
