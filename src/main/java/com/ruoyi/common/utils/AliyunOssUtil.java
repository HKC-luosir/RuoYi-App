package com.ruoyi.common.utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.aliyun.oss.ClientException;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.OSSException;
import com.aliyun.oss.model.Callback;
import com.aliyun.oss.model.OSSObject;
import com.aliyun.oss.model.PutObjectRequest;
import com.aliyun.oss.model.PutObjectResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * @author shiling_deng
 * @version 2021/3/21
 */
public class AliyunOssUtil {

    private static Logger logger = LoggerFactory.getLogger(AliyunOssUtil.class);

    /**
     * yourEndpoint填写Bucket所在地域对应的Endpoint。以华东1（杭州）为例，Endpoint填写为https://oss-cn-hangzhou.aliyuncs.com。
     */
    private static String endpoint = "https://oss-cn-shenzhen.aliyuncs.com";
    /**
     * 阿里云账号AccessKey拥有所有API的访问权限，风险很高。强烈建议您创建并使用RAM用户进行API访问或日常运维，请登录RAM控制台创建RAM用户。
     */
    private static String accessKeyId = "LTAI5t5vLTBNj5Qr65B3nxgb";

    private static String accessKeySecret = "hAYCUuu0nSljcq2jUpopNqPFp479P8";

    private static String bucketName = "democxy";

    private static OSS getOssClient() {
        return new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);
    }

    /**
     * 文件上传到ALIYUN-OSS
     * @param file
     * @return
     */
    public static String upload(MultipartFile file) {
        Map<String, Object> map = new HashMap<>();
        try {
            String foldName = "cms_project_file/";
            // 首先获取文件大小先将.getSize()获取的Long转为String 然后将String转为Float并除以1024 （因为1KB=1024B）
            Double size = Double.parseDouble(String.valueOf(file.getSize())) / 1024;
            BigDecimal b = new BigDecimal(size);
            // 2表示2位 ROUND_HALF_UP表明四舍五入，此时size就是保留两位小数的浮点数
            size = b.setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
            // 获取文件名
            String fileName = file.getOriginalFilename();
            // 获取文件的后缀名
            String suffixName = fileName.substring(fileName.lastIndexOf("."));
            // 创建新文件ID
            String fileId = IdGenUtil.getRandomNumr();
            // 创建新文件名
            String newFileName = fileId +suffixName;
            // 转换成输入流
            InputStream inputStream = new ByteArrayInputStream(file.getBytes());
            // 开启一个线程处理上传
            Thread thread = new Thread(new Runnable() {
                @Override
                public void run() {
                    logger.info("异步开启文件上传，上传路径{}....", foldName + newFileName);
                    // 创建OSS客户端
                    OSS ossClient = getOssClient();
                    // 填写Bucket名称和Object完整路径。Object完整路径中不能包含Bucket名称。
                    ossClient.putObject(bucketName, foldName + newFileName, inputStream);
                    // 关闭OSSClient。
                    ossClient.shutdown();
                    logger.info("异步文件上传完成,上传路径{}", foldName + newFileName);
                }
            });
            thread.start();
            // 设置返回内容
            map.put("fileName", newFileName);
            map.put("originalName", fileName);
            map.put("filePath", foldName + newFileName);
            map.put("storeModel", "ali");
            map.put("fileSize", size);
            map.put("fileSuffix", suffixName);
            return JSONObject.toJSONString(map);

        } catch (IOException e) {
            logger.info("文件上传错误", e);
        }
        return null;
    }

    /**
     * 文件下载
     * @param filePath
     * @param fileName
     */
    public static void download(String filePath, String fileName) {
        HttpServletResponse response = ServletUtils.getResponse();
        // 创建OSSClient实例。
        OSS ossClient = getOssClient();

        // ossObject包含文件所在的存储空间名称、文件名称、文件元信息以及一个输入流。
        OSSObject ossObject = ossClient.getObject(bucketName, filePath);
        InputStream inputStream = null;
        OutputStream ouputStream = null;
        try {
            inputStream = ossObject.getObjectContent();
            // 清空response
            response.reset();
            //3.通过response获取ServletOutputStream对象(out)
            int b = 0;
            byte[] buffer = new byte[512];
            response.setContentType("application/octet-stream;charset=UTF-8");
            fileName = new String(fileName.getBytes("gb2312"), "iso8859-1");
            response.setHeader("Content-disposition", "attachment;filename=" + fileName);
            ouputStream = response.getOutputStream();
            while (b != -1){
                b = inputStream.read(buffer);
                ouputStream.write(buffer,0,b);
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                if (ouputStream != null) {
                    ouputStream.close();
                }
                if (inputStream != null) {
                    inputStream.close();
                }
                // 关闭OSSClient。
                ossClient.shutdown();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public static void delete(String filePath) {
        // 创建OSSClient实例。
        OSS ossClient = getOssClient();
        try {
            // 删除文件。如需删除文件夹，请将ObjectName设置为对应的文件夹名称。如果文件夹非空，则需要将文件夹下的所有object删除后才能删除该文件夹。
            ossClient.deleteObject(bucketName, filePath);
        } catch (OSSException e) {
            logger.error("删文件异常：", e);
        } catch (ClientException e) {
            logger.error("删文件异常：", e);
        } finally {
            // 关闭OSSClient。
            ossClient.shutdown();
        }

    }

    public static void uploadTest() {
        // 创建OSSClient实例。
        OSS ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);
        // 创建PutObjectRequest对象。
        // 填写Bucket名称、Object完整路径和本地文件的完整路径。Object完整路径中不能包含Bucket名称。
        // 如果未指定本地路径，则默认从示例程序所属项目对应本地路径中上传文件。
        PutObjectRequest putObjectRequest = new PutObjectRequest(bucketName, "testfolder/" + IdGenUtil.getRandomNumr() + ".txt", new File("F:\\urls.txt"));

        // 如果需要上传时设置存储类型和访问权限，请参考以下示例代码。
        // ObjectMetadata metadata = new ObjectMetadata();
        // metadata.setHeader(OSSHeaders.OSS_STORAGE_CLASS, StorageClass.Standard.toString());
        // metadata.setObjectAcl(CannedAccessControlList.Private);
        // putObjectRequest.setMetadata(metadata);
        // 上传文件
        PutObjectResult putObjectResult = ossClient.putObject(putObjectRequest);
        Callback callback = putObjectRequest.getCallback();
        System.out.println(JSON.toJSONString(callback));

        // 关闭OSSClient。
        ossClient.shutdown();
    }

}
