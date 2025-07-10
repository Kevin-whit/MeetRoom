package com.bcs.meetroom.dtos;

import com.bcs.meetroom.models.BookingStatus;
import lombok.Data;

import java.time.LocalDateTime;
@Data
public class BookingDtoRequest {
    private String title;
    private String description;
    private String eventPlanner;
    private String reserveBy;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String roomId;
}
