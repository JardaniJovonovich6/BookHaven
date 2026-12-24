package app.aman.BookHaven.service.impl;

import app.aman.BookHaven.dto.*;
import app.aman.BookHaven.entity.*;
import app.aman.BookHaven.exception.ResourceNotFoundException;
import app.aman.BookHaven.repository.HotelMinPriceRepository;
import app.aman.BookHaven.repository.InventoryRepository;
import app.aman.BookHaven.repository.RoomRepository;
import app.aman.BookHaven.service.InventoryService;
import app.aman.BookHaven.service.RoomService;
import app.aman.BookHaven.service.HotelAccessService;
import app.aman.BookHaven.strategy.PricingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.ArrayList;
import java.util.function.Function;
import java.util.stream.Collectors;

import static app.aman.BookHaven.util.AppUtils.getCurrentUser;


@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository inventoryRepository;
    private final ModelMapper modelMapper;
    private final HotelMinPriceRepository hotelMinPriceRepository;
    private final RoomRepository roomRepository;
    private final HotelAccessService hotelAccessService;
    private final PricingService pricingService;

    @Override
    @Transactional
    public void initializeRoomForAYear(Room room) {
        LocalDate today = LocalDate.now();
        LocalDate endDate = today.plusYears(1);
        var existingPrices = hotelMinPriceRepository.findByHotelAndDateBetween(room.getHotel(), today, endDate)
                .stream()
                .collect(Collectors.toMap(HotelMinPrice::getDate, Function.identity(),
                        (first, second) -> first.getPrice().compareTo(second.getPrice()) <= 0 ? first : second));
        List<Inventory> inventories = new ArrayList<>();
        List<HotelMinPrice> hotelMinPrices = new ArrayList<>();
        for (; !today.isAfter(endDate); today=today.plusDays(1)) {
            Inventory inventory = Inventory.builder()
                    .hotel(room.getHotel())
                    .room(room)
                    .bookedCount(0)
                    .reservedCount(0)
                    .city(room.getHotel().getCity())
                    .date(today)
                    .surgeFactor(BigDecimal.ONE)
                    .totalCount(room.getTotalCount())
                    .closed(false)
                    .build();
            BigDecimal price = pricingService.calculateDynamicPricing(inventory);
            inventory.setPrice(price);
            inventories.add(inventory);
            HotelMinPrice hotelMinPrice = existingPrices.get(today);
            if (hotelMinPrice == null) {
                hotelMinPrice = new HotelMinPrice(room.getHotel(), today);
                hotelMinPrice.setPrice(price);
                hotelMinPrices.add(hotelMinPrice);
            } else if (price.compareTo(hotelMinPrice.getPrice()) < 0) {
                hotelMinPrice.setPrice(price);
                hotelMinPrices.add(hotelMinPrice);
            }
        }
        inventoryRepository.saveAll(inventories);
        hotelMinPriceRepository.saveAll(hotelMinPrices);
    }

    @Override
    public void deleteFutureInventories(Room room) {
        LocalDate today = LocalDate.now();
        inventoryRepository.deleteByRoom(room);

    }

    @Override
    public Page<HotelPriceResponseDto> searchHotels(HotelSearchRequest hotelSearchRequest) {
        log.info("Searching hotels for {} city, from {} to {}", hotelSearchRequest.getCity(), hotelSearchRequest.getStartDate(), hotelSearchRequest.getEndDate());
        Pageable pageable = PageRequest.of(hotelSearchRequest.getPage(), hotelSearchRequest.getSize());
        long dateCount = ChronoUnit.DAYS.between(hotelSearchRequest.getStartDate(), hotelSearchRequest.getEndDate());

        // business logic - 90 days
        Page<HotelPriceDto> hotelPage =
                hotelMinPriceRepository.findHotelsWithAvailableInventory(hotelSearchRequest.getCity(),
                        hotelSearchRequest.getStartDate(), hotelSearchRequest.getEndDate(), hotelSearchRequest.getRoomsCount(),
                        dateCount, pageable);

        return hotelPage.map(hotelPriceDto -> {
            HotelPriceResponseDto hotelPriceResponseDto = modelMapper.map(hotelPriceDto.getHotel(), HotelPriceResponseDto.class);
            hotelPriceResponseDto.setPrice(hotelPriceDto.getPrice());
            return hotelPriceResponseDto;
        });

    }

    @Override
    public List<InventoryDto> getAllInventoryByRoom(Long roomId) {
        log.info("Getting All inventory by room for room with id: {}", roomId);
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with id: "+roomId));

        hotelAccessService.requireManagementAccess(room.getHotel());

        return inventoryRepository.findByRoomOrderByDate(room).stream()
                .map((element) -> modelMapper.map(element,
                        InventoryDto.class))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void updateInventory(Long roomId, UpdateInventoryRequestDto updateInventoryRequestDto) {
        log.info("Updating All inventory by room for room with id: {} between date range: {} - {}", roomId,
                updateInventoryRequestDto.getStartDate(), updateInventoryRequestDto.getEndDate());

        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with id: "+roomId));

        hotelAccessService.requireManagementAccess(room.getHotel());

        inventoryRepository.getInventoryAndLockBeforeUpdate(roomId, updateInventoryRequestDto.getStartDate(),
                updateInventoryRequestDto.getEndDate());

        inventoryRepository.updateInventory(roomId, updateInventoryRequestDto.getStartDate(),
                updateInventoryRequestDto.getEndDate(), updateInventoryRequestDto.getClosed(),
                updateInventoryRequestDto.getSurgeFactor());
    }
}
