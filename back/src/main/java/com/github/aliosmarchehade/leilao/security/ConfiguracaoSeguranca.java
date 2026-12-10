
package com.github.aliosmarchehade.leilao.security;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class ConfiguracaoSeguranca {

    private final JwtFiltroAutenticacao jwtRequestFilter;

    public ConfiguracaoSeguranca(JwtFiltroAutenticacao jwtRequestFilter) {
        this.jwtRequestFilter = jwtRequestFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .authorizeHttpRequests(authorize -> authorize

                // Rotas públicas
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                .requestMatchers("/autenticacao/login").permitAll()
                .requestMatchers(HttpMethod.POST, "/pessoa").permitAll()
                .requestMatchers(HttpMethod.POST,
                        "/pessoa/recuperar-senha",
                        "/pessoa/alterar-senha-codigo").permitAll()

                // Consulta pública de categorias
                .requestMatchers(HttpMethod.GET, "/categoria").permitAll()

                // Consulta pública de leilões
                .requestMatchers(HttpMethod.GET, "/leilao", "/leilao/**").permitAll()

                // Imagens públicas
                .requestMatchers(HttpMethod.GET, "/uploads/**").permitAll()

                // Categorias: somente ADMIN pode cadastrar, alterar ou excluir
                .requestMatchers("/categoria", "/categoria/**").hasAuthority("ADMIN")

                // Perfis: somente ADMIN
                .requestMatchers("/perfil", "/perfil/**").hasAuthority("ADMIN")

                // Pessoas: somente ADMIN pode consultar, alterar e excluir
                .requestMatchers("/pessoa", "/pessoa/**").hasAuthority("ADMIN")

                // Leilões: somente ADMIN pode cadastrar, alterar e excluir
                .requestMatchers("/leilao", "/leilao/**").hasAuthority("ADMIN")

                // Lances: usuário autenticado pode consultar e criar
                .requestMatchers(HttpMethod.GET, "/lance", "/lance/**").authenticated()
                .requestMatchers(HttpMethod.POST, "/lance", "/lance/**").authenticated()

                // Alterar e excluir lances: somente ADMIN
                .requestMatchers(HttpMethod.PUT, "/lance", "/lance/**").hasAuthority("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/lance", "/lance/**").hasAuthority("ADMIN")

                // Logs: somente ADMIN
                .requestMatchers("/logs", "/logs/**").hasAuthority("ADMIN")

                // WebSocket: handshake permitido
                .requestMatchers("/ws/**").permitAll()

                // Demais rotas exigem autenticação
                .anyRequest().authenticated()
            )
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .addFilterBefore(jwtRequestFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(List.of("http://localhost:3000"));
        configuration.setAllowedMethods(List.of(
                "GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}
