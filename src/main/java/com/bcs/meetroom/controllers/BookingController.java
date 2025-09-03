package com.bcs.meetroom.controllers;

import com.bcs.meetroom.dtos.BookingDtoRequest;
import com.bcs.meetroom.models.Booking;
import com.bcs.meetroom.services.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {
    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    private final BookingService bookingService;

    // GET /api/bookings
    @GetMapping
    public List<Booking> findBookings(){
        return this.bookingService.getBookings();
    }


    // POST /api/bookings
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Booking> createRoom(@RequestBody BookingDtoRequest bookingDtoRequest){
        return new ResponseEntity<>(bookingService.createBooking(bookingDtoRequest), HttpStatus.CREATED);
    }

    // DELETE /api/bookings/:id
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> canceledBooking(@PathVariable("id") String id){
        bookingService.canceledBooking(id);
        return ResponseEntity.noContent().build();
    }


    // DELETE /api/bookings/rooms/:roomId
    @GetMapping("/rooms/{roomId}")
    public  ResponseEntity<List<Booking>> getBookingsForRoom(@PathVariable("roomId") String roomId){
        return ResponseEntity.ok(bookingService.getBookingsByRoom(roomId));
    }

    // PUT /api/bookings/:bookingId
    @PutMapping("/{bookingId}")
    public Booking updateBooking(@PathVariable("bookingId") String bookingId, @RequestBody BookingDtoRequest bookingDtoRequest) {
        return bookingService.changeBookingInformation(bookingId, bookingDtoRequest);
    }

}
