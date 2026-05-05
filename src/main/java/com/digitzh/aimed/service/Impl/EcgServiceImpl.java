package com.digitzh.aimed.service.Impl;

import com.digitzh.aimed.service.EcgService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@Service
public class EcgServiceImpl implements EcgService {
    @Override
    public String analyze(MultipartFile file) {
        log.info("Received ECG file: {}", file.getOriginalFilename());
        // TODO: Integrate with Python ECG model here
        // For now, return a placeholder result
        return " [ECG Analysis: Normal Sinus Rhythm (Mock Result)]";
    }
}
