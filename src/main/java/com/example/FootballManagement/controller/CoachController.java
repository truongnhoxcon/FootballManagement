package com.example.FootballManagement.controller;

import com.example.FootballManagement.dto.ApiResponse;
import com.example.FootballManagement.entity.Coach;
import com.example.FootballManagement.repository.CoachRepository;
import com.example.FootballManagement.exception.ResourceNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/coaches")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CoachController {

    private final CoachRepository coachRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Coach>>> getAllCoaches() {
        List<Coach> coaches = coachRepository.findAll();
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách huấn luyện viên thành công", coaches));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Coach>> getCoachById(@PathVariable Long id) {
        Coach coach = coachRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Huấn luyện viên", "id", id));
        return ResponseEntity.ok(ApiResponse.success("Lấy thông tin huấn luyện viên thành công", coach));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Coach>> createCoach(@Valid @RequestBody Coach coach) {
        Coach createdCoach = coachRepository.save(coach);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("Tạo huấn luyện viên thành công", createdCoach));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Coach>> updateCoach(@PathVariable Long id, @Valid @RequestBody Coach coach) {
        Coach existingCoach = coachRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Huấn luyện viên", "id", id));
        
        existingCoach.setName(coach.getName());
        existingCoach.setBirthDate(coach.getBirthDate());
        existingCoach.setNationality(coach.getNationality());
        existingCoach.setExperience(coach.getExperience());
        existingCoach.setBiography(coach.getBiography());
        
        Coach updatedCoach = coachRepository.save(existingCoach);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật huấn luyện viên thành công", updatedCoach));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCoach(@PathVariable Long id) {
        Coach coach = coachRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Huấn luyện viên", "id", id));
        
        coachRepository.delete(coach);
        return ResponseEntity.ok(ApiResponse.success("Xóa huấn luyện viên thành công", null));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<Coach>>> searchCoaches(@RequestParam String name) {
        List<Coach> coaches = coachRepository.findByNameContainingIgnoreCase(name);
        return ResponseEntity.ok(ApiResponse.success("Tìm kiếm huấn luyện viên thành công", coaches));
    }

    @GetMapping("/by-nationality/{nationality}")
    public ResponseEntity<ApiResponse<List<Coach>>> getCoachesByNationality(@PathVariable String nationality) {
        List<Coach> coaches = coachRepository.findByNationalityIgnoreCase(nationality);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách huấn luyện viên theo quốc tịch thành công", coaches));
    }

    @GetMapping("/available")
    public ResponseEntity<ApiResponse<List<Coach>>> getAvailableCoaches() {
        List<Coach> coaches = coachRepository.findAvailableCoaches();
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách huấn luyện viên chưa có đội thành công", coaches));
    }

    @GetMapping("/with-team")
    public ResponseEntity<ApiResponse<List<Coach>>> getCoachesWithTeam() {
        List<Coach> coaches = coachRepository.findCoachesWithTeam();
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách huấn luyện viên đang dẫn dắt đội thành công", coaches));
    }

    @GetMapping("/by-experience")
    public ResponseEntity<ApiResponse<List<Coach>>> getCoachesByExperience(@RequestParam Integer minExperience) {
        List<Coach> coaches = coachRepository.findByExperienceGreaterThanEqual(minExperience);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách huấn luyện viên theo kinh nghiệm thành công", coaches));
    }
}


