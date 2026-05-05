package com.digitzh.aimed.service.Impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.digitzh.aimed.entity.Payment;
import com.digitzh.aimed.mapper.PaymentMapper;
import com.digitzh.aimed.service.PaymentService;
import org.springframework.stereotype.Service;

@Service
public class PaymentServiceImpl extends ServiceImpl<PaymentMapper, Payment> implements PaymentService {
}
