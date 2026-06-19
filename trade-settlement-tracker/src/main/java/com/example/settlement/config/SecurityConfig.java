package com.example.settlement.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;

/**
 * Security configuration written in the legacy Spring Security 5.x style.
 *
 * NOTE (legacy idioms intentional) -- ALL of these change on Spring Boot 3 / Security 6:
 *  - extends WebSecurityConfigurerAdapter      -> removed; replace with a SecurityFilterChain @Bean
 *  - configure(HttpSecurity) override          -> becomes a bean method returning SecurityFilterChain
 *  - configure(AuthenticationManagerBuilder)   -> becomes an InMemoryUserDetailsManager @Bean
 *  - antMatchers(...)                          -> requestMatchers(...)
 *  - the .and() builder chaining               -> lambda DSL
 *  - frameOptions().disable()                  -> lambda form
 *
 * CSRF is disabled because this is a stateless JSON API. GET endpoints are public;
 * mutating endpoints require HTTP Basic auth.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
            .csrf().disable()
            .authorizeRequests()
                .antMatchers("/h2-console/**").permitAll()
                .antMatchers(HttpMethod.GET, "/api/**").permitAll()
                .anyRequest().authenticated()
            .and()
            .httpBasic()
            .and()
            // Required so the H2 console can render inside a frame.
            .headers().frameOptions().disable();
    }

    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.inMemoryAuthentication()
            .withUser("trader")
            .password("{noop}password")
            .roles("USER");
    }
}
