package com.ruoyi.project.cms.authInfo.utils;

import cn.hutool.core.codec.Base64;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.asymmetric.KeyType;
import cn.hutool.crypto.asymmetric.RSA;
import cn.hutool.json.JSONUtil;
import com.ruoyi.project.cms.authInfo.domain.ProjectAuthInfo;
import org.springframework.beans.BeanUtils;

import java.nio.charset.StandardCharsets;

/**
 * rsa加解密工具类
 * @author democxy
 * @version 2022/6/15 23:14
 */
public class RsaEncryptUtils {

    private static final String PRIVATE_KEY = "MIICdgIBADANBgkqhkiG9w0BAQEFAASCAmAwggJcAgEAAoGBAIOGpE1HqNRw/qcBIQ/mnEoFZuVgLnnJQOMRY0A5JHNQ2NeDLjLpERljoMPeM0rDIYwtNLMJf5HwgFEUEE3iqsAP7Jk1dsRlvGg2qGa0fi8fVsAfWS4lCLyx1CVSjyAWh85Q+KGcG0Z8DK8CZE9egOggyncKxwvp62VlcAW3Kov/AgMBAAECgYBMRadAHX89ey1hwZjftLcLgehyuf0ZqOjVBP9OfhSyPr8Q80S2R0wgMhNHorKR92ib9pcqACcXhaWT3xO5ZunnUIJOFlSGX5pnN0XXbIk/XEtU79r+Hssm4wVxeG0YeSdEmhwlm+ectUs0QJJohDEMWwZLQ7ZOz1ODtxhtg+8AYQJBAN1TyUHnFeCJWCHC+xsSb3Y8m58v7JwRpz74Pyr0xQPuyZKIpv63yRIB7Hm+PAzeCwi8kzth1goQ484KNczJig8CQQCYIWuTHJmTzfUUUQXDOD8KYoaN/038CJ6gD89LMtvEpO3pxztQNOEziQdITyW5ZlgZSFX4mGgsnUM7iCJtto8RAkAj8xkMmFFoYEatbTNGSW9LYDrS14DyNLfatY3lF07s/ZtGLuYZF5cUUrWrbKfqWyKlr6OmkJSom+e0rtngQpgnAkAQ7UcG61u7MmNei1VUz2FUSnomOo32yQ69SIUMHPCPBLrkFCLpXbjg/xIsXYIZCuYqif3m1y5gKG9epFsQUgvBAkEAmMjvDBqzte4i5vvqZx1qNjBUT/rPGvfhlLJpHuZ61M7qOnYISIYWtNaH4Xsp7O/Z6FJspNXBzEnS+xxl1OWhEw==";
    private static final String PUBLIC_KEY = "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCOG1A/eJYjhbtlSX17Jeaqfj5SCMgbm4iYZgI4XpCvFXOfS9XJ1MFCMTKeZG3JLbRVFaMq7jdOfhTtTtPzJCB9KnKhfozVuzMnUq0cyxoUakcj7vCCuK3ON/+TQX+eLm+MqqJQArNmySiBh6l9J2HaCVvZ7/QX2sYqG+S/mSsPYQIDAQAB";

    public static void encrypt(ProjectAuthInfo projectAuthInfo) {
        AuthInfo authInfo = new AuthInfo();
        BeanUtils.copyProperties(projectAuthInfo, authInfo);
        String encrypt = RsaEncryptUtils.encrypt(JSONUtil.toJsonStr(authInfo));
        projectAuthInfo.setAccessContent(encrypt);
    }

    public static String encrypt(String content) {
        RSA rsa = new RSA(PRIVATE_KEY, PUBLIC_KEY);
        byte[] encrypt = rsa.encrypt(StrUtil.bytes(content, CharsetUtil.CHARSET_UTF_8), KeyType.PublicKey);
        return Base64.encode(encrypt);
    }

    public static String decrypt(String encrypt) {
        RSA rsa = new RSA(PRIVATE_KEY, PUBLIC_KEY);
        byte[] decrypt = rsa.decrypt(encrypt, KeyType.PrivateKey);
        return new String(decrypt, StandardCharsets.UTF_8);
    }
}
