package com.openclassrooms.starterjwt.services;

import com.openclassrooms.starterjwt.dto.SessionDto;
import com.openclassrooms.starterjwt.exception.BadRequestException;
import com.openclassrooms.starterjwt.mapper.SessionMapper;
import com.openclassrooms.starterjwt.models.Session;
import com.openclassrooms.starterjwt.models.User;
import com.openclassrooms.starterjwt.repository.SessionRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SessionService {
    private final SessionRepository sessionRepository;
    private final TeacherService teacherService;
    private final UserService userService;
    private final SessionMapper sessionMapper;

    public int add(int a, int b) {
        return a + b;
    }

    @Transactional
    public SessionDto create(SessionDto sessionDto) {
        Session session = this.sessionMapper.toEntity(sessionDto);
        attachRelations(session, sessionDto.getTeacher_id(), sessionDto.getUsers());

        Session savedSession = this.sessionRepository.save(session);
        return this.sessionMapper.toDto(savedSession);
    }

    @Transactional
    public SessionDto update(Long id, SessionDto sessionDto) {
        if (!sessionRepository.existsById(id)) {
            throw new EntityNotFoundException("This session doesn't exist");
        }

        Session session = this.sessionMapper.toEntity(sessionDto);

        session.setId(id);
        attachRelations(session, sessionDto.getTeacher_id(), sessionDto.getUsers());

        Session savedSession = this.sessionRepository.save(session);
        return this.sessionMapper.toDto(savedSession);
    }

    public void delete(Long id) {
        if (!this.sessionRepository.existsById(id)) {
            throw new EntityNotFoundException("This session doesn't exist");
        }

        this.sessionRepository.deleteById(id);
    }

    public List<SessionDto> findAll() {
        List<Session> sessions = this.sessionRepository.findAll();
        return sessionMapper.toDto(sessions);
    }

    public SessionDto getById(Long id) {
        Session session = this.sessionRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("No " +
                "session found " +
                "for the id"));

        return this.sessionMapper.toDto(session);
    }

    public void participate(Long id) {
        User user = this.userService.me();
        Session session = this.sessionRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("No Session" +
                        " found for this id"));

        boolean alreadyParticipate = session.getUsers().stream().anyMatch(u -> u.getId().equals(user.getId()));
        if (alreadyParticipate) {
            throw new BadRequestException("This user is already register for this session");
        }

        session.getUsers().add(user);

        this.sessionRepository.save(session);
    }

    public void noLongerParticipate(Long id) {
        User user = this.userService.me();
        Session session = this.sessionRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("No Session" +
                        " found for this id"));

        boolean alreadyParticipate = session.getUsers().stream().anyMatch(u -> u.getId().equals(user.getId()));
        if (!alreadyParticipate) {
            throw new BadRequestException();
        }

        session.setUsers(
                session.getUsers().stream().filter(u -> !u.getId().equals(user.getId())).collect(Collectors.toList()));

        this.sessionRepository.save(session);
    }

    private void attachRelations(Session session, Long teacherId, List<Long> userIds) {
        session.setTeacher(teacherId == null ? null : teacherService.findEntityById(teacherId));
        session.setUsers(userIds == null
                ? new ArrayList<>()
                : userService.findAllById(userIds));
    }
}
