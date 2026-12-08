package com.ua.amazonua.config;

import org.apache.hc.core5.http.HttpHost;
import org.opensearch.client.opensearch.OpenSearchClient;
import org.opensearch.client.transport.OpenSearchTransport;
import org.opensearch.client.transport.httpclient5.ApacheHttpClient5TransportBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(name = "amazonua.opensearch.enabled", havingValue = "true", matchIfMissing = true)
public class OpenSearchConfig {

    @Bean
    public OpenSearchClient openSearchClient(
            @Value("${amazonua.opensearch.host:localhost}") String host,
            @Value("${amazonua.opensearch.port:9200}") int port,
            @Value("${amazonua.opensearch.scheme:http}") String scheme) {
        HttpHost httpHost = new HttpHost(scheme, host, port);
        OpenSearchTransport transport =
                ApacheHttpClient5TransportBuilder.builder(httpHost).build();
        return new OpenSearchClient(transport);
    }
}
