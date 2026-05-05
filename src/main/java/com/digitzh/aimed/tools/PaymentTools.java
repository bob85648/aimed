package com.digitzh.aimed.tools;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.digitzh.aimed.entity.Payment;
import com.digitzh.aimed.service.PaymentService;
import dev.langchain4j.agent.tool.Tool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PaymentTools {

    @Autowired
    private PaymentService paymentService;

    @Tool(name = "查询未缴费账单", value = "根据用户名或身份证号查询用户是否有未支付的账单。返回未支付账单的详细信息。")
    public String queryBill(String username, String idCard) {
        System.out.println("DEBUG: 查询账单, 用户: " + username + ", 身份证: " + idCard);
        LambdaQueryWrapper<Payment> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Payment::getUsername, username);
        if (idCard != null && !idCard.isEmpty()) {
            queryWrapper.eq(Payment::getIdCard, idCard);
        }
        queryWrapper.eq(Payment::getStatus, "UNPAID");

        List<Payment> bills = paymentService.list(queryWrapper);
        if (bills.isEmpty()) {
            // 顺便查询一下是否有已支付的，避免用户误解
            LambdaQueryWrapper<Payment> paidQuery = new LambdaQueryWrapper<>();
            paidQuery.eq(Payment::getUsername, username);
            if (idCard != null && !idCard.isEmpty()) {
                paidQuery.eq(Payment::getIdCard, idCard);
            }
            paidQuery.eq(Payment::getStatus, "PAID");
            List<Payment> paidBills = paymentService.list(paidQuery);

            if (!paidBills.isEmpty()) {
                return "您当前没有未支付的账单。查询到您有 " + paidBills.size() + " 笔已支付的账单。";
            }
            return "您当前没有账单记录。";
        }

        StringBuilder sb = new StringBuilder("查询到以下未支付账单：\n");
        for (Payment bill : bills) {
            sb.append("- 账单ID: ").append(bill.getId())
                    .append(", 金额: ").append(bill.getAmount())
                    .append("元, 项目: ").append(bill.getDescription())
                    .append(", 时间: ").append(bill.getCreateTime())
                    .append("\n");
        }
        return sb.toString();
    }

    @Tool(name = "缴费", value = "根据用户名或身份证号进行缴费。会查找用户最早的一笔未支付账单并进行支付。")
    public String payBill(String username, String idCard) {
        System.out.println("DEBUG: 正在尝试缴费, 用户: " + username);

        LambdaQueryWrapper<Payment> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Payment::getUsername, username);
        if (idCard != null && !idCard.isEmpty()) {
            queryWrapper.eq(Payment::getIdCard, idCard);
        }
        queryWrapper.eq(Payment::getStatus, "UNPAID");
        queryWrapper.orderByAsc(Payment::getCreateTime); // 先付最早的

        List<Payment> bills = paymentService.list(queryWrapper);
        if (bills.isEmpty()) {
            return "缴费失败：未找到未支付的账单。";
        }

        Payment billToPay = bills.get(0);
        billToPay.setStatus("PAID");
        boolean success = paymentService.updateById(billToPay);

        if (success) {
            return "缴费成功！\n已支付账单ID: " + billToPay.getId() +
                    "\n金额: " + billToPay.getAmount() + "元" +
                    "\n项目: " + billToPay.getDescription();
        } else {
            return "缴费失败，系统异常，请稍后重试。";
        }
    }
}
