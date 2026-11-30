package com.openclassrooms.starterjwt.services;

import com.openclassrooms.starterjwt.dto.TeacherDto;
import com.openclassrooms.starterjwt.mapper.TeacherMapper;
import com.openclassrooms.starterjwt.models.Teacher;
import com.openclassrooms.starterjwt.repository.TeacherRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@Tag("TeacherServiceTests")
@DisplayName("Manage Teachers")
@ExtendWith(MockitoExtension.class)
class TeacherServiceTest {

    @Mock
    private TeacherRepository teacherRepository;

    @Mock
    private TeacherMapper teacherMapper;

    @InjectMocks
    private TeacherService teacherService;

    @DisplayName("FindAll should call teacherRepository.findAll() and return a list of teacher Dto")
    @Test
    void findAll_shouldReturnMappedDtos() {
        // Given
        List<Teacher> teachers = List.of(new Teacher(),
                new Teacher());
        List<TeacherDto> dtos = List.of(new TeacherDto(), new TeacherDto());

        when(teacherRepository.findAll()).thenReturn(teachers);
        when(teacherMapper.toDto(teachers)).thenReturn(dtos);

        // When
        List<TeacherDto> result = teacherService.findAll();

        // Then
        assertThat(result).isEqualTo(dtos);
        verify(teacherRepository, times(1)).findAll();
    }

    @DisplayName("FindById should call teacherRepository.findById() and return a teacher Dto when the teacher exists")
    @Test
    void findById_shouldReturnDto_whenTeacherExists() {
        Teacher teacher = new Teacher();
        TeacherDto dto = new TeacherDto();

        when(teacherRepository.findById(1L)).thenReturn(Optional.of(teacher));
        when(teacherMapper.toDto(teacher)).thenReturn(dto);

        TeacherDto result = teacherService.findById(1L);

        assertThat(result).isEqualTo(dto);
    }

    @DisplayName("FindById should throw an EntityNotFoundException with the message \"No teacher found for this id\" " +
            "when the teacher doesn't exist")
    @Test
    void findById_shouldThrow_whenTeacherDoesNotExist() {
        when(teacherRepository.findById(99L)).thenReturn(Optional.empty());

        EntityNotFoundException ex = assertThrows(EntityNotFoundException.class,
                () -> teacherService.findById(99L));

        assertThat(ex.getMessage()).isEqualTo("No teacher found for this id");
    }

    @DisplayName("FindEntityById should call teacherRepository.findById() and return the teacher entity when the " +
            "teacher exists")
    @Test
    void findEntityById_shouldReturnTeacher_whenTeacherExists() {
        Teacher teacher = new Teacher();

        when(teacherRepository.findById(1L)).thenReturn(Optional.of(teacher));

        Teacher result = teacherService.findEntityById(1L);

        assertThat(result).isEqualTo(teacher);
    }

    @DisplayName("FindEntityById should throw an EntityNotFoundException when the teacher doesn't exist")
    @Test
    void findEntityById_shouldThrow_whenTeacherDoesNotExist() {
        when(teacherRepository.findById(99L)).thenReturn(Optional.empty());

        EntityNotFoundException ex = assertThrows(EntityNotFoundException.class,
                () -> teacherService.findEntityById(99L));

        assertThat(ex.getMessage()).isEqualTo("No teacher found for this id");
    }
}