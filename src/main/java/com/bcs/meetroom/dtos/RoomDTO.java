package com.bcs.meetroom.dtos;

import com.bcs.meetroom.models.Views;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

public class RoomDTO {
    private int capacity;
    private String name;
    private List<String> equipments;
    private String place;


    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setEquipments(List<String> equipments) {
        this.equipments = equipments;
    }

    public void setPlace(String place) {
        this.place = place;
    }



    public int getCapacity() {
        return capacity;
    }

    public String getName() {
        return name;
    }

    public List<String> getEquipments() {
        return equipments;
    }

    public String getPlace() {
        return place;
    }
}
