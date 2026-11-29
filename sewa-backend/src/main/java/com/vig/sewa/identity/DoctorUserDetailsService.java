package com.vig.sewa.identity;

import com.vig.sewa.identity.infrastructure.DoctorRepository;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
public class DoctorUserDetailsService implements UserDetailsService {
    private final DoctorRepository doctors;
    public DoctorUserDetailsService(DoctorRepository doctors) { this.doctors=doctors; }
    @Override public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException { var d=doctors.findByEmailIgnoreCase(username).orElseThrow(() -> new UsernameNotFoundException("Doctor account not found")); return User.withUsername(d.getEmail()).password(d.getPasswordHash()).roles("DOCTOR").disabled(!d.isActive()).build(); }
}
