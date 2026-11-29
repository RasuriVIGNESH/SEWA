package com.vig.sewa.ml.infrastructure;

import com.vig.sewa.ml.domain.FeatureSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FeatureSnapshotRepository extends JpaRepository<FeatureSnapshot, Long> {}
