package com.example.FootballManagement.controller;

import com.example.FootballManagement.dto.ApiResponse;
import com.example.FootballManagement.entity.Stadium;
import com.example.FootballManagement.service.StadiumService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stadiums")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class StadiumController {

    private final StadiumService stadiumService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Stadium>>> getAllStadiums() {
        List<Stadium> stadiums = stadiumService.getAllStadiums();
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách sân vận động thành công", stadiums));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Stadium>> getStadiumById(@PathVariable Long id) {
        Stadium stadium = stadiumService.getStadiumById(id)
            .orElseThrow(() -> new com.example.FootballManagement.exception.ResourceNotFoundException("Sân vận động", "id", id));
        return ResponseEntity.ok(ApiResponse.success("Lấy thông tin sân vận động thành công", stadium));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Stadium>> createStadium(@Valid @RequestBody Stadium stadium) {
        Stadium createdStadium = stadiumService.createStadium(stadium);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("Tạo sân vận động thành công", createdStadium));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Stadium>> updateStadium(@PathVariable Long id, @Valid @RequestBody Stadium stadium) {
        Stadium updatedStadium = stadiumService.updateStadium(id, stadium);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật sân vận động thành công", updatedStadium));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteStadium(@PathVariable Long id) {
        stadiumService.deleteStadium(id);
        return ResponseEntity.ok(ApiResponse.success("Xóa sân vận động thành công", null));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Stadium>> getStadiumByName(@RequestParam String name) {
        Stadium stadium = stadiumService.getStadiumByName(name)
            .orElseThrow(() -> new com.example.FootballManagement.exception.ResourceNotFoundException("Sân vận động", "tên", name));
        return ResponseEntity.ok(ApiResponse.success("Tìm sân vận động theo tên thành công", stadium));
    }

    @GetMapping("/search-by-address")
    public ResponseEntity<ApiResponse<List<Stadium>>> searchStadiumsByAddress(@RequestParam String address) {
        List<Stadium> stadiums = stadiumService.searchStadiumsByAddress(address);
        return ResponseEntity.ok(ApiResponse.success("Tìm sân vận động theo địa chỉ thành công", stadiums));
    }

    @GetMapping("/by-capacity-range")
    public ResponseEntity<ApiResponse<List<Stadium>>> getStadiumsByCapacityRange(
            @RequestParam Integer minCapacity,
            @RequestParam Integer maxCapacity) {
        List<Stadium> stadiums = stadiumService.getStadiumsByCapacityRange(minCapacity, maxCapacity);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách sân theo sức chứa thành công", stadiums));
    }

    @GetMapping("/order-by-capacity")
    public ResponseEntity<ApiResponse<List<Stadium>>> getStadiumsOrderByCapacity() {
        List<Stadium> stadiums = stadiumService.getStadiumsOrderByCapacity();
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách sân theo thứ tự sức chứa thành công", stadiums));
    }

    @GetMapping("/check-name")
    public ResponseEntity<ApiResponse<Boolean>> checkStadiumNameExists(@RequestParam String name) {
        boolean exists = stadiumService.isStadiumNameExists(name);
        return ResponseEntity.ok(ApiResponse.success("Kiểm tra tên sân thành công", exists));
    }

    @GetMapping("/{id}/is-used-as-home")
    public ResponseEntity<ApiResponse<Boolean>> isStadiumUsedAsHome(@PathVariable Long id) {
        boolean isUsed = stadiumService.isStadiumUsedAsHome(id);
        return ResponseEntity.ok(ApiResponse.success("Kiểm tra sân có đang được sử dụng làm sân nhà thành công", isUsed));
    }
}


