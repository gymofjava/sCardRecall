package ir.hamedrostamkhani.backend.config;


import ir.hamedrostamkhani.backend.bootstrap.SuperAdminProperties;
import ir.hamedrostamkhani.backend.notification.config.NotificationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({
        SuperAdminProperties.class,
        NotificationProperties.class
})
public class PropertiesConfig {
}
