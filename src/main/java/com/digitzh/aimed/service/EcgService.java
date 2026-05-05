package com.digitzh.aimed.service;

import org.springframework.web.multipart.MultipartFile;

public interface EcgService {
    String analyze(MultipartFile file);
}
