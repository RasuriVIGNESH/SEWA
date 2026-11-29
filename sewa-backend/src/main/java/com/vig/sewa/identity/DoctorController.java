package com.vig.sewa.identity;

import com.vig.sewa.identity.domain.Doctor;
import com.vig.sewa.identity.infrastructure.DoctorRepository;
import com.vig.sewa.shared.error.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {
    private final DoctorRepository doctors;
    private final BCryptPasswordEncoder encoder;
    private final JwtService jwt;
    public DoctorController(DoctorRepository doctors, BCryptPasswordEncoder encoder, JwtService jwt) { this.doctors=doctors; this.encoder=encoder; this.jwt=jwt; }
    @PostMapping ResponseEntity<RegistrationResponse> create(@Valid @RequestBody Request r) {
        String email = r.email().trim().toLowerCase();
        if (doctors.existsByEmailIgnoreCase(email)) throw new ConflictException("Doctor email already exists");
        Doctor d=new Doctor(); d.setName(r.name().trim()); d.setEmail(email); d.setPasswordHash(encoder.encode(r.password())); d.setSpecialization(r.specialization()); d.setPhoneNumber(r.phoneNumber());
        Doctor saved = doctors.save(d);
        return ResponseEntity.status(HttpStatus.CREATED).body(new RegistrationResponse(saved.getId(),saved.getName(),saved.getEmail(),saved.getSpecialization(),saved.getPhoneNumber(),saved.isActive(),jwt.issue(saved.getEmail())));
    }
    @GetMapping("/me") Response getCurrent(Authentication authentication) {
        return toResponse(doctors.findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor", authentication.getName())));
    }
    @GetMapping("/{id}") Response get(@PathVariable Long id) { return toResponse(doctors.findById(id).orElseThrow(() -> new ResourceNotFoundException("Doctor", id))); }
    @PutMapping("/me") Response updateCurrentDoctor(@Valid @RequestBody ProfileUpdateRequest request, Authentication authentication) {
        Doctor doctor = doctors.findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor", authentication.getName()));
        doctor.setName(request.name().trim());
        doctor.setSpecialization(request.specialization());
        doctor.setPhoneNumber(request.phoneNumber());
        boolean changingPassword = request.currentPassword() != null || request.newPassword() != null;
        if (changingPassword) {
            if (request.currentPassword() == null || request.currentPassword().isBlank()
                    || request.newPassword() == null || request.newPassword().isBlank()) {
                throw new IllegalArgumentException("Both currentPassword and newPassword are required to change the password");
            }
            if (!encoder.matches(request.currentPassword(), doctor.getPasswordHash())) {
                throw new IllegalArgumentException("Current password is incorrect");
            }
            doctor.setPasswordHash(encoder.encode(request.newPassword()));
        }
        return toResponse(doctors.save(doctor));
    }
    private Response toResponse(Doctor d) { return new Response(d.getId(),d.getName(),d.getEmail(),d.getSpecialization(),d.getPhoneNumber(),d.isActive()); }
    public record Request(@NotBlank String name,@Email @NotBlank String email,@NotBlank @Size(min=8,max=100) String password,String specialization,String phoneNumber) {}
    public record ProfileUpdateRequest(@NotBlank @Size(max=160) String name,@Size(max=160) String specialization,@Size(max=40) String phoneNumber,@Size(min=8,max=100) String newPassword,@Size(max=100) String currentPassword) {}
    public record Response(Long id,String name,String email,String specialization,String phoneNumber,boolean active) {}
    public record RegistrationResponse(Long id,String name,String email,String specialization,String phoneNumber,boolean active,String token) {}
}
