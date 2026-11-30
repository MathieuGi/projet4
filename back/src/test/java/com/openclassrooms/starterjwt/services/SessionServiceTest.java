package com.openclassrooms.starterjwt.services;

import com.openclassrooms.starterjwt.dto.SessionDto;
import com.openclassrooms.starterjwt.exception.BadRequestException;
import com.openclassrooms.starterjwt.mapper.SessionMapper;
import com.openclassrooms.starterjwt.models.Session;
import com.openclassrooms.starterjwt.models.Teacher;
import com.openclassrooms.starterjwt.models.User;
import com.openclassrooms.starterjwt.repository.SessionRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@Tag("SessionServiceTests")
@DisplayName("Manage Sessions")
@ExtendWith(MockitoExtension.class)
class SessionServiceTest {

    @Mock
    private SessionRepository sessionRepository;

    @Mock
    private TeacherService teacherService;

    @Mock
    private UserService userService;

    @Mock
    private SessionMapper sessionMapper;

    @InjectMocks
    private SessionService sessionService;

    @Nested
    @Tag("SessionCreate")
    @DisplayName("Test session creation")
    class SessionCreation {
        @DisplayName("Create should attach the teacher and the users, save the session and return the session Dto")
        @Test
        void create_shouldAttachRelationsAndSave() {
            SessionDto inputDto = new SessionDto();
            inputDto.setTeacher_id(1L);
            inputDto.setUsers(List.of(10L, 20L));

            Session session = new Session();
            Session savedSession = new Session().setId(5L);
            SessionDto outputDto = new SessionDto();

            Teacher teacher = new Teacher().setId(1L);
            List<User> users = List.of(new User().setId(10L), new User().setId(20L));

            when(sessionMapper.toEntity(inputDto)).thenReturn(session);
            when(teacherService.findEntityById(1L)).thenReturn(teacher);
            when(userService.findAllById(List.of(10L, 20L))).thenReturn(users);
            when(sessionRepository.save(session)).thenReturn(savedSession);
            when(sessionMapper.toDto(savedSession)).thenReturn(outputDto);

            SessionDto result = sessionService.create(inputDto);

            assertThat(result).isEqualTo(outputDto);
            assertThat(session.getTeacher()).isEqualTo(teacher);
            assertThat(session.getUsers()).isEqualTo(users);
            verify(sessionRepository, times(1)).save(session);
        }

        @DisplayName("Create should set a null teacher and an empty list of users when the Dto has no teacher_id and " +
                "no " +
                "users")
        @Test
        void create_shouldHandleNullTeacherAndNullUsers() {
            SessionDto inputDto = new SessionDto();
            Session session = new Session();
            SessionDto outputDto = new SessionDto();

            when(sessionMapper.toEntity(inputDto)).thenReturn(session);
            when(sessionRepository.save(session)).thenReturn(session);
            when(sessionMapper.toDto(session)).thenReturn(outputDto);

            SessionDto result = sessionService.create(inputDto);

            assertThat(result).isEqualTo(outputDto);
            assertThat(session.getTeacher()).isNull();
            assertThat(session.getUsers()).isEmpty();
            verify(teacherService, never()).findEntityById(any());
            verify(userService, never()).findAllById(any());
        }
    }


    @Nested
    @Tag("SessionUpdate")
    @DisplayName("Test session update")
    class SessionUpdate {

        @DisplayName("Update should set the id on the session, attach the relations, save it and return the session " +
                "Dto")
        @Test
        void update_shouldSetIdAndSave_whenSessionExists() {
            SessionDto inputDto = new SessionDto();
            inputDto.setTeacher_id(1L);
            inputDto.setUsers(List.of(10L));

            Session session = new Session();
            SessionDto outputDto = new SessionDto();
            Teacher teacher = new Teacher().setId(1L);
            List<User> users = List.of(new User().setId(10L));

            when(sessionRepository.existsById(3L)).thenReturn(true);
            when(sessionMapper.toEntity(inputDto)).thenReturn(session);
            when(teacherService.findEntityById(1L)).thenReturn(teacher);
            when(userService.findAllById(List.of(10L))).thenReturn(users);
            when(sessionRepository.save(session)).thenReturn(session);
            when(sessionMapper.toDto(session)).thenReturn(outputDto);

            SessionDto result = sessionService.update(3L, inputDto);

            ArgumentCaptor<Session> captor = ArgumentCaptor.forClass(Session.class);
            verify(sessionRepository).save(captor.capture());

            assertThat(result).isEqualTo(outputDto);
            assertThat(captor.getValue().getId()).isEqualTo(3L);
            assertThat(captor.getValue().getTeacher()).isEqualTo(teacher);
            assertThat(captor.getValue().getUsers()).isEqualTo(users);
        }

        @DisplayName("Update should throw an EntityNotFoundException and not save anything when the session doesn't " +
                "exist")
        @Test
        void update_shouldThrow_whenSessionDoesNotExist() {
            when(sessionRepository.existsById(99L)).thenReturn(false);

            EntityNotFoundException ex = assertThrows(EntityNotFoundException.class,
                    () -> sessionService.update(99L, new SessionDto()));

            assertThat(ex.getMessage()).isEqualTo("This session doesn't exist");
            verify(sessionRepository, never()).save(any());
        }
    }


    @Nested
    @Tag("SessionDelete")
    @DisplayName("Test session delete")
    class SessionDelete {

        @DisplayName("Delete should call sessionRepository.deleteById() when the session exists")
        @Test
        void delete_shouldDeleteSession_whenSessionExists() {
            when(sessionRepository.existsById(1L)).thenReturn(true);

            sessionService.delete(1L);

            verify(sessionRepository, times(1)).deleteById(1L);
        }

        @DisplayName("Delete should throw an EntityNotFoundException and not delete anything when the session doesn't" +
                " " +
                "exist")
        @Test
        void delete_shouldThrow_whenSessionDoesNotExist() {
            when(sessionRepository.existsById(99L)).thenReturn(false);

            EntityNotFoundException ex = assertThrows(EntityNotFoundException.class,
                    () -> sessionService.delete(99L));

            assertThat(ex.getMessage()).isEqualTo("This session doesn't exist");
            verify(sessionRepository, never()).deleteById(any());
        }
    }


    @Nested
    @Tag("SessionFind")
    @DisplayName("Test session find")
    class SessionFind {
        @DisplayName("FindAll should call sessionRepository.findAll() and return a list of session Dto")
        @Test
        void findAll_shouldReturnMappedDtos() {
            List<Session> sessions = List.of(new Session(), new Session());
            List<SessionDto> dtos = List.of(new SessionDto(), new SessionDto());

            when(sessionRepository.findAll()).thenReturn(sessions);
            when(sessionMapper.toDto(sessions)).thenReturn(dtos);

            List<SessionDto> result = sessionService.findAll();

            assertThat(result).isEqualTo(dtos);
            verify(sessionRepository, times(1)).findAll();
        }

        @DisplayName("GetById should call sessionRepository.findById() and return a session Dto when the session " +
                "exists")
        @Test
        void getById_shouldReturnDto_whenSessionExists() {
            Session session = new Session();
            SessionDto dto = new SessionDto();

            when(sessionRepository.findById(1L)).thenReturn(Optional.of(session));
            when(sessionMapper.toDto(session)).thenReturn(dto);

            SessionDto result = sessionService.getById(1L);

            assertThat(result).isEqualTo(dto);
        }

        @DisplayName("GetById should throw an EntityNotFoundException when the session doesn't exist")
        @Test
        void getById_shouldThrow_whenSessionDoesNotExist() {
            when(sessionRepository.findById(99L)).thenReturn(Optional.empty());

            EntityNotFoundException ex = assertThrows(EntityNotFoundException.class,
                    () -> sessionService.getById(99L));

            assertThat(ex.getMessage()).isEqualTo("No session found for the id");
        }
    }

    @Nested
    @Tag("SessionParticipation")
    @DisplayName("Test session participation")
    class SessionParticipation {
        @DisplayName("Participate should add the current user to the session and save it")
        @Test
        void participate_shouldAddUserAndSave_whenUserIsNotRegistered() {
            User currentUser = new User().setId(1L);
            User otherUser = new User().setId(2L);
            Session session = new Session().setUsers(new ArrayList<>(List.of(otherUser)));

            when(userService.me()).thenReturn(currentUser);
            when(sessionRepository.findById(10L)).thenReturn(Optional.of(session));

            sessionService.participate(10L);

            assertThat(session.getUsers()).containsExactly(otherUser, currentUser);
            verify(sessionRepository, times(1)).save(session);
        }

        @DisplayName("Participate should throw a BadRequestException and not save when the user is already registered")
        @Test
        void participate_shouldThrow_whenUserAlreadyRegistered() {
            List<User> users = new ArrayList<>();
            users.add(new User().setId(1L));
            Session session = new Session().setUsers(users);

            when(userService.me()).thenReturn(new User().setId(1L));
            when(sessionRepository.findById(10L)).thenReturn(Optional.of(session));

            BadRequestException ex = assertThrows(BadRequestException.class, () -> sessionService.participate(10L));
            assertThat(ex.getMessage()).isEqualTo("This user is already register for this session");
            verify(sessionRepository, never()).save(any());
        }

        @DisplayName("Participate should throw an EntityNotFoundException when the session doesn't exist")
        @Test
        void participate_shouldThrow_whenSessionDoesNotExist() {
            when(userService.me()).thenReturn(new User().setId(1L));
            when(sessionRepository.findById(99L)).thenReturn(Optional.empty());

            assertThrows(EntityNotFoundException.class,
                    () -> sessionService.participate(99L));

            verify(sessionRepository, never()).save(any());
        }


        @DisplayName("NoLongerParticipate should remove the current user from the session and save it")
        @Test
        void noLongerParticipate_shouldRemoveUserAndSave_whenUserIsRegistered() {
            User currentUser = new User().setId(1L);
            User otherUser = new User().setId(2L);
            Session session = new Session().setUsers(new ArrayList<>(List.of(currentUser, otherUser)));

            when(userService.me()).thenReturn(currentUser);
            when(sessionRepository.findById(10L)).thenReturn(Optional.of(session));

            sessionService.noLongerParticipate(10L);

            assertThat(session.getUsers()).containsExactly(otherUser);
            verify(sessionRepository, times(1)).save(session);
        }

        @DisplayName("NoLongerParticipate should throw a BadRequestException and not save when the user is not " +
                "registered")
        @Test
        void noLongerParticipate_shouldThrow_whenUserIsNotRegistered() {
            User currentUser = new User().setId(1L);
            Session session = new Session().setUsers(new ArrayList<>(List.of(new User().setId(2L))));

            when(userService.me()).thenReturn(currentUser);
            when(sessionRepository.findById(10L)).thenReturn(Optional.of(session));

            assertThrows(BadRequestException.class,
                    () -> sessionService.noLongerParticipate(10L));

            verify(sessionRepository, never()).save(any());
        }

        @DisplayName("NoLongerParticipate should throw an EntityNotFoundException when the session doesn't exist")
        @Test
        void noLongerParticipate_shouldThrow_whenSessionDoesNotExist() {
            when(userService.me()).thenReturn(new User().setId(1L));
            when(sessionRepository.findById(99L)).thenReturn(Optional.empty());

            assertThrows(EntityNotFoundException.class,
                    () -> sessionService.noLongerParticipate(99L));

            verify(sessionRepository, never()).save(any());
        }
    }
}