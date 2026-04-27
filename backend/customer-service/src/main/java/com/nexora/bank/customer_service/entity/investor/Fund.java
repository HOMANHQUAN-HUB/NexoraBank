package com.nexora.bank.customer_service.entity.investor;

import com.nexora.bank.customer_service.enums.common.Status;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "fund")
@Getter
@Setter
@NoArgsConstructor
public class Fund {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", updatable = false, nullable = false, length = 20)
    @Setter(AccessLevel.NONE)
    private Long id;

    @Column(name = "entity_id", nullable = false, length = 20)
    private String entityId;

    @Column(name = "fund_name", nullable = false, length = 100)
    private String fundName;

    @Enumerated(EnumType.STRING)
    @Column(name = "fund_staus", nullable = false)
    private Status fundStatus;

    @Column(name = "short_code", nullable = false, length = 10)
    private String shortCode;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Fund other)) return false;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
