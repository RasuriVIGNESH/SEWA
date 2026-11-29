package com.vig.sewa.alert.application;

import com.vig.sewa.alert.domain.Alert;
import com.vig.sewa.alert.infrastructure.AlertRepository;
import com.vig.sewa.shared.domain.DomainEnums.*;
import com.vig.sewa.shared.error.ResourceNotFoundException;
import com.vig.sewa.shared.error.ConflictException;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import java.time.Instant;

@Service
public class AlertService {
    private final AlertRepository alerts;
    public AlertService(AlertRepository alerts) { this.alerts = alerts; }
    @Transactional public Alert get(Long id) { return alerts.findWithPatient(id).orElseThrow(() -> new ResourceNotFoundException("Alert", id)); }
    @Transactional public Alert acknowledge(Long id) { Alert a=get(id); if (a.getStatus() == AlertStatus.RESOLVED || a.getStatus() == AlertStatus.DISMISSED) throw new ConflictException("Closed alerts cannot be acknowledged"); a.setStatus(AlertStatus.ACKNOWLEDGED); a.setAcknowledgedAt(Instant.now()); return a; }
    @Transactional public Alert resolve(Long id, String note) { Alert a=get(id); if (a.getStatus() == AlertStatus.RESOLVED) throw new ConflictException("Alert is already resolved"); a.setStatus(AlertStatus.RESOLVED); a.setResolvedAt(Instant.now()); a.setResolutionNote(note); return a; }
    @Transactional public Page<Alert> list(AlertStatus status, Long patientId, Pageable pageable) { return alerts.search(status, patientId, pageable); }
}
