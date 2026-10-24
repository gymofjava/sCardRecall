package ir.hamedrostamkhani.backend.bootstrap;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.bootstrap.super-admin")
public class SuperAdminProperties {
    private String email;
    private String password;
    private String firstName;
    private String lastName;
}