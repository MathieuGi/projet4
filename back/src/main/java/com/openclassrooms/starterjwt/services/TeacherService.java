package com.openclassrooms.starterjwt.services;

import com.openclassrooms.starterjwt.dto.TeacherDto;
import com.openclassrooms.starterjwt.mapper.TeacherMapper;
import com.openclassrooms.starterjwt.models.Teacher;
import com.openclassrooms.starterjwt.repository.TeacherRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TeacherService {
    private final TeacherRepository teacherRepository;
    private final TeacherMapper teacherMapper;

    public List<TeacherDto> findAll() {
        List<Teacher> teachers = this.teacherRepository.findAll();

        return this.teacherMapper.toDto(teachers);
    }

    public TeacherDto findById(Long id) {
        Teacher teacher = this.teacherRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("No teacher found for " +
                        "this id"));

        return this.teacherMapper.toDto(teacher);
    }


    public Teacher findEntityById(Long id) {
        return this.teacherRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("No teacher found for " +
                        "this id"));

    }
}
