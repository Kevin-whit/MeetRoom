package com.bcs.meetroom.dtos;

import com.bcs.meetroom.models.Views;
import lombok.Data;

import java.util.List;
@Data
public class RoomDTO {
    private String roomId;
    private int capacity;
    private String name;
    private List<String> equipments;
    private String place;
}
