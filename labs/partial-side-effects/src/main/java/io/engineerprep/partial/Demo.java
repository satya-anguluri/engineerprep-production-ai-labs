package io.engineerprep.partial;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Runs the task once and prints what it did to the world. The output is the lab.
 *
 * <p>NOT PART OF THE APPLICATION CLASS, and excluded from the {@code test} profile — which is not tidiness.
 * As a {@code CommandLineRunner} on the application class it executed during every {@code @SpringBootTest}
 * context boot, charging ORD-1001 three times before any test method began. That consumed
 * {@link ShipmentApi}'s failure counter, so the test's own task succeeded on its first attempt, never
 * retried, recorded one payment — and the test asserting "charged exactly once" PASSED, on a codebase that
 * charges three times.
 *
 * <p>A test that goes green because the thing it was meant to catch already happened somewhere else is
 * worse than no test. Worth knowing that it happened while building a lab about duplicated side effects.
 */
@Component
@Profile("!test")
public class Demo implements CommandLineRunner {

    private final TaskRunner runner;
    private final PaymentRepository payments;
    private final EmailOutbox email;

    public Demo(TaskRunner runner, PaymentRepository payments, EmailOutbox email) {
        this.runner = runner;
        this.payments = payments;
        this.email = email;
    }

    @Override
    public void run(String... args) {
        String orderId = "ORD-1001";
        System.out.println("processing " + orderId + " for $49.00");
        System.out.println();

        String tracking = runner.run(orderId, 4_900);

        System.out.println();
        System.out.println("================================================================");
        System.out.println(" the order shipped: " + tracking);
        System.out.println("================================================================");
        System.out.println(" payments recorded for " + orderId + " : " + payments.findByOrderId(orderId).size());
        System.out.println(" receipts emailed             : " + email.sent().size());
        System.out.println();
        System.out.println(" The task succeeded. The customer was charged "
                + payments.findByOrderId(orderId).size() + " times.");
        System.out.println("================================================================");
    }
}
