
package hospital_management.config;

import hospital_management.entity.Patient;
import hospital_management.entity.Doctor;
import hospital_management.repository.PatientRepository;
import hospital_management.repository.DoctorRepository;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

@Configuration
public class SecurityConfig {

    @Bean
    public UserDetailsService userDetailsService(
            PatientRepository patientRepository,
            DoctorRepository doctorRepository) {

        return email -> {

            Patient patient = patientRepository.findByEmail(email)
                    .orElse(null);

            if (patient != null) {
                return User.withUsername(patient.getEmail())
                        .password(patient.getPassword())
                        .roles("PATIENT")
                        .build();
            }

            Doctor doctor = doctorRepository.findByEmail(email)
                    .orElse(null);

            if (doctor != null) {
                return User.withUsername(doctor.getEmail())
                        .password(doctor.getPassword())
                        .roles("DOCTOR")
                        .build();
            }

            throw new UsernameNotFoundException("User not found");
        };
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationSuccessHandler authenticationSuccessHandler() {
        return (request, response, authentication) -> {

            boolean isDoctor = authentication.getAuthorities()
                    .stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_DOCTOR"));

            if (isDoctor) {
                response.sendRedirect("/doctor-dashboard.html");
            } else {
                response.sendRedirect("/patient-dashboard.html");
            }
        };
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            AuthenticationSuccessHandler successHandler) throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .authorizeHttpRequests(auth -> auth

                .requestMatchers(
                    "/", "/index.html",
                    "/login.html", "/register.html",
                    "/doctor-login.html",
                    "/doctor-register.html",
                    "/appointment.html", "/confirmation.html",
                    "/doctors.html", "/pharmacy.html",
                    "/feedback.html", "/chatbot.html",
                    "/reminder.html",
                    "/css/**", "/js/**", "/images/**",
                    "/api/patients/register",
                    "/api/doctors/register",
                    "/api/doctors/reset-password"
                ).permitAll()

                .requestMatchers("/doctor-dashboard.html")
                    .hasRole("DOCTOR")

                .requestMatchers("/patient-dashboard.html")
                    .hasRole("PATIENT")

                // Patient prescription access
                .requestMatchers("/api/prescriptions/my-prescriptions")
                    .hasRole("PATIENT")

                // Doctor prescription access
                .requestMatchers("/api/prescriptions/**")
                    .hasRole("DOCTOR")

                // Patient lab report access
                .requestMatchers("/api/lab-reports/my-reports")
                    .hasRole("PATIENT")

                // Doctor lab report access
                .requestMatchers("/api/lab-reports/**")
                    .hasRole("DOCTOR")

                .requestMatchers("/api/doctors/**")
                    .hasRole("DOCTOR")

                .requestMatchers("/api/patients/**")
                    .hasRole("PATIENT")

                .requestMatchers("/api/appointments/**")
                    .permitAll()

                .anyRequest().permitAll()
            )

            .formLogin(login -> login
                .loginPage("/login.html")
                .loginProcessingUrl("/login")
                .successHandler(successHandler)
                .permitAll()
            )

            .logout(logout -> logout
                .logoutSuccessUrl("/login.html")
                .permitAll()
            );

        return http.build();
    }
}
