package cz.mendelu.ea.config;

import java.util.Arrays;
import java.util.Collection;
import java.util.stream.Collectors;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

  private final PrincipalFactory principalFactory;

  public SecurityConfig(PrincipalFactory principalFactory) {
    this.principalFactory = principalFactory;
  }

  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http.cors(Customizer.withDefaults())
        .authorizeHttpRequests(
            (authorize) ->
                authorize
                    .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html")
                    .permitAll()
                    .requestMatchers("//analytics/**")
                    //                    .requestMatchers(HttpMethod.OPTIONS, "/**")
                    //                    .permitAll()
                    //                    .requestMatchers("/analytics/**")
                    .hasAnyRole("SUPERADMIN", "OFFICER")
                    .requestMatchers("/users/**")
                    .hasRole("SUPERADMIN")
                    .requestMatchers(HttpMethod.GET, "/products/**")
                    .hasAnyRole("SUPERADMIN", "OFFICER")
                    .requestMatchers("/products/**")
                    .hasRole("SUPERADMIN")
                    .requestMatchers(HttpMethod.GET, "/orders/**", "/order-items/**")
                    .hasAnyRole("SUPERADMIN", "OFFICER")
                    .requestMatchers("/orders/**", "/order-items/**")
                    .hasRole("SUPERADMIN")
                    .requestMatchers(HttpMethod.GET, "/customers/**")
                    .hasAnyRole("SUPERADMIN", "OFFICER")
                    .requestMatchers("/customers/**")
                    .hasRole("SUPERADMIN")
                    .requestMatchers(HttpMethod.GET, "/shipping-details/**")
                    .hasAnyRole("SUPERADMIN", "OFFICER")
                    .requestMatchers("/shipping-details/**")
                    .hasRole("SUPERADMIN")
                    .anyRequest()
                    .authenticated())
        .csrf(csrf -> csrf.disable())
        .oauth2ResourceServer(
            oauth2 ->
                oauth2.jwt(
                    jwt ->
                        jwt.jwtAuthenticationConverter(jwtAuthenticationConverterForKeycloak())));

    return http.build();
  }

  @Bean
  public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration configuration = new CorsConfiguration();
    configuration.setAllowedOrigins(Arrays.asList("http://localhost:3000"));
    configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
    configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type"));
    //    configuration.setAllowedOrigins(
    //        Arrays.asList("http://localhost:3000", "http://127.0.0.1:3000", "http://[::1]:3000"));
    //    configuration.setAllowedMethods(
    //        Arrays.asList("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
    //    configuration.setAllowedHeaders(Arrays.asList("*"));
    //    configuration.setExposedHeaders(
    //        Arrays.asList(HttpHeaders.AUTHORIZATION, HttpHeaders.CONTENT_TYPE));
    //    configuration.setAllowCredentials(true);
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", configuration);
    return source;
  }

  @Bean
  public JwtAuthenticationConverter jwtAuthenticationConverterForKeycloak() {
    Converter<Jwt, Collection<GrantedAuthority>> jwtGrantedAuthoritiesConverter =
        jwt -> {
          return principalFactory.of(jwt).getRoles().stream()
              .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
              .collect(Collectors.toList());
        };
    JwtAuthenticationConverter jwtAuthenticationConverter = new JwtAuthenticationConverter();
    jwtAuthenticationConverter.setJwtGrantedAuthoritiesConverter(jwtGrantedAuthoritiesConverter);
    return jwtAuthenticationConverter;
  }
}
