package com.bcs.meetroom.services;

import com.bcs.meetroom.dtos.RoomDTO;
import com.bcs.meetroom.exceptions.ResourceNotFoundException;
import com.bcs.meetroom.models.Booking;
import com.bcs.meetroom.models.Room;
import com.bcs.meetroom.repositories.BookingRepository;
import com.bcs.meetroom.repositories.RoomRepository;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RoomService {
    private  final RoomRepository roomRepository;
    private final BookingRepository bookingRepository;

    public Room createRoom (RoomDTO roomDTO, List<MultipartFile> images) throws IOException {
        Room room = new Room();
        room.setName(roomDTO.getName());
        room.setCapacity(roomDTO.getCapacity());
        room.setPlace(roomDTO.getPlace());
        room.setEquipments(roomDTO.getEquipments());

        List<String> pathImages = new ArrayList<>();
        for (MultipartFile image : images) {
            String name = image.getOriginalFilename();
            String uri = "/uploads/" + name;
            File file = new File(uri);
            image.transferTo(file);
            pathImages.add(uri);
        }
        room.setImagesPath(pathImages);

        return roomRepository.save(room);
    }

    public List<Room> getAllRooms(){
        return roomRepository.findAll();
    }

    public List<Room>  findAvailableRooms(LocalDateTime start, LocalDateTime end, int minCapacity, List<String> requiredEquipments){
        List<Room> suitableRooms = roomRepository.findAvailableRooms(minCapacity, requiredEquipments);
        return suitableRooms.stream()
                .filter(room -> isRoomAvailable(room.getRoomId(), start, end))
                .collect(Collectors.toList());
    }

    private boolean isRoomAvailable(String roomId, LocalDateTime start, LocalDateTime end) {
        return bookingRepository.findConflictingBookings(roomId, start, end).isEmpty();
    }

    public Room findRoomById(String roomId) {
        return roomRepository.findById(roomId).orElseThrow();
    }

    public void deleteTheRoomById(String id) {
            Optional<Room> room = Optional.ofNullable(roomRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Room cannot found !")));
            if (room.isPresent()) roomRepository.deleteById(id);

    }

    public Room updateTheRoom(String roomId, RoomDTO roomDTO, List<MultipartFile> images) throws IOException {
            Room room = roomRepository.findById(roomId).orElseThrow();
            room.setName(roomDTO.getName());
            room.setCapacity(roomDTO.getCapacity());
            room.setPlace(roomDTO.getPlace());
            room.setEquipments(roomDTO.getEquipments());

            List<String> pathImages = new ArrayList<>();
            for (MultipartFile image : images) {
                String name = image.getOriginalFilename();
                String uri = "/uploads/" + name;
                File file = new File(uri);
                image.transferTo(file);
                pathImages.add(uri);
            }
            room.setImagesPath(pathImages);

            return roomRepository.save(room);
    }

    public List<Room> occupiedRoomsForTheDay(@NonNull LocalDate date) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.atTime(23,59,59);
        List<Booking> bookings = bookingRepository.findBookingByBookingStatusAndStartTimeAndEndTime(start, end);
        List<String> roomsId = bookings.stream().map(Booking::getRoomId).toList();

        return roomRepository.findAllById(roomsId);
    }

}
