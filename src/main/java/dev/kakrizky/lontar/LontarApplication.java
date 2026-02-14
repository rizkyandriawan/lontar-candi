package dev.kakrizky.lontar;

import candi.auth.classic.CandiAuthClassicAutoConfiguration;
import candi.auth.social.CandiAuthSocialAutoConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(exclude = {
        CandiAuthClassicAutoConfiguration.class,
        CandiAuthSocialAutoConfiguration.class
})
public class LontarApplication {

    public static void main(String[] args) {
        SpringApplication.run(LontarApplication.class, args);
    }
}
