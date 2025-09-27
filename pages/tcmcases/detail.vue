<template>
    <view class="container">
        <!-- uni-forms表单 -->
        <uni-forms ref="form" :model="tcmCase" :rules="rules" label-width="120" label-position="top" :disabled="true" >
            <view class="form-container ly-flex ly-flex-col ly-overflow-y-hidden">
                <!-- 就诊人 -->
                <view class="patient-select" v-if="tcmCase.patientId" @click="openSelectPatient">
                    <view class="patient-info">
                        <text class="patient-name">{{ tcmCase.patientName }}</text>
                        <text class="patient-detail">{{ tcmCase.sex === 0 ? '男' : '女' }} | {{ age }}</text>
                    </view>
                    <view class="patient-history">
                        <text>既往史：{{ tcmCase.pastHistory ||'无'}}</text>
                    </view>
                </view>
                <view class="ly-flex ly-justify-between ly-items-center time-select">
                    <!-- 切换外添加一个容器，用于点击事件 -->
                    <view @click="next(false)" class="next-icon">
                        <uni-icons type="left" size="16" ></uni-icons>
                    </view>
                    <view>{{ tcmCase.createTime }}</view>
                    <view @click="next(true)" class="next-icon">
                        <uni-icons type="right" size="16" ></uni-icons>  
                    </view>
                </view>
                <scroll-view class="form-container-content ly-flex-1 ly-overflow-y-hidden" scroll-y>
                    <!-- 主诉 -->
                    <uni-forms-item label="主诉" name="chiefComplaint">
                        <view class="form-text">{{ tcmCase.chiefComplaint || '无' }}</view>
                    </uni-forms-item>

                    <!-- 望闻切诊 -->
                    <uni-forms-item label="望闻切诊" name="threeChecks">
                        <view class="form-text">{{ tcmCase.threeChecks || '无' }}</view>
                    </uni-forms-item>
                    <!-- 附件 -->
                    <uni-forms-item label="附件" name="threeChecks">
                        <view class="attachment-list ly-flex ly-flex-wrap" v-if="tcmCase.attachment && tcmCase.attachment.length > 0">
                            <image v-for="(item, index) in tcmCase.attachment" :key="index"
                                @click="preview(item, tcmCase.attachment)" mode="aspectFit" :src='getPicUrl(item)'>
                            </image>
                        </view>
                        <view v-else>
                            <view class="form-text">无</view>
                        </view>
                    </uni-forms-item>
                    <!-- 诊断 -->
                    <uni-forms-item label="诊断" name="what" required>
                        <view class="form-text">{{ tcmCase.what || '无' }}</view>
                    </uni-forms-item>

                    <!-- 辨证 -->
                    <uni-forms-item label="辨证" name="why">
                        <view class="form-text">{{ tcmCase.why || '无' }}</view>
                    </uni-forms-item>

                    <!-- 论治 -->
                    <uni-forms-item label="论治" name="how">
                        <view class="form-text">{{ tcmCase.how || '无' }}</view>
                    </uni-forms-item>

                    <!-- 处方 -->
                    <uni-forms-item label="处方" name="materials" required>
                        <template #label>
                            <view class="label ly-flex ly-items-center">
                                <view class=" ly-flex ly-items-center ly-justify-between ly-flex-1">
                                    <view><text class="is-required">*</text>处方</view>
                                    <view class="ly-flex ly-items-center">
                                    </view>
                                </view>
                            </view>
                        </template>
                        <view class="prescription-area">
                            <view class="prescription-text" v-if="tcmCase.dataType != 'IMAGE'">
                                {{ tcmCase.materials || '请选择处方' }}</view>
                            <image @click="preview(tcmCase.materials)" mode="aspectFit"
                                v-if="tcmCase.materials && tcmCase.dataType == 'IMAGE'"
                                :src='getPicUrl(tcmCase.materials)'>
                            </image>
                            <view v-if="tcmCase.materials && tcmCase.dataType === 'WRITE'" class="extra">
                                <text>共{{ tcmCase.medicines }}剂</text>
                                <text>一剂{{ tcmCase.takeTimes }}天</text>
                                <text>{{ tcmCase.whenTake }}服用</text>
                            </view>
                            <view v-if="tcmCase.extra && tcmCase.dataType === 'WRITE'" class="extra">附注：{{ tcmCase.extra
                                }}</view>
                        </view>

                    </uni-forms-item>

                    <!-- 备注 -->
                    <uni-forms-item label="备注" name="remark">
                        <view class="form-text">{{ tcmCase.remark || '无' }}</view>

                    </uni-forms-item>
                </scroll-view>
            </view>
        </uni-forms>
    </view>
</template>
<script setup>
import {
    ossUpload
} from '@/js_sdk/jason-alioss-upload/oss.js'
import {
    ref,
    computed,
    getCurrentInstance
} from 'vue';
import {
    onReady,
    onLoad
} from '@dcloudio/uni-app';
import {
    parseTime,
    calculateAge
} from '@/utils/common.js';
import {
    addCase,
    updateCase,
    getCaseDetail,
    getCaseNextDetail
} from '@/api/tcm/case.js';
import SelectPatient from '@/pages/patients/select.vue';
import Prescript from '@/pages/tcmcases/prescript.vue';
import {
    mediaPreviewUrl
} from '@/utils/common'
const {
    proxy
} = getCurrentInstance();
// 创建ref对象，初始值为null
const popupRef = ref(null);
const readType = ref(0)

const tcmCase = ref({
    dataType: "WRITE",
    patientId: '',
    patientName: "",
    sex: "",
    birth: '',
    age: Number,
    phonenumber: "",
    address: "",
    pastHistory: "",
    chiefComplaint: "",
    threeChecks: "",
    what: "",
    why: "",
    how: "",
    materials: "",
    attachment: [],
    medicines: "",
    takeTimes: "",
    whenTake: "",
    extra: "",
    remark: "",
});

// 年龄计算
const age = computed(() => {
    if (!tcmCase.value.birth) return ''
    return calculateAge(tcmCase.value.birth)+'岁'
})

const sexs = [{
    text: '男',
    value: "0"
}, {
    text: '女',
    value: "1"
}]
const rules = ref({
    patientName: {
        rules: [{
            required: true,
            errorMessage: '姓名不能为空'
        }]
    },
    birth: {
        rules: [{
            required: true,
            errorMessage: '出生日期不能为空'
        }]
    },
    phonenumber: {
        rules: [{
            required: true,
            errorMessage: '手机号码不能为空'
        }, {
            pattern: /^1[3|4|5|6|7|8|9][0-9]\d{8}$/,
            errorMessage: '请输入正确的手机号码'
        }]
    },
    email: {
        rules: [{
            required: true,
            errorMessage: '地址不能为空'
        }]
    }
})

function getDetails(id) {

}

function getPicUrl(url) {
    return mediaPreviewUrl + url
}

function gotoPrescript() {
    uni.navigateBack();
}


function submit(ref) {
    proxy.$refs.form.validate().then(res => {
        // editPatient(tcmCase.value).then(response => {
        // 	proxy.$modal.msgSuccess("更新成功");
        // 	//back to last
        // 	uni.navigateBack();
        // })
        let api = tcmCase.value.id ? updateCase : addCase
        api({
            ...tcmCase.value,
            age: age.value.slice(0, -1)
        }).then(res => {
            proxy.$modal.msgSuccess(tcmCase.value.id ? "更新成功" : "新增成功");
            uni.$emit('refreshCaseList');
            uni.navigateBack();
        })
    })
}

function openPrescript() {
    uni.navigateTo({
        url: "/pages/tcmcases/prescript"
    })
}

function openSelectPatient() {
    // popupRef.value.open()
    //传递了type表示是重新选择
    uni.navigateTo({
        url: '/pages/patients/select?type=1'
    })

}

function onSelectedPatient(p) {
    // tcmCase.value=p;
    //防止被复制到remark字段
    p.remark = '';
    Object.keys(p).forEach(key => {
        if (key in p) {
            tcmCase.value[key] = p[key];
        }
    });

    if (popupRef.value) {
        popupRef.value.close()
    }
}

//上传处方
function chooseMaterals() {
    uni.showActionSheet({
        itemList: ['相册', '拍照', '微信聊天'],
        success: function (res) {
            chooseImg(1, (data) => {
                tcmCase.value.dataType = 'IMAGE'
                tcmCase.value.materials = data[0]
                tcmCase.value.medicines = ''
                tcmCase.value.takeTimes = ''
                tcmCase.value.whenTake = ''
                tcmCase.value.extra = ''
            }, res.tapIndex)
        },
        fail: function (res) {
            console.log(res.errMsg);
        }
    });
}
//选择附件
function chooseAttachment() {
    uni.showActionSheet({
        itemList: ['相册', '拍照', '微信聊天'],
        success: function (res) {
            chooseImg(6 - tcmCase.value.attachment.length, (data) => {
                console.log(data)
                tcmCase.value.attachment = tcmCase.value.attachment.concat(data)
            }, res.tapIndex)
        },
        fail: function (res) {
            console.log(res.errMsg);
        }
    });

}
// 选择图片
const chooseImg = (count, callback, type) => {
    let dir = ''
    let year = new Date().getFullYear()
    let month = new Date().getMonth() + 1
    let date = new Date().getDate()
    dir = 'img/' + year + '/' + month + '/' + date + '/'
    if (type !== 2) {
        console.log(type)
        uni.chooseImage({
            count,
            sourceType: type ? ['camera'] : ['album'],
            success: async (file) => {
                let imgs = []
                file.tempFilePaths.map(async (item, index) => {
                    const {
                        success,
                        data
                    } = await ossUpload(item, file.tempFiles[index].path, dir)
                    if (success) {
                        console.log(data)
                        imgs.push(data)
                        if (index === file.tempFilePaths.length - 1) {
                            callback(imgs)
                        }
                    }
                    console.log(index, file.tempFilePaths.length)

                })
            },
            fail(res) {
                console.log(res)
            }
        })
    } else {
        uni.chooseMessageFile({
            count,
            type: 'image',
            success: async (file) => {
                let imgs = []
                file.tempFiles.map(async (item, index) => {
                    const {
                        success,
                        data
                    } = await ossUpload(item.path, file.tempFiles[index].path, dir)
                    if (success) {
                        console.log(data)
                        imgs.push(data)
                        if (index === file.tempFiles.length - 1) {
                            callback(imgs)
                        }
                    }
                    console.log(index, file.tempFiles.length)

                })
            }
        })
    }
}
// 上一个下一个切换
function next(isNext) {
    getCaseNextDetail({
        patientId: tcmCase.value.patientId,
        caseId: tcmCase.value.id||tcmCase.value.caseId,
        isNext
    }).then(res => {
        if (res.data) {
            tcmCase.value = res.data
        } else {
            uni.showToast({
                title: `没有${isNext ? '更新' : '更早'}的病案了`,
                icon: 'none'
            })
            return
        }
    })
}
onReady(() => {
    // openSelectPatient()
    proxy.$refs.form.setRules(rules.value);
    uni.$off('sendPrescript')
    uni.$off('choosePatient')
    uni.$on('sendPrescript', (prescriptContent) => {
        tcmCase.value = {
            ...tcmCase.value,
            ...prescriptContent
        }
        console.log(tcmCase.value)
    })
    uni.$on('choosePatient', (resp) => {
        onSelectedPatient(resp)
    })
});
onLoad(async (options) => {
    readType.value = options.type
    if (options.id) {
        let {
            data
        } = await getCaseDetail({
            caseId: options.id
        })
        console.log(data)
        Object.keys(data).forEach(key => {
            if (key in data) {
                tcmCase.value[key] = data[key];
            }
        });
        tcmCase.value.id = options.id
        tcmCase.value.createTime = data.createTime
        // tcmCase.value=resp
    }
    if (options.person) {
        let person = JSON.parse(options.person)
        onSelectedPatient(person)
    }
})
</script>

<style lang="scss" scoped>
.container {
    background-color: #f5f5f5;
    display: flex;
    flex-direction: column;
    height: 100vh;
}

.form-container {
    background-color: #fff;
    height: 100vh;
    box-shadow: 0 -4rpx 20rpx rgba(0, 0, 0, 0.05);
}

.patient-select {
    // background: #f8fafc;
    padding: 20rpx;
    border-radius: 12rpx;
    // border: 1rpx solid #e2e8f0;
    cursor: pointer;
}
.time-select{
    padding: 20rpx 32rpx;
    border-bottom: 1rpx solid #E7EAF2;
    border-top: 1rpx solid #E7EAF2;
    background: #EEF3FF;
}
.next-icon{
    padding:6rpx 12rpx;
}
.patient-info {
    display: flex;
    align-items: center;
    margin-bottom: 10rpx;
}

.patient-name {
    font-size: 30rpx;
    color: #1A1A1A;
    font-weight: 500;
    margin-right: 20rpx;
}

.patient-detail {
    font-size: 26rpx;
    color: #666;
    background: linear-gradient(135deg, #3b82f6, #1d4ed8);
    color: #fff;
    padding: 4rpx 12rpx;
    border-radius: 6rpx;
    font-size: 24rpx;
}

.patient-history {
    font-size: 26rpx;
    color: #666;
    line-height: 1.4;
}

.patient-placeholder {
    background: #f8fafc;
    padding: 20rpx;
    border-radius: 12rpx;
    border: 1rpx dashed #cbd5e1;
    text-align: center;
    color: #94a3b8;
    font-size: 28rpx;
    cursor: pointer;
}

.prescription-area {
    background: #f8fafc;
    padding: 20rpx;
    border-radius: 12rpx;
    border: 1rpx solid #e2e8f0;
    cursor: pointer;
    min-height: 80rpx;
    margin-top: 20rpx;
    // display: flex;
    // align-items: center;
    .extra {
        font-size: 24rpx;
        color: #AAAAB4;
        margin-top: 12rpx;

        text {
            margin-right: 12rpx;
        }
    }
}

.prescription-text {
    font-size: 28rpx;
    color: #1A1A1A;
    flex: 1;
}

.attachment-list {
    gap: 12rpx;

    image {
        width: 200rpx;
        height: 200rpx;
    }
}

.btn {
    margin-left: 24rpx;
    color: #fff;
    font-size: 24rpx;
    padding: 4rpx 12rpx;
    border-radius: 4rpx;

    &:first-child {
        background: #19be6b;
    }

    &:last-child {
        background: #3C6DF8;
    }
}

.submit-area {
    padding: 40rpx 30rpx;
    background-color: #fff;
    position: fixed;
    bottom: 0;
    left: 0;
    right: 0;
    width: 100%;
    border-top: 1rpx solid #E7EAF2;
    box-shadow: 0 -8rpx 32rpx rgba(0, 0, 0, 0.08);
    backdrop-filter: blur(10rpx);
}

.submit-btn {
    background-color: #3C6DF8;
    color: #fff;
    border-radius: 8rpx;
    height: 80rpx;
    line-height: 80rpx;
    font-size: 30rpx;
    border: none;
}

/* uni-forms组件样式调整 */
:deep(.uni-forms-item) {
    padding: 24rpx 32rpx 16rpx;
    border-bottom: 24rpx solid #F8F9FA;
    margin-bottom: 0;
}

:deep(.uni-forms-item__label),
.label {
    font-size: 30rpx;
    color: #333;
    font-weight: normal;
    padding-bottom: 0 !important;

    &::before {
        content: '';
        width: 4rpx;
        height: 24rpx;
        background: linear-gradient(135deg, #3b82f6, #1d4ed8);
        border-radius: 2rpx;
        margin-right: 12rpx;
    }
}

:deep(.is-required) {
    color: #f56c6c;
    margin-right: 3rpx;
}

:deep(.uni-forms-item__content) {
    // margin-top: 20rpx;
}
.form-text{
    font-size: 30rpx;
    color: #1A1A1A;
}

:deep(.uni-easyinput__content),
:deep(.uni-easyinput__content-textarea) {
    border: none;
    padding: 0;
    border-radius: 8rpx;
    font-size: 28rpx;
}

// 占位符样式
:deep(.uni-input-placeholder),
:deep(.uni-textarea-placeholder) {
    font-size: 30rpx !important;
    color: #AAAAB4;
}

:deep(.uni-easyinput__content-input),
:deep(.uni-easyinput__content-textarea) {
    padding: 0 !important;
}

:deep(.uni-easyinput__content-input),
:deep(.uni-textarea-textarea) {
    font-size: 30rpx;
    color: #1A1A1A;
}

/* 错误提示样式 */
:deep(.uni-forms-item__error) {
    color: #f56c6c;
    font-size: 24rpx;
    margin-top: 10rpx;
}
</style>