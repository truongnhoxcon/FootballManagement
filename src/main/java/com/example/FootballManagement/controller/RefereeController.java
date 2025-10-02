package com.example.FootballManagement.controller;

import com.example.FootballManagement.dto.ApiResponse;
import com.example.FootballManagement.entity.Referee;
import com.example.FootballManagement.repository.RefereeRepository;
import com.example.FootballManagement.exception.ResourceNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/referees")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class RefereeController {

    private final RefereeRepository refereeRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Referee>>> getAllReferees() {
        List<Referee> referees = refereeRepository.findAll();
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách trọng tài thành công", referees));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Referee>> getRefereeById(@PathVariable Long id) {
        Referee referee = refereeRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Trọng tài", "id", id));
        return ResponseEntity.ok(ApiResponse.success("Lấy thông tin trọng tài thành công", referee));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Referee>> createReferee(@Valid @RequestBody Referee referee) {
        Referee createdReferee = refereeRepository.save(referee);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("Tạo trọng tài thành công", createdReferee));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Referee>> updateReferee(@PathVariable Long id, @Valid @RequestBody Referee referee) {
        Referee existingReferee = refereeRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Trọng tài", "id", id));
        
        existingReferee.setName(referee.getName());
        existingReferee.setBirthDate(referee.getBirthDate());
        existingReferee.setNationality(referee.getNationality());
        existingReferee.setExperience(referee.getExperience());
        existingReferee.setLicenseLevel(referee.getLicenseLevel());
        
        Referee updatedReferee = refereeRepository.save(existingReferee);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật trọng tài thành công", updatedReferee));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteReferee(@PathVariable Long id) {
        Referee referee = refereeRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Trọng tài", "id", id));
        
        refereeRepository.delete(referee);
        return ResponseEntity.ok(ApiResponse.success("Xóa trọng tài thành công", null));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<Referee>>> searchReferees(@RequestParam String name) {
        List<Referee> referees = refereeRepository.findByNameContainingIgnoreCase(name);
        return ResponseEntity.ok(ApiResponse.success("Tìm kiếm trọng tài thành công", referees));
    }

    @GetMapping("/by-nationality/{nationality}")
    public ResponseEntity<ApiResponse<List<Referee>>> getRefereesByNationality(@PathVariable String nationality) {
        List<Referee> referees = refereeRepository.findByNationalityIgnoreCase(nationality);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách trọng tài theo quốc tịch thành công", referees));
    }

    @GetMapping("/by-license/{licenseLevel}")
    public ResponseEntity<ApiResponse<List<Referee>>> getRefereesByLicense(@PathVariable String licenseLevel) {
        List<Referee> referees = refereeRepository.findByLicenseLevelIgnoreCase(licenseLevel);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách trọng tài theo cấp bằng thành công", referees));
    }

    @GetMapping("/by-experience")
    public ResponseEntity<ApiResponse<List<Referee>>> getRefereesByExperience(@RequestParam Integer minExperience) {
        List<Referee> referees = refereeRepository.findByExperienceGreaterThanEqual(minExperience);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách trọng tài theo kinh nghiệm thành công", referees));
    }

    @GetMapping("/most-matches")
    public ResponseEntity<ApiResponse<List<Referee>>> getRefereesWithMostMatches() {
        List<Referee> referees = refereeRepository.findRefereesWithMostMatches();
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách trọng tài có nhiều trận nhất thành công", referees));
    }

    @GetMapping("/without-matches")
    public ResponseEntity<ApiResponse<List<Referee>>> getRefereesWithoutMatches() {
        List<Referee> referees = refereeRepository.findRefereesWithoutMatches();
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách trọng tài chưa điều khiển trận nào thành công", referees));
    }

    @GetMapping("/{id}/match-count")
    public ResponseEntity<ApiResponse<Long>> getRefereeMatchCount(@PathVariable Long id) {
        Long count = refereeRepository.countMatchesByRefereeId(id);
        return ResponseEntity.ok(ApiResponse.success("Lấy số trận đấu của trọng tài thành công", count));
    }
}


