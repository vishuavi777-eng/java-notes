package com.vishwambhar.design;

import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.function.Supplier;

// Fixed-size lab model. No payment provider; fee returned at exit.
public final class ParkingLot {
    public enum Size { SMALL, LARGE }
    public record Vehicle(String plate,Size size) {
        public Vehicle {
            if(plate==null || plate.isBlank() || size==null) throw new IllegalArgumentException();
        }
    }
    public record Spot(int id,Size size) {}
    public record Ticket(UUID id,Vehicle vehicle,Spot spot,Instant entered) {}
    public record Receipt(UUID ticketId,long feeMinorUnits) {}
    public interface SelectionPolicy { Spot select(List<Spot> compatible); }
    public interface PricingPolicy { long fee(Duration duration); }
    public static long hourlyFee(Duration duration,long perHour) {
        if(duration.isNegative() || perHour<0) throw new IllegalArgumentException();
        long hours=duration.toHours();
        if(!duration.minusHours(hours).isZero()) hours=Math.addExact(hours,1);
        return Math.multiplyExact(hours,perHour);
    }

    private final List<Spot> spots;
    private final Map<UUID,Ticket> open=new HashMap<>();
    private final Set<String> vehicles=new HashSet<>();
    private final Set<Integer> occupied=new HashSet<>();
    private final SelectionPolicy selection;
    private final PricingPolicy pricing;
    private final Supplier<Instant> now;

    public ParkingLot(List<Spot> spots,SelectionPolicy selection,PricingPolicy pricing,Supplier<Instant> now) {
        this.spots=List.copyOf(spots);this.selection=Objects.requireNonNull(selection);
        this.pricing=Objects.requireNonNull(pricing);this.now=Objects.requireNonNull(now);
        Set<Integer> ids=new HashSet<>();
        for(Spot spot:spots) if(spot.id()<=0 || spot.size()==null || !ids.add(spot.id()))
            throw new IllegalArgumentException("Invalid spot");
    }
    public synchronized Ticket enter(Vehicle vehicle) {
        Objects.requireNonNull(vehicle);
        if(vehicles.contains(vehicle.plate())) throw new IllegalStateException("Already parked");
        List<Spot> compatible=spots.stream().filter(s -> !occupied.contains(s.id()) &&
            s.size().ordinal()>=vehicle.size().ordinal()).toList();
        if(compatible.isEmpty()) throw new IllegalStateException("No compatible spot");
        Spot selected=selection.select(compatible);
        if(selected==null || !compatible.contains(selected)) throw new IllegalStateException("Invalid selection");
        Ticket ticket=new Ticket(UUID.randomUUID(),vehicle,selected,now.get());
        open.put(ticket.id(),ticket);vehicles.add(vehicle.plate());occupied.add(selected.id());
        return ticket;
    }
    public synchronized Receipt exit(UUID ticketId) {
        Ticket ticket=open.get(ticketId);
        if(ticket==null) throw new IllegalStateException("Unknown or closed ticket");
        Duration duration=Duration.between(ticket.entered(),now.get());
        if(duration.isNegative()) throw new IllegalStateException("Clock moved backwards");
        long fee=pricing.fee(duration);
        if(fee<0) throw new IllegalStateException("Invalid fee");
        open.remove(ticketId);vehicles.remove(ticket.vehicle().plate());occupied.remove(ticket.spot().id());
        return new Receipt(ticketId,fee);
    }
    public synchronized int occupiedCount() { return occupied.size(); }
}
