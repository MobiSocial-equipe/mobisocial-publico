package br.ufc.quixada.arquitetura.mobisocial.ride.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entidade JPA representando uma rota urbana planejada (schema {@code rides}, ADR 03).
 */
@Entity
@Table(name = "routes", schema = "rides")
public class Route {

    @Id
    private UUID id;

    @Column(name = "driver_id", nullable = false)
    private UUID driverId;

    @Column(name = "vehicle_id", nullable = false)
    private UUID vehicleId;

    @Column(name = "origin", nullable = false)
    private String origin;

    @Column(name = "intermediate_stops")
    private String intermediateStops;

    @Column(name = "destination", nullable = false)
    private String destination;

    @Column(name = "departure_time", nullable = false)
    private LocalDateTime departureTime;

    @Column(name = "max_seats", nullable = false)
    private int maxSeats;

    @Column(name = "occupied_seats", nullable = false)
    private int occupiedSeats;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    public Route() {
    }

    public Route(UUID id, UUID driverId, UUID vehicleId, String origin, String intermediateStops,
                 String destination, LocalDateTime departureTime, int maxSeats, int occupiedSeats) {
        this.id = id;
        this.driverId = driverId;
        this.vehicleId = vehicleId;
        this.origin = origin;
        this.intermediateStops = intermediateStops;
        this.destination = destination;
        this.departureTime = departureTime;
        this.maxSeats = maxSeats;
        this.occupiedSeats = occupiedSeats;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getDriverId() {
        return driverId;
    }

    public void setDriverId(UUID driverId) {
        this.driverId = driverId;
    }

    public UUID getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(UUID vehicleId) {
        this.vehicleId = vehicleId;
    }

    public String getOrigin() {
        return origin;
    }

    public void setOrigin(String origin) {
        this.origin = origin;
    }

    public String getIntermediateStops() {
        return intermediateStops;
    }

    public void setIntermediateStops(String intermediateStops) {
        this.intermediateStops = intermediateStops;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public LocalDateTime getDepartureTime() {
        return departureTime;
    }

    public void setDepartureTime(LocalDateTime departureTime) {
        this.departureTime = departureTime;
    }

    public int getMaxSeats() {
        return maxSeats;
    }

    public void setMaxSeats(int maxSeats) {
        this.maxSeats = maxSeats;
    }

    public int getOccupiedSeats() {
        return occupiedSeats;
    }

    public void setOccupiedSeats(int occupiedSeats) {
        this.occupiedSeats = occupiedSeats;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }
}
