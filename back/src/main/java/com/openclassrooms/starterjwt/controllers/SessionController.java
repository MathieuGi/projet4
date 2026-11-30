package com.openclassrooms.starterjwt.controllers;


import com.openclassrooms.starterjwt.dto.ErrorResponse;
import com.openclassrooms.starterjwt.dto.SessionDto;
import com.openclassrooms.starterjwt.payload.response.MessageResponse;
import com.openclassrooms.starterjwt.services.SessionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.format.annotation.NumberFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/session")
@Log4j2
@RequiredArgsConstructor
public class SessionController {
    private final SessionService sessionService;

    @GetMapping("/{id}")
    @NumberFormat
    public ResponseEntity<SessionDto> findById(@PathVariable("id") String id) {
        SessionDto sessionDto = this.sessionService.getById(Long.valueOf(id));
        return ResponseEntity.ok(sessionDto);
    }

    @GetMapping()
    public ResponseEntity<List<SessionDto>> findAll() {
        List<SessionDto> sessionsDto = this.sessionService.findAll();
        return ResponseEntity.ok(sessionsDto);
    }

    @PostMapping()
    public ResponseEntity<SessionDto> create(@Valid @RequestBody SessionDto sessionDto) {
        SessionDto savedSessionDto = this.sessionService.create(sessionDto);
        return ResponseEntity.ok().body(savedSessionDto);
    }

    @PutMapping("{id}")
    public ResponseEntity<SessionDto> update(@PathVariable("id") String id, @Valid @RequestBody SessionDto sessionDto) {
        SessionDto savedSessionDto = this.sessionService.update(Long.parseLong(id), sessionDto);
        return ResponseEntity.ok().body(savedSessionDto);
    }

    @DeleteMapping("{id}")
    public ResponseEntity<MessageResponse> delete(@PathVariable("id") String id) {
        this.sessionService.delete(Long.parseLong(id));
        return ResponseEntity.ok(new MessageResponse("Session successfully deleted"));

    }

    @PostMapping("{id}/participate/me")
    public ResponseEntity<MessageResponse> participate(@PathVariable("id") String id) {
        this.sessionService.participate(Long.parseLong(id));
        return ResponseEntity.ok(new MessageResponse("You have been registered for this session"));
    }

    @DeleteMapping("{id}/participate/me")
    public ResponseEntity<MessageResponse> noLongerParticipate(@PathVariable("id") String id) {
        this.sessionService.noLongerParticipate(Long.parseLong(id));
        return ResponseEntity.ok(new MessageResponse("You have been unregistered for this session"));
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(NumberFormatException.class)
    public ErrorResponse numberFormatExceptionHandler() {
        return new ErrorResponse("BAD_REQUEST", "Session id should be a number");
    }
}
