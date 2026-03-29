package com.edtech.analytics.infrastructure.persistence.analytics;

import com.edtech.analytics.domain.analytics.AnalyticsEvent;
import com.edtech.analytics.domain.analytics.AnalyticsEventRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

@Component
public class AnalyticsEventRepositoryAdapter implements AnalyticsEventRepository {

    private final SpringDataAnalyticsEventRepository repository;

    public AnalyticsEventRepositoryAdapter(SpringDataAnalyticsEventRepository repository) {
        this.repository = repository;
    }

    @Override
    public Page<AnalyticsEvent> findAll(Pageable pageable) {
        return repository.findAll(pageable);
    }
}
