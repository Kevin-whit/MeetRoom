package com.bcs.meetroom.controllers;

import com.bcs.meetroom.dtos.RoomDTO;
import com.bcs.meetroom.models.Room;
import com.bcs.meetroom.services.RoomService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api/rooms")
public class RoomController {
    private final RoomService roomservice;

    // POST /api/rooms
    @PostMapping
    public ResponseEntity<Room> createRoom(@RequestBody RoomDTO roomDTO, @RequestPart("images")List<MultipartFile> images) throws IOException {
        return new ResponseEntity<>(roomservice.createRoom(roomDTO, images), HttpStatus.CREATED);
    }
    // GET /api/rooms
    @GetMapping
    public  ResponseEntity<List<Room>> getAllRooms() {
        return ResponseEntity.ok(roomservice.getAllRooms());
    }

    // GET /api/rooms/available
    @GetMapping("/available")
    public  ResponseEntity<List<Room>> findAvailableRooms(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end,
            @RequestParam(defaultValue = "1") int minCapacity,
            @RequestParam(required = false) List<String> equipments
            ){
        if (equipments == null) equipments = Collections.emptyList();

        return  ResponseEntity.ok(roomservice.findAvailableRooms(start, end, minCapacity, equipments));
    }

    // DELETE /api/rooms/:id
    @DeleteMapping("/{id}")
    public void removeRoom (@PathVariable String id) {
        roomservice.deleteTheRoomById(id);
    }

    // PUT /api/rooms/:id
    @PutMapping("/{id}")
    public Room updateRoom(@PathVariable String id, @RequestBody RoomDTO roomDTO , @RequestPart("images") List<MultipartFile> images ) throws IOException {
        return roomservice.updateTheRoom(id, roomDTO, images);
    }

    // GET /api/rooms/:id
    @GetMapping("/{id}")
    public  Room getRoomById(@PathVariable String id){
        return roomservice.findRoomById(id);
    }
    // /api/rooms/scheduled
    @GetMapping("/scheduled")
    public List<Room> getAllRoomsScheduled(@RequestParam LocalDate date) {
        return roomservice.occupiedRoomsForTheDay(date);
    }
}
