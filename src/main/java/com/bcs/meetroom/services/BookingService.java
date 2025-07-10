package com.bcs.meetroom.services;

import com.bcs.meetroom.dtos.BookingDtoRequest;
import com.bcs.meetroom.exceptions.ConflictException;
import com.bcs.meetroom.models.Booking;
import com.bcs.meetroom.models.BookingStatus;
import com.bcs.meetroom.models.Room;
import com.bcs.meetroom.repositories.BookingRepository;
import com.bcs.meetroom.repositories.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BookingService {
    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    @Transactional
    public Booking createBooking(BookingDtoRequest bookingDto) {
        validatesBookingDates(bookingDto.getStartTime(), bookingDto.getEndTime());
        roomRepository.findById(bookingDto.getRoomId())
                .orElseThrow(() -> new ResourceNotFoundException("Room not found !"));

        List<Booking> areExistingBooking = bookingRepository.findConflictingBookings(
           bookingDto.getRoomId(),
           bookingDto.getStartTime(),
           bookingDto.getEndTime()
        );

        if (!areExistingBooking.isEmpty()) {
            throw new ConflictException("Booking are already exist !");
        }

        Booking booking = new Booking();
        booking.setTitle(bookingDto.getTitle());
        booking.setRoomId(bookingDto.getRoomId());
        booking.setDescription(bookingDto.getDescription());
        booking.setReserveBy(bookingDto.getReserveBy());
        booking.setEventPlanner(bookingDto.getEventPlanner());
        booking.setStartTime(bookingDto.getStartTime());
        booking.setEndTime(bookingDto.getEndTime());
        booking.setBookingStatus(BookingStatus.CONFIRMED);

        return bookingRepository.save(booking);
    }

    private void validatesBookingDates(LocalDateTime start, LocalDateTime end) {
      if (end.isBefore(start)){
          throw new IllegalArgumentException("The end must be after start");
      }
      if (start.isBefore(LocalDateTime.now())){
          throw new IllegalArgumentException("Booking must be in the future");
      }
    }

    public void canceledBooking(String id){
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        booking.setBookingStatus(BookingStatus.CANCELLED);

        bookingRepository.save(booking);

    }

    public List<Booking> getBookingsByRoom(String roomId) {
        return bookingRepository.findByRoomId(roomId);
    }
}
