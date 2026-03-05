package br.com.rian.digital_bank_api.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "accounts")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String agency;

    private String accountNumber;

    private String digit;

    private double balance;

    @Enumerated(EnumType.STRING)
    private AccountTypes accountTypes;

    @CreationTimestamp
    @Column(name = "date_registration", updatable = false)
    private LocalDateTime registrationDate;

    @OneToOne
    @JoinColumn(name = "user_id")
    @JsonBackReference
    private User user;
}
