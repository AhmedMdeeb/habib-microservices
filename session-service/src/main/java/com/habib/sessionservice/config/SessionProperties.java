package com.habib.sessionservice.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

// The values habib.session.* from the Configuration Server.
@Component
@ConfigurationProperties(prefix = "habib.session")
@Data
public class SessionProperties {

    private int maxMinutes;
}
