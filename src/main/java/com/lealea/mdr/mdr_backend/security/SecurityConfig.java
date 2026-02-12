package com.lealea.mdr.mdr_backend.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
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
public class SecurityConfig {

        @Autowired
        private JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

        @Bean
        public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
                http
                                .cors(cors -> cors.configurationSource(corsConfigurationSource())) // 啟用 CORS 支持 cors -> cors.configurationSource(corsConfigurationSource())
                                .csrf(AbstractHttpConfigurer::disable)// 禁止CSRF（跨站請求偽造）保護。
                                .exceptionHandling((exceptionHandling) -> exceptionHandling
                                                .authenticationEntryPoint(jwtAuthenticationEntryPoint))
                                .sessionManagement((sessionManagement) -> sessionManagement
                                                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                                .authorizeHttpRequests((authorize) -> authorize // 對所有訪問HTTP端點的HttpServletRequest進行限制
                                                .requestMatchers(
                                                                "/mdr_backend/public/**",
                                                                "/v3/api-docs",
                                                                "/v3/api-docs/*",
                                                                "/swagger-ui.html",
                                                                "/swagger-ui/*")
                                                .permitAll()
                                                .requestMatchers("/mdr_backend/api/**")
                                                .authenticated());
                                        

                // .setSharedObject(RequestRejectedHandler.class, new RequestRejectedLog());

                http.addFilterBefore(authenticationJwtTokenFilter(), UsernamePasswordAuthenticationFilter.class);
                return http.build();
        }



        @Bean
        public JwtAuthenticationFilter authenticationJwtTokenFilter() {
                return new JwtAuthenticationFilter();
        }

        @Bean
        @Primary
        public PasswordEncoder passwordEncoder() {
                return new BCryptPasswordEncoder();
        }
        @Bean
        public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.addAllowedOriginPattern("*"); //允許所有來源（任何網域）都能發送請求。
        // configuration.addAllowedOrigin("http://localhost:5173");
        // configuration.addAllowedOrigin("http://10.1.11.55:8081");

        configuration.addAllowedMethod("*");//允許所有 HTTP 方法（GET、POST、PUT、DELETE 等）。
        configuration.addAllowedHeader("*");//允許所有請求標頭
        configuration.setAllowCredentials(true);//允許攜帶憑證（如 Cookie、Authorization header）。
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);//註冊到所有路徑（/**），代表整個 API 都適用這個 CORS 規則。
        return source;
        }

}
