package io.engineerprep.partial;

import org.springframework.stereotype.Service;

/**
 * The retry loop. Eleven lines, no dependencies, and the entire bug.
 *
 * <p>It does the obvious thing: run the task, and if it throws, run the task again. That is what almost
 * every agent framework's retry does, what a Kubernetes job restart does, and what a developer writes in
 * five minutes when a flaky API starts paging them. It is correct for a task that reads. It is wrong for a
 * task that writes, and nothing in the shape of the code says which kind it is holding.
 *
 * <p>The retry restarts the PLAN, not the ATTEMPT. Steps one and two already completed; the runner cannot
 * know that, because completing a step leaves no record anywhere it can read. So it begins again at step
 * one, and step two charges the customer a second time on its way back to the step that actually failed.
 *
 * <p>THIS CLASS IS THE EXERCISE. The fix belongs here and in what {@link OrderTask#charge} records — see the
 * README. Do not start by making the shipment API more reliable: a step that never fails is not a fix, it is
 * a longer wait for the same incident.
 */
@Service
public class TaskRunner {

    static final int MAX_ATTEMPTS = 3;

    private final OrderTask task;

    public TaskRunner(OrderTask task) {
        this.task = task;
    }

    public String run(String orderId, long amountCents) {
        RuntimeException last = null;
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            System.out.println("attempt " + attempt);
            try {
                task.validate(orderId);
                task.charge(orderId, amountCents);
                return task.ship(orderId);
            } catch (RuntimeException e) {
                last = e;
                System.out.println("  step 3  FAILED: " + e.getMessage() + "  -> retrying the whole task");
            }
        }
        throw last;
    }
}
