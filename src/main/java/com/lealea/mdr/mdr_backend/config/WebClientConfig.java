package com.lealea.mdr.mdr_backend.config;
import io.netty.handler.ssl.SslContext;
import io.netty.handler.ssl.SslContextBuilder;
import io.netty.handler.ssl.util.InsecureTrustManagerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

@Configuration
public class WebClientConfig {

    @Bean
    public WebClient webClient() throws Exception {
        
        // 创建信任所有证书的 SSL 上下文
        SslContext sslContext = SslContextBuilder
                .forClient()
                .trustManager(InsecureTrustManagerFactory.INSTANCE)
                .build();

        HttpClient httpClient = HttpClient.create().secure(t -> t.sslContext(sslContext));

        int max = 20 * 1024 * 1024; // 20 MB


        WebClient webClient = WebClient.builder()
        .codecs(cfg -> cfg.defaultCodecs().maxInMemorySize(max))
        .clientConnector(new ReactorClientHttpConnector(httpClient))
        .build();
        return webClient;
    }



}