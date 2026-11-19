package com.openclassrooms.starterjwt.mapper;

import com.openclassrooms.starterjwt.dto.SessionDto;
import com.openclassrooms.starterjwt.models.Session;
import com.openclassrooms.starterjwt.models.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.Collections;
import java.util.List;

@Mapper(componentModel = "spring")
public interface SessionMapper extends EntityMapper<SessionDto, Session> {

    @Mapping(target = "teacher", ignore = true)
    @Mapping(target = "users", ignore = true)
    Session toEntity(SessionDto sessionDto);

    @Mapping(source = "teacher.id", target = "teacher_id")
    @Mapping(source = "users", target = "users", qualifiedByName = "userIds")
    SessionDto toDto(Session session);

    @Named("userIds")
    default List<Long> mapUsersIds(List<User> users) {
        if (users == null) {
            return Collections.emptyList();
        }
        return users.stream().map(User::getId).toList();
    }
}
