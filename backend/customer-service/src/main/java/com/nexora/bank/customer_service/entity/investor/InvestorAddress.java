package com.nexora.bank.customer_service.entity.investor;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "investor_address")
@Getter
@Setter
@NoArgsConstructor
public class InvestorAddress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", updatable = false, nullable = false)
    @Setter(AccessLevel.NONE)
    private Long id;

    @Column(name = "street_number", nullable = false)
    private String streetNumber;

    @Column(name = "street_name_1", nullable = false)
    private String streetName1;

    @Column(name = "street_name_2")
    private String streetName2;

    @Column(name = "city", nullable = false)
    private String city;

    @Column(name = "property_name")
    private String propertyName;

    @Column(name = "district", nullable = false)
    private String district;

    @Column(name = "post_code", nullable = false, length = 25)
    private String postCode;

    @OneToOne(fetch = FetchType.LAZY, cascade = {
            CascadeType.PERSIST, CascadeType.MERGE
    })
    @JoinColumn(name = "investor_id", nullable = false, unique = true)
    private Investor investor;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof InvestorAddress other)) return false;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
