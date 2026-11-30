package com.openclassrooms.starterjwt.controllers;

import com.openclassrooms.starterjwt.dto.ErrorResponse;
import com.openclassrooms.starterjwt.dto.TeacherDto;
import com.openclassrooms.starterjwt.services.TeacherService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teacher")
@RequiredArgsConstructor
public class TeacherController {
    private final TeacherService teacherService;

    @GetMapping("/{id}")
    public ResponseEntity<TeacherDto> findById(@PathVariable("id") String id) {
        TeacherDto teacherDto = this.teacherService.findById(Long.valueOf(id));
        return ResponseEntity.ok(teacherDto);
    }


    @GetMapping()
    public ResponseEntity<List<TeacherDto>> findAll() {
        List<TeacherDto> teachersDto = this.teacherService.findAll();
        return ResponseEntity.ok(teachersDto);
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(NumberFormatException.class)
    public ErrorResponse NumberFormatException() {
        return new ErrorResponse("BAD_REQUEST", "Teacher id should be a number");
    }
}
