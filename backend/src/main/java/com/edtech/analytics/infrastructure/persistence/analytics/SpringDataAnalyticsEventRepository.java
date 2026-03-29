package com.edtech.analytics.infrastructure.persistence.analytics;

import com.edtech.analytics.domain.analytics.AnalyticsEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SpringDataAnalyticsEventRepository extends JpaRepository<AnalyticsEvent, Long> {
}
