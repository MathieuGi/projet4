package com.openclassrooms.starterjwt.controllers;

import com.openclassrooms.starterjwt.dto.ErrorResponse;
import com.openclassrooms.starterjwt.dto.UserDto;
import com.openclassrooms.starterjwt.payload.response.MessageResponse;
import com.openclassrooms.starterjwt.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @GetMapping("/{id}")
    public ResponseEntity<UserDto> findById(@PathVariable("id") String id) {
        UserDto userDto = this.userService.findById(Long.valueOf(id));
        return ResponseEntity.ok(userDto);
    }

    @DeleteMapping("{id}")
    public ResponseEntity<MessageResponse> delete(@PathVariable("id") String id) {
        this.userService.delete(Long.valueOf(id));
        return ResponseEntity.ok(new MessageResponse("User successfully deleted"));
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(NumberFormatException.class)
    public ErrorResponse numberFormatExceptionHandler() {
        return new ErrorResponse("BAD_REQUEST", "User id should be a number");
    }
}
