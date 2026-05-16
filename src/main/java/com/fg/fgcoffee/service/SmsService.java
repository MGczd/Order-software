// SmsService.java
//package com.fg.fgcoffee.service;
//
//import com.alibaba.fastjson.JSON;
//import com.aliyuncs.DefaultAcsClient;
//import com.aliyuncs.IAcsClient;
//import com.aliyuncs.dysmsapi.model.v20170525.SendSmsRequest;
//import com.aliyuncs.dysmsapi.model.v20170525.SendSmsResponse;
//import com.aliyuncs.exceptions.ClientException;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Service;
//
//import java.util.HashMap;
//import java.util.Map;
//
//@Service
//public class SmsService {
//
//    @Autowired
//    private IAcsClient acsClient;
//
//    @Value("${aliyun.sms.signName}")
//    private String signName;
//
//    @Value("${aliyun.sms.templateCode}")
//    private String templateCode;
//
//    public Map<String, Object> sendVerifyCode(String phone, String code) {
//        Map<String, Object> result = new HashMap<>();
//
//        SendSmsRequest request = new SendSmsRequest();
//        request.setPhoneNumbers(phone);
//        request.setSignName(signName);
//        request.setTemplateCode(templateCode);
//        request.setTemplateParam("{\"code\":\"" + code + "\"}");
//
//        try {
//            SendSmsResponse response = acsClient.getAcsResponse(request);
//            if ("OK".equals(response.getCode())) {
//                result.put("success", true);
//                result.put("message", "发送成功");
//            } else {
//                result.put("success", false);
//                result.put("message", response.getMessage());
//            }
//        } catch (ClientException e) {
//            result.put("success", false);
//            result.put("message", "发送失败: " + e.getMessage());
//        }
//
//        return result;
//    }
//}