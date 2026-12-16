package com.astrix.orderflow.inventory.service;

import com.astrix.orderflow.events.OrderCreatedEvent;
import com.astrix.orderflow.inventory.repository.InboxEventRepository;
import com.astrix.orderflow.inventory.repository.InventoryRepository;
import com.astrix.orderflow.inventory.repository.ReservationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/** Unit tests for inventory reservation idempotency and stock checks. */
class InventoryReservationServiceTest {
    private InventoryRepository inventory;
    private ReservationRepository reservations;
    private InboxEventRepository inbox;
    private InventoryReservationService service;

    @BeforeEach
    void setUp() {
        inventory = mock(InventoryRepository.class);
        reservations = mock(ReservationRepository.class);
        inbox = mock(InboxEventRepository.class);
        service = new InventoryReservationService(inventory, reservations, inbox);
    }

    @Test
    void reservesAllLinesAndStoresInboxMarker() {
        UUID eventId = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();
        UUID firstProduct = UUID.randomUUID();
        UUID secondProduct = UUID.randomUUID();
        when(inbox.existsById(eventId)).thenReturn(false);
        when(inventory.reserve(any(), anyInt())).thenReturn(1);

        service.reserve(new OrderCreatedEvent(eventId, orderId,
                List.of(new OrderCreatedEvent.Item(firstProduct, 2),
                        new OrderCreatedEvent.Item(secondProduct, 1)), Instant.now()));

        verify(inventory).reserve(firstProduct, 2);
        verify(inventory).reserve(secondProduct, 1);
        verify(reservations, times(2)).save(any());
        verify(inbox).save(any());
    }

    @Test
    void duplicateEventDoesNotReserveStockAgain() {
        UUID eventId = UUID.randomUUID();
        when(inbox.existsById(eventId)).thenReturn(true);

        service.reserve(new OrderCreatedEvent(eventId, UUID.randomUUID(),
                List.of(new OrderCreatedEvent.Item(UUID.randomUUID(), 1)), Instant.now()));

        verifyNoInteractions(inventory, reservations);
        verify(inbox, never()).save(any());
    }

    @Test
    void rejectsInsufficientStock() {
        UUID eventId = UUID.randomUUID();
        when(inbox.existsById(eventId)).thenReturn(false);
        when(inventory.reserve(any(), anyInt())).thenReturn(0);

        assertThrows(InventoryReservationService.InsufficientInventoryException.class,
                () -> service.reserve(new OrderCreatedEvent(eventId, UUID.randomUUID(),
                        List.of(new OrderCreatedEvent.Item(UUID.randomUUID(), 3)), Instant.now())));

        verify(inbox, never()).save(any());
    }
}
