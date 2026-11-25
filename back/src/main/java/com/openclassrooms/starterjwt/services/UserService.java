package com.openclassrooms.starterjwt.services;

import com.openclassrooms.starterjwt.dto.UserDto;
import com.openclassrooms.starterjwt.exception.BadRequestException;
import com.openclassrooms.starterjwt.mapper.UserMapper;
import com.openclassrooms.starterjwt.models.User;
import com.openclassrooms.starterjwt.payload.request.SignupRequest;
import com.openclassrooms.starterjwt.repository.UserRepository;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public void delete(Long id) {
        User user = this.findEntityById(id);

        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        if (!Objects.equals(userDetails.getUsername(), user.getEmail())) {
            throw new BadRequestException("You can't delete this user");
        }

        this.userRepository.deleteById(id);
    }

    public UserDto findById(Long id) {
        User user = this.userRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("No user with " +
                "this id"));

        return this.userMapper.toDto(user);
    }

    public User findEntityById(Long id) {
        return this.userRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("No user with " +
                "this id"));
    }

    public List<User> findAllById(List<Long> userIds) {
        List<Long> distinctIds = userIds.stream().distinct().toList();
        List<User> users = userRepository.findAllById(userIds);

        if (distinctIds.size() != users.size()) {
            throw new EntityNotFoundException("One or more users not found");
        }

        return users;
    }

    public User findByEmail(String email) {
        return this.userRepository.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException(
                "This user doesn't exist"));
    }

    @Transactional
    public void save(SignupRequest signupRequest, String encodedPassword) {
        if (userRepository.existsByEmail(signupRequest.getEmail())) {
            throw new EntityExistsException("This email already exists");
        }

        User user = new User(signupRequest.getEmail(),
                signupRequest.getLastName(),
                signupRequest.getFirstName(),
                encodedPassword,
                false);

        userRepository.save(user);
    }

    public User me() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!(authentication instanceof AnonymousAuthenticationToken)) {
            String currentUserName = authentication.getName();
            return userRepository.findByEmail(currentUserName).orElseThrow(() -> new UsernameNotFoundException(
                    "This user doesn't exist"));
        }
        return null;
    }
}
