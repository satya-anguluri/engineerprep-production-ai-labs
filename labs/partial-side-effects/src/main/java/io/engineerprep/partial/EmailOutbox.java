package io.engineerprep.partial;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Stands in for the mail provider.
 *
 * <p>Kept in memory and never sent anywhere, so the lab needs no account and no network — but treated as
 * irreversible, because that is the property that matters. A sent email cannot be unsent. When the retry
 * produces a second receipt here, that is a real customer reading it.
 */
@Component
public class EmailOutbox {

    private final List<String> sent = new ArrayList<>();

    public void send(String to, String subject) {
        sent.add(to + " :: " + subject);
        System.out.println("    [email] -> " + to + " : " + subject);
    }

    public List<String> sent() { return List.copyOf(sent); }
}
