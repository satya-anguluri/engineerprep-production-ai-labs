package io.engineerprep.partial;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * THESE TESTS FAIL ON A FRESH CLONE. Nothing is misconfigured — that is the exercise.
 *
 * <p>They state the requirement the code does not yet meet: a task that is attempted three times must charge
 * the customer once. Make them pass by changing {@link TaskRunner} and {@link OrderTask}, not by changing
 * the tests and not by making {@link ShipmentApi} reliable.
 */
@SpringBootTest
@ActiveProfiles("test")   // keeps Demo out of the context — see Demo's class comment
// A fresh context per test. ShipmentApi counts its calls and EmailOutbox accumulates, so sharing one context
// lets the first test exhaust the failure counter and the second one passes because nothing retried - a
// green run that proves the opposite of what it claims. Caught while writing this lab, which is fitting.
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
@DisplayName("a task attempted three times must still charge once")
class PartialSideEffectsTest {

    @Autowired TaskRunner runner;
    @Autowired PaymentRepository payments;
    @Autowired EmailOutbox email;
    @Autowired ShipmentApi shipments;

    @Test
    @DisplayName("the customer is charged exactly once, however many attempts it takes")
    void chargesOnce() {
        runner.run("ORD-2001", 4_900);

        // Fails on a fresh clone with 3. The shipment API rejects the first two calls, the runner restarts
        // the plan each time, and step two runs on every attempt because nothing tells it otherwise.
        assertThat(payments.findByOrderId("ORD-2001"))
                .as("payments recorded — a retry must not become a second charge")
                .hasSize(1);
    }

    @Test
    @DisplayName("one receipt reaches the customer, not one per attempt")
    void emailsOnce() {
        runner.run("ORD-2002", 1_250);

        // The charge is at least reversible with a refund. This is not: the customer has already read it.
        assertThat(email.sent())
                .as("receipts emailed — an email cannot be rolled back")
                .hasSize(1);
    }

    @Test
    @DisplayName("the task still completes — the fix is not to stop retrying")
    void stillSucceeds() {
        // Kept deliberately. The lazy way to make the two tests above pass is to retry once or not at all,
        // which trades a duplicate charge for an order that never ships. Retrying is correct; repeating
        // completed work is not, and a fix has to keep the first while dropping the second.
        String tracking = runner.run("ORD-2003", 990);

        assertThat(tracking).isEqualTo("SHIP-ORD-2003");
        assertThat(shipments.calls()).as("step three was genuinely retried").isGreaterThan(1);
    }
}
