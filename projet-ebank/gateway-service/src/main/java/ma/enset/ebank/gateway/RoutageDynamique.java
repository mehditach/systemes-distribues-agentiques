package ma.enset.ebank.gateway;

import org.springframework.cloud.client.discovery.ReactiveDiscoveryClient;
import org.springframework.cloud.gateway.discovery.DiscoveryClientRouteDefinitionLocator;
import org.springframework.cloud.gateway.discovery.DiscoveryLocatorProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Routage dynamique : les routes sont déduites des services inscrits dans Eureka. */
@Configuration
public class RoutageDynamique {
    @Bean
    DiscoveryClientRouteDefinitionLocator routes(ReactiveDiscoveryClient client, DiscoveryLocatorProperties proprietes) {
        proprietes.setLowerCaseServiceId(true);
        return new DiscoveryClientRouteDefinitionLocator(client, proprietes);
    }
}
