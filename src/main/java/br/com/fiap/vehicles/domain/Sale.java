package br.com.fiap.vehicles.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="sales")
public class Sale {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="vehicle_id") private Vehicle vehicle;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="buyer_id") private Buyer buyer;
    @Column(name="active_vehicle_id",unique=true) private Long activeVehicleId;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private SaleStatus status;
    @Column(name="reservation_code",nullable=false,unique=true) private String reservationCode;
    @Column(name="payment_code",unique=true) private String paymentCode;
    @Column(name="reserved_at",nullable=false) private Instant reservedAt;
    @Column(name="reservation_expires_at",nullable=false) private Instant reservationExpiresAt;
    @Column(name="paid_at") private Instant paidAt;
    @Column(name="completed_at") private Instant completedAt;
    @Column(name="canceled_at") private Instant canceledAt;
    @Column(name="created_at",nullable=false) private Instant createdAt;
    @Column(name="updated_at",nullable=false) private Instant updatedAt;
    protected Sale() {}
    public Sale(Vehicle vehicle,Buyer buyer,String code,Instant now,Instant expires){this.vehicle=vehicle;this.buyer=buyer;this.activeVehicleId=vehicle.getId();this.status=SaleStatus.RESERVED;this.reservationCode=code;this.reservedAt=now;this.reservationExpiresAt=expires;}
    @PrePersist void create(){createdAt=updatedAt=Instant.now();} @PreUpdate void touch(){updatedAt=Instant.now();}
    public void paymentPending(String code){paymentCode=code;status=SaleStatus.PAYMENT_PENDING;} public void paid(Instant now){status=SaleStatus.PAID;paidAt=now;} public void complete(Instant now){status=SaleStatus.COMPLETED;completedAt=now;activeVehicleId=null;} public void cancel(Instant now){status=SaleStatus.CANCELED;canceledAt=now;activeVehicleId=null;} public void expire(){status=SaleStatus.EXPIRED;activeVehicleId=null;}
    public Long getId(){return id;} public Vehicle getVehicle(){return vehicle;} public Buyer getBuyer(){return buyer;} public SaleStatus getStatus(){return status;} public String getReservationCode(){return reservationCode;} public String getPaymentCode(){return paymentCode;} public Instant getReservedAt(){return reservedAt;} public Instant getReservationExpiresAt(){return reservationExpiresAt;} public Instant getPaidAt(){return paidAt;} public Instant getCompletedAt(){return completedAt;} public Instant getCanceledAt(){return canceledAt;} public Instant getCreatedAt(){return createdAt;} public Instant getUpdatedAt(){return updatedAt;}
}
