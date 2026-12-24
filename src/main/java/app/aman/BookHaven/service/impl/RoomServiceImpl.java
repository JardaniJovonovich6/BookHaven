package app.aman.BookHaven.service.impl;

import app.aman.BookHaven.dto.RoomDto;
import app.aman.BookHaven.entity.Hotel;
import app.aman.BookHaven.entity.Room;
import app.aman.BookHaven.entity.User;
import app.aman.BookHaven.exception.ResourceNotFoundException;
import app.aman.BookHaven.exception.UnAuthorisedException;
import app.aman.BookHaven.repository.HotelRepository;
import app.aman.BookHaven.repository.RoomRepository;
import app.aman.BookHaven.service.InventoryService;
import app.aman.BookHaven.service.RoomService;
import app.aman.BookHaven.service.HotelAccessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

import static app.aman.BookHaven.util.AppUtils.getCurrentUser;

@RequiredArgsConstructor
@Service
@Slf4j
public class RoomServiceImpl implements RoomService {

    private final ModelMapper modelMapper;
    private final RoomRepository roomRepository;
    private final HotelRepository hotelRepository;
    private final InventoryService inventoryService;
    private final HotelAccessService hotelAccessService;

    @Override
    public RoomDto createNewRoom(Long hotelId, RoomDto roomDto) {
        log.info("Creating a new room in hotel with ID: {}", hotelId);
        Hotel hotel = hotelRepository
                .findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with ID: "+hotelId));
        hotelAccessService.requireManagementAccess(hotel);
        Room room = modelMapper.map(roomDto, Room.class);
        room.setHotel(hotel);
        room = roomRepository.save(room);

        if (hotel.getActive()) {
            inventoryService.initializeRoomForAYear(room);
        }

        return modelMapper.map(room, RoomDto.class);
    }

    @Override
    public List<RoomDto> getAllRoomsInHotel(Long hotelId) {
        log.info("Getting all rooms in hotel with ID: {}", hotelId);
        Hotel hotel = hotelRepository
                .findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with ID: "+hotelId));

        hotelAccessService.requireManagementAccess(hotel);

        return hotel.getRooms()
                .stream()
                .map((element) -> modelMapper.map(element, RoomDto.class))
                .collect(Collectors.toList());
    }

    @Override
    public RoomDto getRoomById(Long hotelId, Long roomId) {
        log.info("Getting the room with ID: {}", roomId);
        Room room = roomRepository
                .findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with ID: "+roomId));
        if (!room.getHotel().getId().equals(hotelId)) {
            throw new ResourceNotFoundException("Room does not belong to hotel with ID: " + hotelId);
        }
        hotelAccessService.requireManagementAccess(room.getHotel());
        return modelMapper.map(room, RoomDto.class);
    }

    @Override
    @Transactional
    public void deleteRoomById(Long roomId) {
        log.info("Deleting the room with ID: {}", roomId);
        Room room = roomRepository
                .findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with ID: "+roomId));

        hotelAccessService.requireManagementAccess(room.getHotel());
        inventoryService.deleteFutureInventories(room);
        roomRepository.deleteById(roomId);

    }


    @Override
    @Transactional
    public RoomDto updateRoomById(Long hotelId, Long roomId, RoomDto roomDto) {
        log.info("Updating the room with ID: {}", roomId);
        Hotel hotel = hotelRepository
                .findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with ID: "+hotelId));

        hotelAccessService.requireManagementAccess(hotel);

        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with ID: "+roomId));
        if (!room.getHotel().getId().equals(hotelId)) {
            throw new ResourceNotFoundException("Room does not belong to hotel with ID: " + hotelId);
        }

        modelMapper.map(roomDto, room);
        room.setId(roomId);

//        TODO: if price or inventory is updated, then update the inventory for this room
        room = roomRepository.save(room);

        return modelMapper.map(room, RoomDto.class);
    }
}
