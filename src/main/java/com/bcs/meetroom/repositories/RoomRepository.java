package com.bcs.meetroom.repositories;

import com.bcs.meetroom.models.Room;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
public interface RoomRepository extends MongoRepository<Room, String> {
    @Query("{'capacity' : {$gte : ?0}, 'equipments' : {$all :  ?1 } }")
    List<Room> findAvailableRooms(int minCapacity, List<String> requiredEquipments);

    //List<Room> findOccupiedRoomsByDay();
}
