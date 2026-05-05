package com.digitzh.aimed.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Payment {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String username;
    private String idCard;
    private BigDecimal amount;
    private String status; // UNPAID, PAID
    private String description;
    private LocalDateTime createTime;
}
