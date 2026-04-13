package com.nexora.bank.auth_service.entity;

import com.nexora.bank.auth_service.entity.common.DateAuditable;
import com.nexora.bank.auth_service.enums.Gender;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "user_profiles")
@Getter
@Setter
@NoArgsConstructor
public class UserProfile extends DateAuditable {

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

    @Column(name = "phone", nullable = false, unique = true, length = 15)
    private String phone;

    @Column(name = "address")
    private String address;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender", nullable = false)
    private Gender gender;

    @OneToOne(mappedBy = "userProfile", fetch = FetchType.LAZY)
    private User user;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UserProfile other)) return false;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    public static UserProfile of(String givenName, String surname, LocalDate dateOfBirth, String phone, String address, Gender gender) {
        UserProfile userProfile = new UserProfile();

        userProfile.givenName = givenName;
        userProfile.surname = surname;
        userProfile.dateOfBirth = dateOfBirth;
        userProfile.phone = phone;
        userProfile.address = address;
        userProfile.gender = gender;

        return userProfile;
    }
}
