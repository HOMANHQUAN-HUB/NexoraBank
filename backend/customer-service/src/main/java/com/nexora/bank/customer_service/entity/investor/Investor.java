package com.nexora.bank.customer_service.entity.investor;

import com.nexora.bank.customer_service.entity.common.DateAuditable;
import com.nexora.bank.customer_service.enums.investor.ContactMethod;
import com.nexora.bank.customer_service.enums.common.Gender;
import com.nexora.bank.customer_service.enums.investor.Status;
import com.nexora.bank.customer_service.enums.investor.Title;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "investor")
@Getter
@Setter
@NoArgsConstructor
public class Investor extends DateAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", updatable = false, nullable = false)
    @Setter(AccessLevel.NONE)
    private Long id;

    @Column(name = "given_name", nullable = false, length = 50)
    private String givenName;

    @Column(name = "surname", nullable = false, length = 50)
    private String surname;

    @Column(name = "dob", nullable = false)
    private LocalDate dateOfBirth;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private Status status;

    @Enumerated(EnumType.STRING)
    @Column(name = "title", nullable = false)
    private Title title;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender", nullable = false)
    private Gender gender;

    @Column(name = "retirement_age", nullable = false, length = 3)
    private Integer retirementAge;

    @Column(name = "tfn", nullable = false, length = 9)
    private String taxFileNumber;

    @Column(name = "email", nullable = false)
    private String email;

    @Column(name = "primary_phone", nullable = false, length = 25)
    private String primaryPhone;

    @Enumerated(EnumType.STRING)
    @Column(name = "best_contact_method", nullable = false)
    private ContactMethod preferredContactMethod;

    @Enumerated(EnumType.STRING)
    @Column(name = "next_contact_method", nullable = false)
    private ContactMethod nextBestContactMethod;

    @Column(name = "mobile", nullable = false, length = 25)
    private String mobile;

    @Column(name = "second_phone", nullable = false, length = 25)
    private String secondaryPhone;

    @OneToMany(mappedBy = "investor", fetch = FetchType.LAZY)
    private List<InvestorAccount> investorAccounts;

    @OneToOne(mappedBy = "investor", fetch = FetchType.LAZY)
    private InvestorAddress investorAddress;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Investor other)) return false;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
