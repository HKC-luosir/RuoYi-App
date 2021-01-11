package com.ruoyi.common.utils;


import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Scanner;

/**
 * 获取CPU相关信息
 */
public class CpuUtils {

    private static final String PRIVATEKEY = "s0aqmj";//私钥

    private static final String CpuID = "11CF80FBA6DC8887D9B1422DE2A5F001";

    public CpuUtils() {
    }

    public static void main(String[] args) {
        System.out.println(getCpuID());
        System.out.println(Encrypt(getCpuID()+PRIVATEKEY));
        System.out.println(Encrypt(CpuID+PRIVATEKEY));
        System.out.println(uEncrypt(CpuID));
    }


    /**
     * 获取CPUID
     * @return
     */
    public static String getCpuID(){
        try {
            Process process = Runtime.getRuntime().exec(new String[] { "wmic", "cpu", "get", "ProcessorId" });
            process.getOutputStream().close();
            @SuppressWarnings("resource")
            Scanner sc = new Scanner(process.getInputStream());
            String property = sc.next();
            String serial = sc.next();
            return Encrypt(property + ": " + serial).toUpperCase();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static String Encrypt(String str){
        try {
            MessageDigest md=MessageDigest.getInstance("MD5");
            byte[] s=md.digest(str.getBytes());
            String ss="";
            String result="";
            for(int i=0;i<s.length;i++){
                ss=Integer.toHexString(s[i] & 0xff);
                if(ss.length()==1){
                    result+="0"+ss;
                }else{
                    result+=ss;
                }
            }
            return result;
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static String uEncrypt(String cpuNo){
        return Encrypt(cpuNo+PRIVATEKEY);
    }
}
