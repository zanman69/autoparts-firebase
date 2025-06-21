package com.example.vaadindashboard.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "wp_zbs_contacts")
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID", nullable = false, insertable = false, updatable = false, columnDefinition = "BIGINT UNSIGNED")
    private Long id;
    
    @Column(name = "zbsc_fname", nullable = false)
    private String firstName;
    
    @Column(name = "zbsc_lname", nullable = false)
    private String lastName;
    
    @Column(name = "zbsc_email", unique = true)
    private String email;
    
    @Column(name = "zbsc_mobtel")
    private String phone;
    
    // No back reference to backorders as we're using a legacy table
    
    @Transient
    public String getFullName() {
        return firstName + " " + lastName;
    }
}
