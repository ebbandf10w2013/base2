package com.lealea.mdr.mdr_backend.config;
import javax.net.ssl.SSLContext;

import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.client5.http.ssl.DefaultClientTlsStrategy;
import org.apache.hc.client5.http.ssl.NoopHostnameVerifier;
import org.apache.hc.client5.http.ssl.TrustAllStrategy;
import org.apache.hc.core5.ssl.SSLContexts;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;


@Configuration(proxyBeanMethods = false)
public class RestClientExConfig {

        @Bean
        @Primary
        public RestClient restClient() throws Exception {

                SSLContext sslContext = SSLContexts.custom().loadTrustMaterial(new TrustAllStrategy()).build();
                DefaultClientTlsStrategy tlsStrategy = new DefaultClientTlsStrategy(sslContext, NoopHostnameVerifier.INSTANCE);
                PoolingHttpClientConnectionManager connMgr = PoolingHttpClientConnectionManagerBuilder.create().setTlsSocketStrategy(tlsStrategy).build();
                CloseableHttpClient httpClient = HttpClients.custom().setConnectionManager(connMgr).evictExpiredConnections().build();
                return RestClient.builder().requestFactory(new HttpComponentsClientHttpRequestFactory(httpClient)).build();
        }



        @Value("${CROWD_STRIKE_URL}")
        private String crowdStrikeUrl;

        @Value("${SENTINEL_ONE_URL}")
        private String sentinelOneUrl;

        @Value("${MDE_URL}")
        private String mdeUrl;

        @Value("${MDE_INCIDENTS_PATH}")
        private String mdeIncidentsPath;
        @Value("${OPENAI_API_URL}")
        private String openAiApiUrl;


        // 通用的 HttpClient 邏輯 (包含你的 SSL 設定)
        private RestClient.Builder commonBuilder() throws Exception {


                // SSLContext sslContext = SSLContexts.custom().loadTrustMaterial(new TrustAllStrategy()).build();
                // DefaultClientTlsStrategy tlsStrategy = new DefaultClientTlsStrategy(sslContext, NoopHostnameVerifier.INSTANCE);
                // PoolingHttpClientConnectionManager connMgr = PoolingHttpClientConnectionManagerBuilder.create().setTlsSocketStrategy(tlsStrategy).build();
                // CloseableHttpClient httpClient = HttpClients.custom().setConnectionManager(connMgr).evictExpiredConnections().build();
                
                CloseableHttpClient httpClient = HttpClients.custom().evictExpiredConnections().build();
                return RestClient.builder().requestFactory(new HttpComponentsClientHttpRequestFactory(httpClient));
        }



        

}
