package com.bcs.meetroom.models;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;

@Document(collection = "bookings")
@Data
public class Booking {
    @Id
    private String bookingId;
    private String title;
    private String description;
    private String eventPlanner;
    private String reserveBy;
    @Field("start_time")
    private LocalDateTime startTime;
    @Field("end_time")
    private LocalDateTime endTime;
    private BookingStatus bookingStatus = BookingStatus.CANCELLED;
    private String roomId;
}
