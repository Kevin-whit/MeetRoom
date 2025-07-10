package com.bcs.meetroom.controllers;

import com.bcs.meetroom.dtos.BookingDtoRequest;
import com.bcs.meetroom.dtos.RoomDTO;
import com.bcs.meetroom.models.Booking;
import com.bcs.meetroom.models.Room;
import com.bcs.meetroom.services.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/bookings")
public class BookingController {
    private final BookingService bookingService;

    // POST /api/bookings
    @PostMapping
    public ResponseEntity<Booking> createRoom(@Validated @RequestBody BookingDtoRequest bookingDtoRequest){
        return new ResponseEntity<>(bookingService.createBooking(bookingDtoRequest), HttpStatus.CREATED);
    }

    // DELETE /api/bookings/:id
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> canceledBooking(@PathVariable String id){
        bookingService.canceledBooking(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/room/{roomId}")
    public  ResponseEntity<List<Booking>> getBookingsForRoom(@PathVariable String roomId){
        return ResponseEntity.ok(bookingService.getBookingsByRoom(roomId));
    }
}
