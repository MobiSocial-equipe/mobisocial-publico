package br.ufc.quixada.arquitetura.mobisocial.ride.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entidade JPA representando um agendamento de corrida (schema {@code rides}, ADR 03).
 */
@Entity
@Table(name = "rides", schema = "rides")
public class Ride {

    @Id
    private UUID id;

    @Column(name = "passenger_id", nullable = false)
    private UUID passengerId;

    @Column(name = "route_id", nullable = false)
    private UUID routeId;

    @Column(name = "shared_ride", nullable = false)
    private boolean sharedRide;

    @Column(name = "payment_method", nullable = false)
    private String paymentMethod;

    @Column(name = "status", nullable = false)
    private String status;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public Ride() {
    }

    public Ride(UUID id, UUID passengerId, UUID routeId, boolean sharedRide,
                String paymentMethod, String status, LocalDateTime createdAt) {
        this.id = id;
        this.passengerId = passengerId;
        this.routeId = routeId;
        this.sharedRide = sharedRide;
        this.paymentMethod = paymentMethod;
        this.status = status;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getPassengerId() {
        return passengerId;
    }

    public void setPassengerId(UUID passengerId) {
        this.passengerId = passengerId;
    }

    public UUID getRouteId() {
        return routeId;
    }

    public void setRouteId(UUID routeId) {
        this.routeId = routeId;
    }

    public boolean isSharedRide() {
        return sharedRide;
    }

    public void setSharedRide(boolean sharedRide) {
        this.sharedRide = sharedRide;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
