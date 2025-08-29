package org.example;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "endpoints")
public class EndpointsProperties {
    private String generateWebhook;
    private String submitWebhook;

    public String getGenerateWebhook() { return generateWebhook; }
    public void setGenerateWebhook(String generateWebhook) { this.generateWebhook = generateWebhook; }
    public String getSubmitWebhook() { return submitWebhook; }
    public void setSubmitWebhook(String submitWebhook) { this.submitWebhook = submitWebhook; }
}