package org.example;



import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "app")
public class AppProperties {
    private String sqlDialect;
    private String outputDir;

    public String getSqlDialect() { return sqlDialect; }
    public void setSqlDialect(String sqlDialect) { this.sqlDialect = sqlDialect; }
    public String getOutputDir() { return outputDir; }
    public void setOutputDir(String outputDir) { this.outputDir = outputDir; }
}
