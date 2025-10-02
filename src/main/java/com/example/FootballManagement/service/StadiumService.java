package com.example.FootballManagement.service;

import com.example.FootballManagement.entity.Stadium;

import java.util.List;
import java.util.Optional;

public interface StadiumService {
    
    // CRUD operations
    Stadium createStadium(Stadium stadium);
    Stadium updateStadium(Long id, Stadium stadium);
    void deleteStadium(Long id);
    Optional<Stadium> getStadiumById(Long id);
    List<Stadium> getAllStadiums();
    
    // Business operations
    Optional<Stadium> getStadiumByName(String name);
    List<Stadium> searchStadiumsByAddress(String address);
    List<Stadium> getStadiumsByCapacityRange(Integer minCapacity, Integer maxCapacity);
    List<Stadium> getStadiumsOrderByCapacity();
    
    // Validation
    boolean isStadiumNameExists(String name);
    boolean isStadiumUsedAsHome(Long stadiumId);
    void validateStadiumData(Stadium stadium);
    boolean canDeleteStadium(Long stadiumId);
}


