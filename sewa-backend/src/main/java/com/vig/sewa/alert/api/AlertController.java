package com.vig.sewa.alert.api;

import com.vig.sewa.alert.application.AlertService;
import com.vig.sewa.alert.domain.Alert;
import com.vig.sewa.shared.domain.DomainEnums.AlertStatus;
import com.vig.sewa.shared.api.PageResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/alerts")
public class AlertController {
    private final AlertService service;
    public AlertController(AlertService service) { this.service = service; }
    @GetMapping PageResponse<Response> list(@RequestParam(required=false) Long patientId, @RequestParam(required=false) AlertStatus status, @PageableDefault(size=20) Pageable pageable) { return PageResponse.from(service.list(status,patientId,pageable).map(this::toResponse)); }
    @GetMapping("/{id}") Response get(@PathVariable Long id) { return toResponse(service.get(id)); }
    @PostMapping("/{id}/acknowledge") Response acknowledge(@PathVariable Long id) { return toResponse(service.acknowledge(id)); }
    @PostMapping("/{id}/resolve") Response resolve(@PathVariable Long id, @Valid @RequestBody(required=false) ResolveRequest request) { return toResponse(service.resolve(id, request == null ? null : request.note())); }
    private Response toResponse(Alert a) { var p=a.getPatient(); return new Response(a.getId(),p.getId(),p.displayName(),a.getAlertType(),a.getSeverity(),a.getStatus(),a.getMessage(),a.getOpenedAt(),a.getAcknowledgedAt(),a.getResolvedAt()); }
    public record ResolveRequest(@Size(max=1000) String note) {}
    public record Response(Long id, Long patientId, String patientName, Object alertType, Object severity, Object status, String message, java.time.Instant openedAt, java.time.Instant acknowledgedAt, java.time.Instant resolvedAt) {}
}
