package app.aman.BookHaven.service;

import app.aman.BookHaven.dto.RoomDto;

import java.util.List;

public interface RoomService {
    RoomDto createNewRoom(Long hotelId, RoomDto roomDto);

    List<RoomDto> getAllRoomsInHotel(Long hotelId);

    RoomDto getRoomById(Long hotelId, Long roomId);

    void deleteRoomById(Long roomId);


    //implementing updateRoomById
    public RoomDto updateRoomById(Long hotelId, Long roomId, RoomDto roomDto);
}
