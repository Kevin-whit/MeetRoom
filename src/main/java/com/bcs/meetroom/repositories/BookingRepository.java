package com.bcs.meetroom.repositories;

import com.bcs.meetroom.models.Booking;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
@Repository
public interface BookingRepository extends MongoRepository<Booking, String> {
    @Query(
            "{ $and :  ["
            + "{'roomId' :  ?0},"
            + "{ 'bookingStatus' : 'CONFIRMED'},"
            + "{ $or :  ["
                    + " { $and :  [{'start_time' : {$lte :  ?1}}, {'end_time' :  {$gte :  ?1} }]},"
                    + " { $and :  [{'start_time' : {$lte :  ?2}}, {'end_time' :  {$gte :  ?2} }]},"
                    + " { $and :  [{'start_time' : {$gte :  ?1}}, {'end_time' :  {$lte :  ?2} }]}"
                    + "]}"
           + "] }"
    )
    List<Booking> findConflictingBookings(String roomId, LocalDateTime starTime, LocalDateTime endTime);

    @Query("{'roomId' :  ?0, 'bookingStatus': 'CONFIRMED'}")
    List<Booking> findByRoomId (String roomId);

    @Query("{'start_time' :  ?0, 'end_time': ?1 ,'bookingStatus': 'CONFIRMED'}")
    List<Booking> findBookingByBookingStatusAndStartTimeAndEndTime(LocalDateTime start, LocalDateTime end);



}
