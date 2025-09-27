export const mediaPreviewUrl='https://wecarry-test-bucket.oss-cn-chengdu.aliyuncs.com/'


/**
* 显示消息提示框
* @param content 提示的标题
*/
export function toast(content) {
  uni.showToast({
    icon: 'none',
    title: content
  })
}

export function toastWithIcon(content, icon) {
  uni.showToast({
    icon: icon,
    title: content
  })
}
/**
* 显示模态弹窗
* @param content 提示的标题
*/
export function showConfirm(content) {
  return new Promise((resolve, reject) => {
    uni.showModal({
      title: '提示',
      content: content,
      cancelText: '取消',
      confirmText: '确定',
      success: function(res) {
        resolve(res)
      }
    })
  })
}

/**
* 参数处理
* @param params 参数
*/
export function tansParams(params) {
  let result = ''
  for (const propName of Object.keys(params)) {
    const value = params[propName]
    var part = encodeURIComponent(propName) + "="
    if (value !== null && typeof (value) !== "undefined") {
      if (typeof value === 'object') {
        for (const key of Object.keys(value)) {
          if (value[key] !== null && value[key] !== "" && typeof (value[key]) !== 'undefined') {
            let params = propName + '[' + key + ']'
            var subPart = encodeURIComponent(params) + "="
            result += subPart + encodeURIComponent(value[key]) + "&"
          }
        }
      } else {
        result += part + encodeURIComponent(value) + "&"
      }
    }
  }
  return result
}

/**
 * 展示性别
 * @param {Object} sex
 */
export function displaySex(sex){
	if(sex=='0'){
		return '男';
	}
	else if(sex=='1'){
		return '女';
	}
	else{
		return '未知';
	}
	
}

/**
 * 计算年龄，小于三岁时，展示为小数点岁，例如一岁六个月等于1.5岁，大于三岁保留整数
 * @param {String|Date} birthDate 出出日期
 * @returns {Number} 年龄，小于3岁返回小数，大于等于3岁返回整数
 */
/**
 * 计算年龄，小于三岁时，展示为小数点岁，例如一岁六个月等于1.5岁，大于三岁保留整数
 * @param {String|Date} birthDate 出生日期
 * @returns {Number} 年龄，小于3岁返回小数，大于等于3岁返回整数
 */
export function calculateAge(birthDate) {
    // 参数验证
    if (!birthDate) {
        console.warn('calculateAge: birthDate is required');
        return 0;
    }
    
    const today = new Date();
    const birth = new Date(birthDate);
    
    // 验证日期有效性
    if (isNaN(birth.getTime())) {
        console.warn('calculateAge: invalid birthDate format');
        return 0;
    }
    
    // 检查出生日期不能晚于今天
    if (birth > today) {
        console.warn('calculateAge: birthDate cannot be later than today');
        return 0;
    }
    
    // 计算精确的年龄差（毫秒）
    const diffTime = Math.abs(today - birth);
    const diffDays = Math.floor(diffTime / (1000 * 60 * 60 * 24));
    
    // 如果小于1岁（365天）
    if (diffDays < 365) {
        // 直接计算年份小数
        const ageInYears = diffDays / 365;
        // 保留一位小数
        return Math.round(ageInYears * 10) / 10;
    }
    
    // 计算年、月、日差值（用于1岁以上的计算）
    let years = today.getFullYear() - birth.getFullYear();
    let months = today.getMonth() - birth.getMonth();
    let days = today.getDate() - birth.getDate();
    
    // 调整月份和年份
    if (days < 0) {
        months--;
        // 获取上个月的天数
        const lastMonth = new Date(today.getFullYear(), today.getMonth(), 0);
        days += lastMonth.getDate();
    }
    
    if (months < 0) {
        years--;
        months += 12;
    }
    
    // 计算总月数
    const totalMonths = years * 12 + months;
    
    // 小于3岁（36个月）时，返回小数年龄
    if (totalMonths < 36) {
        // 使用总月数加上天数占比来计算更准确的小数年龄
        const totalDays = totalMonths * 30 + days; // 近似计算总天数
        const ageInYears = totalDays / 365;
        // 保留一位小数
        return Math.round(ageInYears * 10) / 10;
    }
    
    // 大于等于3岁时，返回整数年龄
    return years;
}
/**
 * 格式化显示日期
 * @param {Object} dateString
 */
export function formatHumanDate(dateString) {
    formatHumanDatetime(dateString,false)
}

/**
 * 格式化显示日期
 * @param {Object} dateString
 */
export function formatHumanDatetime(dateString,includeTime) {
    const date = new Date(dateString);
    const now = new Date();
    
    // 检查是否是无效日期
    if (isNaN(date.getTime())) {
        return '';
    }
    
    // 计算时间差（毫秒）
    const diffTime = now - date;
    const diffDays = Math.floor(diffTime / (1000 * 60 * 60 * 24));
    
    // 格式化时间部分（HH:mm）
    const hours = date.getHours().toString().padStart(2, '0');
    const minutes = date.getMinutes().toString().padStart(2, '0');
    const timeStr = `${hours}:${minutes}`;
    
    // 判断并返回相应格式
    if (diffDays === 0) {
        // 今天
        return `今天 ${timeStr}`;
    } else if (diffDays === 1) {
        // 昨天
        return `昨天 ${timeStr}`;
    } else {
        // 其他日期显示年月日
        const year = date.getFullYear();
        const month = (date.getMonth() + 1).toString().padStart(2, '0');
        const day = date.getDate().toString().padStart(2, '0');
        return includeTime? `${year}-${month}-${day} ${timeStr}`:`${year}-${month}-${day}`;
    }
}

// 日期格式化
export function parseTime(time, pattern) {
  if (arguments.length === 0 || !time) {
    return null
  }
  const format = pattern || '{y}-{m}-{d} {h}:{i}:{s}'
  let date
  if (typeof time === 'object') {
    date = time
  } else {
    if ((typeof time === 'string') && (/^[0-9]+$/.test(time))) {
      time = parseInt(time)
    } else if (typeof time === 'string') {
      time = time.replace(new RegExp(/-/gm), '/').replace('T', ' ').replace(new RegExp(/\.[\d]{3}/gm), '');
    }
    if ((typeof time === 'number') && (time.toString().length === 10)) {
      time = time * 1000
    }
    date = new Date(time)
  }
  const formatObj = {
    y: date.getFullYear(),
    m: date.getMonth() + 1,
    d: date.getDate(),
    h: date.getHours(),
    i: date.getMinutes(),
    s: date.getSeconds(),
    a: date.getDay()
  }
  const time_str = format.replace(/{(y|m|d|h|i|s|a)+}/g, (result, key) => {
    let value = formatObj[key]
    // Note: getDay() returns 0 on Sunday
    if (key === 'a') { return ['日', '一', '二', '三', '四', '五', '六'][value] }
    if (result.length > 0 && value < 10) {
      value = '0' + value
    }
    return value || 0
  })
  return time_str
}
