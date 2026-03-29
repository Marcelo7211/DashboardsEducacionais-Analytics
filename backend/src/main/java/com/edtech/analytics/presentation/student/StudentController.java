package com.edtech.analytics.presentation.student;

import com.edtech.analytics.application.student.StudentApplicationService;
import com.edtech.analytics.application.student.StudentRequestDto;
import com.edtech.analytics.application.student.StudentResponseDto;
import com.edtech.analytics.domain.student.StudentStatus;
import com.edtech.analytics.presentation.common.ApiResponse;
import com.edtech.analytics.presentation.common.PageResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/students")
public class StudentController {

    private final StudentApplicationService studentApplicationService;

    public StudentController(StudentApplicationService studentApplicationService) {
        this.studentApplicationService = studentApplicationService;
    }

    @GetMapping
    public ApiResponse<PageResponse<StudentResponseDto>> findAll(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) StudentStatus status,
            @RequestParam(required = false) Long courseId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id,desc") String sort
    ) {
        String[] sortParts = sort.split(",");
        Sort.Direction direction = sortParts.length > 1 && "asc".equalsIgnoreCase(sortParts[1]) ? Sort.Direction.ASC : Sort.Direction.DESC;
        PageRequest pageable = PageRequest.of(page, size, Sort.by(direction, sortParts[0]));
        return ApiResponse.ok(PageResponse.from(studentApplicationService.findAll(search, status, courseId, pageable)));
    }

    @GetMapping("/{id}")
    public ApiResponse<StudentResponseDto> findById(@PathVariable Long id) {
        return ApiResponse.ok(studentApplicationService.findById(id));
    }

    @PostMapping
    public ApiResponse<StudentResponseDto> create(@Valid @RequestBody StudentRequestDto request) {
        return ApiResponse.ok(studentApplicationService.create(request), "Aluno criado com sucesso");
    }

    @PutMapping("/{id}")
    public ApiResponse<StudentResponseDto> update(@PathVariable Long id, @Valid @RequestBody StudentRequestDto request) {
        return ApiResponse.ok(studentApplicationService.update(id, request), "Aluno atualizado com sucesso");
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        studentApplicationService.delete(id);
        return ApiResponse.ok(null, "Aluno removido com sucesso");
    }
}
