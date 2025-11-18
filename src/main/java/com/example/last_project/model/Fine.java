package com.example.last_project.model;

import javax.persistence.*;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Entity
public class Fine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "loan_id")
    private Loan loan;

    @NotNull
    @DecimalMin("0.0")
    private BigDecimal amount;

    @NotNull
    private Boolean paid = false;

    // ===== геттеры/сеттеры =====

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Loan getLoan() {          // 👈 вот этого не хватало
        return loan;
    }

    public void setLoan(Loan loan) { // 👈
        this.loan = loan;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    // можно и getPaid(), и isPaid(). Я сделаю оба, чтобы компилятор точно отстал

    public Boolean getPaid() {
        return paid;
    }

    public boolean isPaid() {
        return Boolean.TRUE.equals(paid);
    }

    public void setPaid(Boolean paid) {
        this.paid = paid;
    }
}