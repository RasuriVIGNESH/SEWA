package com.vig.sewa.patient.api;
import com.vig.sewa.patient.application.EncounterService;
import com.vig.sewa.patient.domain.Encounter;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.Optional;
@RestController @RequestMapping("/api")
public class EncounterController {
 private final EncounterService service; public EncounterController(EncounterService service){this.service=service;}
 @PostMapping("/patients/{patientId}/encounters") @ResponseStatus(HttpStatus.CREATED) public Response admit(@PathVariable Long patientId){return Response.from(service.admit(patientId));}
 @GetMapping("/patients/{patientId}/encounters/active") public Optional<Response> active(@PathVariable Long patientId){return service.active(patientId).map(Response::from);}
 @PostMapping("/encounters/{encounterId}/discharge") public Response discharge(@PathVariable Long encounterId){return Response.from(service.discharge(encounterId));}
 @GetMapping("/encounters/{encounterId}") public Response get(@PathVariable Long encounterId){return Response.from(service.get(encounterId));}
 public record Response(Long id,Long patientId,String fhirEncounterId,String status,Instant admissionTime,Instant dischargeTime){static Response from(Encounter e){return new Response(e.getId(),e.getPatient().getId(),e.getFhirEncounterId(),e.getStatus().name(),e.getAdmissionTime(),e.getDischargeTime());}}
}
