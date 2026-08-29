package io.engineerprep.partial;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * A charge against a customer. The external state this lab is about.
 *
 * <p>Note what is NOT here: any notion of which task run produced it. That absence is the bug — a second run
 * of step two has no way to discover that the first one already charged this order, because nothing written
 * here identifies the attempt. The fix begins by giving this row an identity that a retry can recognise.
 */
@Entity
@Table(name = "payments")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String orderId;
    private long amountCents;

    protected Payment() { }

    public Payment(String orderId, long amountCents) {
        this.orderId = orderId;
        this.amountCents = amountCents;
    }

    public Long getId() { return id; }
    public String getOrderId() { return orderId; }
    public long getAmountCents() { return amountCents; }
}
