package com.mb.blog_application.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity          // needed in Part 5 for @PreAuthorize
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        CsrfTokenRequestAttributeHandler csrfHandler = new CsrfTokenRequestAttributeHandler();
        csrfHandler.setCsrfRequestAttributeName(null);   // load the token eagerly, not on first use



        http
                .csrf(csrf -> csrf.csrfTokenRequestHandler(csrfHandler).ignoringRequestMatchers("/api/**"))
                .authorizeHttpRequests(auth -> auth

                        // static files (your blog.css lives here, or the pages lose their styling)
                        .requestMatchers("/css/**").permitAll()
                        .requestMatchers("/api/**").permitAll()

                        // login / register pages (built in Part 3)
                        .requestMatchers("/login", "/register").permitAll()

                        // write operations on posts: only ADMIN or AUTHOR
                        .requestMatchers("/posts/new", "/posts/*/edit").hasAnyRole("ADMIN", "AUTHOR")
                        .requestMatchers(HttpMethod.POST, "/posts", "/posts/*/update", "/posts/*/delete")
                        .hasAnyRole("ADMIN", "AUTHOR")

                        // anyone (even not logged in) can comment
                        .requestMatchers(HttpMethod.POST, "/posts/*/comments").permitAll()
                        .requestMatchers("/error").permitAll()

                        // anyone can read the list and a single post
                        .requestMatchers(HttpMethod.GET, "/", "/posts/*").permitAll()

                        // comment update/delete: must be logged in (ownership check comes in Part 6)
                        .requestMatchers("/comments/**").authenticated()

                        // everything else needs login
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")              // your page, not Spring's default
                        .defaultSuccessUrl("/", false)    // false = go back to the page they originally wanted
                        .permitAll())
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll());
        return http.build();
    }
}