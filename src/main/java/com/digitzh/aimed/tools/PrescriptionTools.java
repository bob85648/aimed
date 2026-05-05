package com.digitzh.aimed.tools;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.digitzh.aimed.entity.Prescription;
import com.digitzh.aimed.service.PrescriptionService;
import dev.langchain4j.agent.tool.Tool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PrescriptionTools {

    @Autowired
    private PrescriptionService prescriptionService;

    @Tool(name = "查询处方", value = "根据用户名或身份证号查询用户的处方记录。")
    public String queryPrescription(String username, String idCard) {
        System.out.println("DEBUG: 查询处方, 用户: " + username);
        LambdaQueryWrapper<Prescription> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Prescription::getUsername, username);
        if (idCard != null && !idCard.isEmpty()) {
            queryWrapper.eq(Prescription::getIdCard, idCard);
        }
        queryWrapper.orderByDesc(Prescription::getCreateTime);

        List<Prescription> list = prescriptionService.list(queryWrapper);
        if (list.isEmpty()) {
            return "未查询到您的处方记录。";
        }

        StringBuilder sb = new StringBuilder("为您查询到以下处方记录：\n");
        for (Prescription p : list) {
            sb.append("------------------------\n")
                    .append("诊断结果: ").append(p.getDiagnosis()).append("\n")
                    .append("药品: ").append(p.getMedicine()).append("\n")
                    .append("用法用量: ").append(p.getDosage()).append("\n")
                    .append("状态: ").append(getStatusText(p.getStatus())).append("\n")
                    .append("开方时间: ").append(p.getCreateTime()).append("\n");
        }
        return sb.toString();
    }

    private String getStatusText(String status) {
        if ("PENDING".equalsIgnoreCase(status))
            return "待取药";
        if ("TAKEN".equalsIgnoreCase(status))
            return "已取药";
        return status;
    }

    @Tool(name = "取药", value = "用户取药操作。将待取药的处方更新为已取药。")
    public String takeMedicine(String username, String idCard) {
        System.out.println("DEBUG: 用户取药: " + username);

        LambdaQueryWrapper<Prescription> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Prescription::getUsername, username);
        if (idCard != null && !idCard.isEmpty()) {
            queryWrapper.eq(Prescription::getIdCard, idCard);
        }
        queryWrapper.eq(Prescription::getStatus, "PENDING");

        List<Prescription> pendingList = prescriptionService.list(queryWrapper);
        if (pendingList.isEmpty()) {
            return "您当前没有待取取的药品。";
        }

        // 假设一次取完
        boolean allSuccess = true;
        StringBuilder sb = new StringBuilder("取药成功：\n");
        for (Prescription p : pendingList) {
            p.setStatus("TAKEN");
            if (prescriptionService.updateById(p)) {
                sb.append("- ").append(p.getMedicine()).append("\n");
            } else {
                allSuccess = false;
            }
        }

        if (allSuccess) {
            sb.append("请遵医嘱服药。");
            return sb.toString();
        } else {
            return "部分药品取药失败，请联系工作人员。";
        }
    }
}
