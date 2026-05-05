package com.digitzh.aimed.service.Impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.digitzh.aimed.entity.Prescription;
import com.digitzh.aimed.mapper.PrescriptionMapper;
import com.digitzh.aimed.service.PrescriptionService;
import org.springframework.stereotype.Service;

@Service
public class PrescriptionServiceImpl extends ServiceImpl<PrescriptionMapper, Prescription>
        implements PrescriptionService {
}
