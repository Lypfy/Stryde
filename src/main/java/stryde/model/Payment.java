package stryde.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import stryde.enums.PaymentMethod;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table( name = "payments" )
@Getter
@Setter
public class Payment implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long paymentId;
    private PaymentMethod paymentMethod;
    @Column(precision = 12, scale = 2)
    private BigDecimal amount;
    private LocalDateTime paymentDate;
    private boolean active;

    @OneToOne(mappedBy = "payment")
    private Order order;

}
