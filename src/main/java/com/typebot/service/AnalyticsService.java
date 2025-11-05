package com.typebot.service;

import com.typebot.dto.*;
import com.typebot.repository.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
public class AnalyticsService {

    @Autowired
    private AnalyticsRepository analyticsRepository;

    public AnalyticsDTO generateAnalytics(Long chatbotId) {
        log.info("Generating analytics for chatbot ID: {}", chatbotId);
        return new AnalyticsDTO();
    }
}
