package com.vig.sewa.clinical.fhir;

import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.rest.client.api.IGenericClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;

@Configuration
public class FhirConfiguration {
    @Bean
    FhirContext fhirContext(
            @Value("${sewa.fhir.connect-timeout-ms:2000}") int connectTimeout,
            @Value("${sewa.fhir.socket-timeout-ms:3000}") int socketTimeout,
            @Value("${sewa.fhir.connection-request-timeout-ms:1000}") int connectionRequestTimeout) {
        FhirContext context = FhirContext.forR4();
        context.getRestfulClientFactory().setConnectTimeout(connectTimeout);
        context.getRestfulClientFactory().setSocketTimeout(socketTimeout);
        context.getRestfulClientFactory().setConnectionRequestTimeout(connectionRequestTimeout);
        return context;
    }
    @Bean IGenericClient fhirClient(FhirContext context, @Value("${sewa.fhir.server-url}") String url) { return context.newRestfulGenericClient(url); }
}
