package com.bolsopass.inventory.service;

import com.bolsopass.inventory.domain.ReservaExpiradaEvent;
import com.bolsopass.inventory.domain.Reservation;
import com.bolsopass.inventory.domain.Seat;
import com.bolsopass.inventory.domain.SeatInventory;
import com.bolsopass.inventory.domain.SeatAlreadyReservedException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Clock;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class InventoryService {

    public static final UUID DEFAULT_EVENT_ID = UUID.fromString("3fa85f64-5717-4562-b3fc-2c963f66afa6");

    private final Map<UUID, SeatInventory> inventoriesByEvent = new ConcurrentHashMap<>();
    private final Map<UUID, Reservation> reservationsIndex = new ConcurrentHashMap<>();
    private final RedisTemplate<String, String> redisTemplate;
    private Clock clock = Clock.systemUTC();

    public InventoryService(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
        SeatInventory defaultInventory = getOrCreateInventory(DEFAULT_EVENT_ID);
        for (int i = 1; i <= 20; i++) {
            defaultInventory.registerSeat("A-" + i, "Pista Premium", 38500L);
            defaultInventory.registerSeat("B-" + i, "Cadeira Coberta", 35000L);
        }
    }

    public void setClock(Clock clock) {
        this.clock = clock;
        inventoriesByEvent.values().forEach(inv -> inv.setClock(clock));
    }

    public SeatInventory getOrCreateInventory(UUID eventId) {
        return inventoriesByEvent.computeIfAbsent(eventId, id -> new SeatInventory(id, clock));
    }

    public Seat registerSeat(UUID eventId, String seatId, String section, long priceCents) {
        return getOrCreateInventory(eventId).registerSeat(seatId, section, priceCents);
    }

    public Reservation allocateSeat(UUID eventId, String seatId, UUID userId) {
        SeatInventory inventory = getOrCreateInventory(eventId);
        try {
            inventory.getSeatOrThrow(seatId);
        } catch (IllegalArgumentException ex) {
            inventory.registerSeat(seatId, "Setor Geral", 38500L);
        }

        String lockKey = "seat-lock:" + eventId + ":" + seatId;
        ValueOperations<String, String> values = redisTemplate.opsForValue();
        Boolean acquired = values.setIfAbsent(lockKey, userId.toString(), Duration.ofSeconds(600));
        if (Boolean.TRUE != acquired) {
            throw new SeatAlreadyReservedException(seatId);
        }

        try {
            Reservation reservation = inventory.reserveSeat(seatId, userId);
            reservationsIndex.put(reservation.getReservationId(), reservation);
            return reservation;
        } catch (RuntimeException ex) {
            redisTemplate.delete(lockKey);
            throw ex;
        }
    }

    public Reservation getReservationOrThrow(UUID reservationId) {
        Reservation reservation = reservationsIndex.get(reservationId);
        if (reservation == null) {
            throw new IllegalArgumentException("Reservation not found: " + reservationId);
        }
        return reservation;
    }

    public void confirmReservation(UUID reservationId) {
        Reservation reservation = getReservationOrThrow(reservationId);
        try {
            getOrCreateInventory(reservation.getEventId()).confirmReservationPayment(reservationId);
            redisTemplate.delete("seat-lock:" + reservation.getEventId() + ":" + reservation.getSeatId());
        } catch (RuntimeException ex) {
            redisTemplate.delete("seat-lock:" + reservation.getEventId() + ":" + reservation.getSeatId());
            throw ex;
        }
    }

    public void cancelReservation(UUID reservationId) {
        Reservation reservation = getReservationOrThrow(reservationId);
        getOrCreateInventory(reservation.getEventId()).cancelReservation(reservationId);
        redisTemplate.delete("seat-lock:" + reservation.getEventId() + ":" + reservation.getSeatId());
    }

    public List<ReservaExpiradaEvent> expireAllOverdue() {
        List<ReservaExpiradaEvent> expiredEvents = inventoriesByEvent.values().stream()
                .flatMap(inv -> inv.expireOverdueReservations().stream())
                .toList();
        expiredEvents.forEach(event -> redisTemplate.delete(
                "seat-lock:" + event.eventId() + ":" + event.seatId()
        ));
        return expiredEvents;
    }
}

