package com.bcs.meetroom.models;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

@Data
@Document(collection = "rooms")
public class Room {
    @Id
    private String roomId;
    private int capacity;
    private String name;
    private List<String> equipments = new ArrayList<>();
    private StateRoom stateRoom = StateRoom.AVAILABLE;
    private List<String> imagesPath;
    private String place;
}
