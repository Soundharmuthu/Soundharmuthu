package com.example.ott_asset_processing.configuration;

import com.couchbase.client.java.env.ClusterEnvironment;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.couchbase.config.AbstractCouchbaseConfiguration;
import org.springframework.data.couchbase.repository.config.EnableCouchbaseRepositories;
import java.time.Duration;

@Configuration
@EnableCouchbaseRepositories(
        basePackages = "com.example.ott_asset_processing.couchBaserepository"
)
public class DynamicCouchbaseConfig extends AbstractCouchbaseConfiguration {

    private final ApplicationContext context;

    public DynamicCouchbaseConfig(ApplicationContext context) {
        this.context = context;
    }

    @Override
    public String getConnectionString() {
        // Use Kubernetes service name, not hardcoded IP
        return "couchbase://127.0.0.1";
    }

    @Override
    public String getUserName() { return "Soundhar"; }

    @Override
    public String getPassword() { return "Soundhar@8024"; }

    @Override
    public String getBucketName() { return "vod-content"; }

    @Override
    protected void configureEnvironment(ClusterEnvironment.Builder builder) {
        builder.timeoutConfig(timeoutConfig ->
                timeoutConfig
                        .connectTimeout(Duration.ofSeconds(20))
                        .kvTimeout(Duration.ofSeconds(20))
                        .queryTimeout(Duration.ofSeconds(60))
        );
    }
}

