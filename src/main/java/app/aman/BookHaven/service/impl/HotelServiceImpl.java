package app.aman.BookHaven.service.impl;

import app.aman.BookHaven.dto.*;
import app.aman.BookHaven.entity.Hotel;
import app.aman.BookHaven.entity.Room;
import app.aman.BookHaven.entity.User;
import app.aman.BookHaven.exception.ResourceNotFoundException;
import app.aman.BookHaven.exception.UnAuthorisedException;
import app.aman.BookHaven.repository.HotelRepository;
import app.aman.BookHaven.repository.InventoryRepository;
import app.aman.BookHaven.service.HotelService;
import app.aman.BookHaven.service.InventoryService;
import app.aman.BookHaven.service.HotelAccessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static app.aman.BookHaven.util.AppUtils.getCurrentUser;


@RequiredArgsConstructor
@Slf4j
@Service
public class HotelServiceImpl implements HotelService {

    private final ModelMapper modelMapper;
    private final HotelRepository hotelRepository;
    private final InventoryService inventoryService;
    private final InventoryRepository inventoryRepository;
    private final HotelAccessService hotelAccessService;


    @Override
    public HotelDto createNewHotel(HotelDto hotelDto) {
        log.info("Creating new hotel for hotel name : {}", hotelDto.getName());
        Hotel hotel = modelMapper.map(hotelDto , Hotel.class);
        hotel.setActive(true);
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        hotel.setOwner(user);
        hotel = hotelRepository.save(hotel);
        log.info("Hotel Created with ID : {}" , hotel.getId());
        return modelMapper.map(hotel , HotelDto.class);

    }

    @Override
    public HotelDto getHotelById(Long id) {
        log.info("finding hotel by ID : " + id);
        Hotel hotel =  hotelRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel with ID not found : " + id));

        hotelAccessService.requireManagementAccess(hotel);


        return modelMapper.map(hotel , HotelDto.class);
    }

    @Override

    public HotelDto updateHotelById(Long id, HotelDto hotelDto) {
        log.info("Updating the hotel with ID: {}", id);
        Hotel hotel = hotelRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with ID: "+id));

        hotelAccessService.requireManagementAccess(hotel);

        modelMapper.map(hotelDto, hotel);
        hotel.setId(id);
        hotel = hotelRepository.save(hotel);
        return modelMapper.map(hotel, HotelDto.class);
    }

    @Override
    @Transactional
    public void deleteHotelById(Long id) {
        Hotel hotel = hotelRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with ID: "+id));

        hotelAccessService.requireManagementAccess(hotel);

        //first delete rooms , then hotel
        for(Room room: hotel.getRooms()) {
            inventoryService.deleteFutureInventories(room);
        }
        // deleting hotel after deleting rooms
        hotelRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void activateHotel(Long hotelId) {
        log.info("Activating the hotel with ID: {}", hotelId);
        Hotel hotel = hotelRepository
                .findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with ID: "+hotelId));
        hotelAccessService.requireManagementAccess(hotel);

        hotel.setActive(true);

        // assuming only do it once
        for(Room room: hotel.getRooms()) {
            inventoryService.initializeRoomForAYear(room);
        }
    }

    //public method where anyone can access any hotel by ID
    @Override
    public HotelInfoDto getHotelInfoById(Long hotelId, HotelInfoRequestDto hotelInfoRequestDto) {
        Hotel hotel = hotelRepository
                .findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with ID: "+hotelId));

        long daysCount = ChronoUnit.DAYS.between(hotelInfoRequestDto.getStartDate(), hotelInfoRequestDto.getEndDate());

        List<RoomPriceDto> roomPriceDtoList = inventoryRepository.findRoomAveragePrice(hotelId,
                hotelInfoRequestDto.getStartDate(), hotelInfoRequestDto.getEndDate(),
                hotelInfoRequestDto.getRoomsCount(), daysCount);

        List<RoomPriceResponseDto> rooms = roomPriceDtoList.stream()
                .map(roomPriceDto -> {
                    RoomPriceResponseDto roomPriceResponseDto = modelMapper.map(roomPriceDto.getRoom(),
                            RoomPriceResponseDto.class);
                    roomPriceResponseDto.setPrice(roomPriceDto.getPrice());
                    return roomPriceResponseDto;
                })
                .collect(Collectors.toList());

        return new HotelInfoDto(modelMapper.map(hotel, HotelDto.class), rooms);
    }

    @Override
    public List<HotelDto> getAllHotels() {
        User user = getCurrentUser();
        log.info("Getting hotels visible to user with ID: {}", user.getId());
        List<Hotel> hotels = user.getRoles().contains(app.aman.BookHaven.entity.enums.Role.HOTEL_MANAGER)
                ? hotelRepository.findAll() : hotelRepository.findByOwner(user);

        return hotels
                .stream()
                .map((element) -> modelMapper.map(element, HotelDto.class))
                .collect(Collectors.toList());
    }
}
