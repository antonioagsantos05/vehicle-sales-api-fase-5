package br.com.fiap.vehicles.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity @Table(name="vehicles")
public class Vehicle {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private String brand;
    @Column(nullable=false) private String model;
    @Column(name="manufacture_year",nullable=false) private Integer year;
    @Column(nullable=false) private String color;
    @Column(nullable=false,precision=14,scale=2) private BigDecimal price;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private VehicleStatus status=VehicleStatus.AVAILABLE;
    @Column(name="created_at",nullable=false) private Instant createdAt;
    @Column(name="updated_at",nullable=false) private Instant updatedAt;
    protected Vehicle() {}
    public Vehicle(String brand,String model,Integer year,String color,BigDecimal price){this.brand=brand;this.model=model;this.year=year;this.color=color;this.price=price;}
    @PrePersist void create(){createdAt=updatedAt=Instant.now();} @PreUpdate void touch(){updatedAt=Instant.now();}
    public void update(String brand,String model,Integer year,String color,BigDecimal price){if(brand!=null)this.brand=brand;if(model!=null)this.model=model;if(year!=null)this.year=year;if(color!=null)this.color=color;if(price!=null)this.price=price;}
    public void reserve(){status=VehicleStatus.RESERVED;} public void release(){status=VehicleStatus.AVAILABLE;} public void sell(){status=VehicleStatus.SOLD;}
    public Long getId(){return id;} public String getBrand(){return brand;} public String getModel(){return model;} public Integer getYear(){return year;} public String getColor(){return color;} public BigDecimal getPrice(){return price;} public VehicleStatus getStatus(){return status;} public Instant getCreatedAt(){return createdAt;} public Instant getUpdatedAt(){return updatedAt;}
}
