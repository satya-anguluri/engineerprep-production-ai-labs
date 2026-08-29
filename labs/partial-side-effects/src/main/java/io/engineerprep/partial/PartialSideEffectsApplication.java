package io.engineerprep.partial;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Boots the lab. The run itself lives in {@link Demo}, for the reason documented there. */
@SpringBootApplication
public class PartialSideEffectsApplication {

    public static void main(String[] args) {
        SpringApplication.run(PartialSideEffectsApplication.class, args).close();
    }
}
