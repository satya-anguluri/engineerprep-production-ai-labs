package io.engineerprep.partial;

import org.springframework.stereotype.Component;

/**
 * The task: validate, charge, ship. Three steps, run in order, exactly as an agent's plan would be.
 *
 * <p>Each step is correct in isolation. There is no bug inside any of them, and reading them one at a time
 * is why this failure survives code review — the defect is not in a step, it is in the assumption that
 * running the sequence twice is the same as running it once.
 */
@Component
public class OrderTask {

    private final PaymentRepository payments;
    private final EmailOutbox email;
    private final ShipmentApi shipments;

    public OrderTask(PaymentRepository payments, EmailOutbox email, ShipmentApi shipments) {
        this.payments = payments;
        this.email = email;
        this.shipments = shipments;
    }

    /** Step 1 — no external effect. Safe to repeat, and repeating it is harmless. */
    public void validate(String orderId) {
        System.out.println("  step 1  validate " + orderId + "  [ok]");
    }

    /**
     * Step 2 — changes the world. A row in payments, and a receipt the customer reads.
     *
     * <p>Two writes to two different systems, neither of which asks whether it has already happened for this
     * order. That question has no answer available to it: nothing recorded here says which attempt wrote it.
     */
    public void charge(String orderId, long amountCents) {
        payments.save(new Payment(orderId, amountCents));
        email.send("customer@example.com", "Receipt for " + orderId);
        System.out.println("  step 2  charge " + orderId + "  [external state changed]");
    }

    /** Step 3 — the one that fails, and the reason the task is ever attempted a second time. */
    public String ship(String orderId) {
        String tracking = shipments.schedule(orderId);
        System.out.println("  step 3  ship " + orderId + "  [ok] " + tracking);
        return tracking;
    }
}
