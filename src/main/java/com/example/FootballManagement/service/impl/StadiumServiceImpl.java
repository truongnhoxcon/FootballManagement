package com.example.FootballManagement.service.impl;

import com.example.FootballManagement.entity.Stadium;
import com.example.FootballManagement.exception.BusinessRuleException;
import com.example.FootballManagement.exception.DuplicateResourceException;
import com.example.FootballManagement.exception.ResourceNotFoundException;
import com.example.FootballManagement.repository.StadiumRepository;
import com.example.FootballManagement.service.StadiumService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class StadiumServiceImpl implements StadiumService {

    private final StadiumRepository stadiumRepository;

    @Override
    public Stadium createStadium(Stadium stadium) {
        validateStadiumData(stadium);
        
        if (isStadiumNameExists(stadium.getName())) {
            throw new DuplicateResourceException("Sân vận động", "tên", stadium.getName());
        }
        
        return stadiumRepository.save(stadium);
    }

    @Override
    public Stadium updateStadium(Long id, Stadium stadium) {
        Stadium existingStadium = stadiumRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Sân vận động", "id", id));
        
        // Kiểm tra tên sân nếu thay đổi
        if (!existingStadium.getName().equals(stadium.getName()) && isStadiumNameExists(stadium.getName())) {
            throw new DuplicateResourceException("Sân vận động", "tên", stadium.getName());
        }
        
        validateStadiumData(stadium);
        
        existingStadium.setName(stadium.getName());
        existingStadium.setAddress(stadium.getAddress());
        existingStadium.setCapacity(stadium.getCapacity());
        
        return stadiumRepository.save(existingStadium);
    }

    @Override
    public void deleteStadium(Long id) {
        Stadium stadium = stadiumRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Sân vận động", "id", id));
        
        if (!canDeleteStadium(id)) {
            throw new BusinessRuleException("Không thể xóa sân vận động đang được sử dụng");
        }
        
        stadiumRepository.delete(stadium);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Stadium> getStadiumById(Long id) {
        return stadiumRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Stadium> getAllStadiums() {
        return stadiumRepository.findAllByOrderByCapacityDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Stadium> getStadiumByName(String name) {
        return stadiumRepository.findByName(name);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Stadium> searchStadiumsByAddress(String address) {
        return stadiumRepository.findByAddressContainingIgnoreCase(address);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Stadium> getStadiumsByCapacityRange(Integer minCapacity, Integer maxCapacity) {
        return stadiumRepository.findByCapacityBetween(minCapacity, maxCapacity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Stadium> getStadiumsOrderByCapacity() {
        return stadiumRepository.findAllByOrderByCapacityDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isStadiumNameExists(String name) {
        return stadiumRepository.findByName(name).isPresent();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isStadiumUsedAsHome(Long stadiumId) {
        return stadiumRepository.isStadiumUsedAsHome(stadiumId);
    }

    @Override
    public void validateStadiumData(Stadium stadium) {
        if (stadium.getName() == null || stadium.getName().trim().isEmpty()) {
            throw new BusinessRuleException("Tên sân vận động không được để trống");
        }
        
        if (stadium.getAddress() == null || stadium.getAddress().trim().isEmpty()) {
            throw new BusinessRuleException("Địa chỉ sân vận động không được để trống");
        }
        
        if (stadium.getCapacity() == null || stadium.getCapacity() <= 0) {
            throw new BusinessRuleException("Sức chứa sân vận động phải là số dương");
        }
        
        if (stadium.getCapacity() < 1000) {
            throw new BusinessRuleException("Sức chứa sân vận động phải ít nhất 1000 chỗ");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public boolean canDeleteStadium(Long stadiumId) {
        return !isStadiumUsedAsHome(stadiumId);
    }
}


