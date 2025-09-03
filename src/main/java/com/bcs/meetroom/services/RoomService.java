package com.bcs.meetroom.services;

import com.bcs.meetroom.dtos.RoomDTO;
import com.bcs.meetroom.exceptions.ResourceNotFoundException;
import com.bcs.meetroom.models.Booking;
import com.bcs.meetroom.models.Image;
import com.bcs.meetroom.models.Room;
import com.bcs.meetroom.repositories.BookingRepository;
import com.bcs.meetroom.repositories.ImageRepository;
import com.bcs.meetroom.repositories.RoomRepository;
import lombok.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class RoomService {
    @Value("${file.upload-dir}")
    private String uploadDir = "uploads";
    private  final RoomRepository roomRepository;
    private final BookingRepository bookingRepository;
    private final ImageRepository imageRepository;
    public RoomService(RoomRepository roomRepository, BookingRepository bookingRepository, ImageRepository imageRepository) {
        this.roomRepository = roomRepository;
        this.bookingRepository = bookingRepository;
        this.imageRepository = imageRepository;
    }

    public String storeImage(MultipartFile file) throws IOException {
        Path uploadPath = Paths.get("uploads", file.getOriginalFilename());
        if(!Files.exists(uploadPath)){
            Files.createDirectories(uploadPath);
        }

            String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
            Path filePath = Paths.get("uploads", fileName);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
            return "uploads/" + fileName;
    }

    public Room createRoom (RoomDTO roomDTO, List<MultipartFile> images) throws IOException {
        Room room = new Room();
        room.setName(roomDTO.getName());
        room.setCapacity(roomDTO.getCapacity());
        room.setPlace(roomDTO.getPlace());
        room.setEquipments(roomDTO.getEquipments());

        List<String> pathImages = new ArrayList<>();
        for (MultipartFile image : images) {
            String uri = storeImage(image);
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
            Room rooms = roomRepository.findById(roomId).orElseThrow();
            rooms.setName(roomDTO.getName());
            rooms.setCapacity(roomDTO.getCapacity());
            rooms.setPlace(roomDTO.getPlace());
            rooms.setEquipments(roomDTO.getEquipments());

            List<String> listImages = new ArrayList<>();
            for (MultipartFile image : images) {
                String uri = storeImage(image);
                listImages.add(uri);
            }
            rooms.setImagesPath(listImages);

            return roomRepository.save(rooms);
    }

    public List<Room> occupiedRoomsForTheDay(@NonNull LocalDate date) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.atTime(23,59,59);
        List<Booking> bookings = bookingRepository.findBookingByBookingStatusAndStartTimeAndEndTime(start, end);
        List<String> roomsId = bookings.stream().map(Booking::getRoomId).toList();

        return roomRepository.findAllById(roomsId);
    }

}
