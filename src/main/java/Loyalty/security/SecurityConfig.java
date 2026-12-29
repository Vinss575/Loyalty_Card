package Loyalty.security;

import Loyalty.account.CustomerUserDetailsService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(
            @Value("${app.owner.username}") String username,
            @Value("${app.owner.password}") String password,
            PasswordEncoder encoder) {
        return new InMemoryUserDetailsManager(
                User.withUsername(username)
                        .password(encoder.encode(password))
                        .roles("OWNER")
                        .build());
    }

    @Bean
    @Order(1)
    public SecurityFilterChain customerChain(HttpSecurity http,
                                             CustomerUserDetailsService customers) throws Exception {
        http
                .securityMatcher("/customer/**")
                .userDetailsService(customers)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/customer/login", "/customer/register").permitAll()
                        .anyRequest().hasRole("CUSTOMER"))
                .formLogin(form -> form
                        .loginPage("/customer/login")
                        .loginProcessingUrl("/customer/login")
                        .usernameParameter("phone")
                        .defaultSuccessUrl("/customer/dashboard", true)
                        .permitAll())
                .logout(logout -> logout
                        .logoutUrl("/customer/logout")
                        .logoutSuccessUrl("/customer/login?logout"));
        return http.build();
    }

    @Bean
    @Order(2)
    public SecurityFilterChain ownerChain(HttpSecurity http,
                                          @Qualifier("userDetailsService") UserDetailsService ownerDetails)
            throws Exception {
        http
                .userDetailsService(ownerDetails)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/login", "/error", "/css/**", "/js/**",
                                "/c/**", "/manifest.json", "/icons/**").permitAll()
                        .anyRequest().hasRole("OWNER"))
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/owner/dashboard", true)
                        .permitAll())
                .logout(logout -> logout.logoutSuccessUrl("/login?logout"));
        return http.build();
    }
}