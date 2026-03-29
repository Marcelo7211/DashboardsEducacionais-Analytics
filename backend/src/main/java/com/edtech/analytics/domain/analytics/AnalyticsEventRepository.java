package com.edtech.analytics.domain.analytics;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AnalyticsEventRepository {
    Page<AnalyticsEvent> findAll(Pageable pageable);
}
