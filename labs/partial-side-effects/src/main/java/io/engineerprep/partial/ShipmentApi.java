package io.engineerprep.partial;

import org.springframework.stereotype.Component;

/**
 * The flaky third step. Times out on the first two calls, then succeeds.
 *
 * <p>Deterministic on purpose. A real shipment API fails unpredictably, which makes this bug intermittent in
 * production and impossible to study — you would see the duplicate charge once a fortnight and never
 * reproduce it. Pinning the failure to a counter turns a war story into an exercise, and the arithmetic of
 * "how many times did step two run" stays exact.
 */
@Component
public class ShipmentApi {

    static final int FAILURES_BEFORE_SUCCESS = 2;

    private int calls = 0;

    public String schedule(String orderId) {
        calls++;
        if (calls <= FAILURES_BEFORE_SUCCESS) {
            throw new IllegalStateException("shipment API timed out (call " + calls + ")");
        }
        return "SHIP-" + orderId;
    }

    public int calls() { return calls; }
}
