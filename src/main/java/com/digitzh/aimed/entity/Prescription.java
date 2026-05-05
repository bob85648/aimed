package com.digitzh.aimed.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Prescription {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String username;
    private String idCard;
    private String diagnosis;
    private String medicine;
    private String dosage;
    private String status; // PENDING, TAKEN
    private LocalDateTime createTime;
}
