package br.com.fiap.vehicles.domain;

import jakarta.persistence.*;
import java.time.*;

@Entity @Table(name="buyers")
public class Buyer {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="full_name", nullable=false) private String fullName;
    @Column(nullable=false, unique=true, length=11) private String cpf;
    @Column(nullable=false, unique=true) private String email;
    @Column(nullable=false) private String phone;
    @Column(name="birth_date", nullable=false) private LocalDate birthDate;
    @Column(name="address_street", nullable=false) private String addressStreet;
    @Column(name="address_number", nullable=false) private String addressNumber;
    @Column(name="address_city", nullable=false) private String addressCity;
    @Column(name="address_state", nullable=false, length=2) private String addressState;
    @Column(name="address_zip_code", nullable=false, length=8) private String addressZipCode;
    @Column(name="created_at", nullable=false) private Instant createdAt;
    @Column(name="updated_at", nullable=false) private Instant updatedAt;
    protected Buyer() {}
    public Buyer(String fullName,String cpf,String email,String phone,LocalDate birthDate,String street,String number,String city,String state,String zip){this.fullName=fullName;this.cpf=cpf;this.email=email;this.phone=phone;this.birthDate=birthDate;this.addressStreet=street;this.addressNumber=number;this.addressCity=city;this.addressState=state;this.addressZipCode=zip;}
    @PrePersist void create(){createdAt=updatedAt=Instant.now();} @PreUpdate void update(){updatedAt=Instant.now();}
    public Long getId(){return id;} public String getFullName(){return fullName;} public String getCpf(){return cpf;} public String getEmail(){return email;} public String getPhone(){return phone;} public LocalDate getBirthDate(){return birthDate;} public String getAddressStreet(){return addressStreet;} public String getAddressNumber(){return addressNumber;} public String getAddressCity(){return addressCity;} public String getAddressState(){return addressState;} public String getAddressZipCode(){return addressZipCode;} public Instant getCreatedAt(){return createdAt;} public Instant getUpdatedAt(){return updatedAt;}
}
