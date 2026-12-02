package pe.edu.utp.divisas.integration.treasury;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "treasury")
public record TreasuryProperties(String baseUrl, String monedaPais) {
}
