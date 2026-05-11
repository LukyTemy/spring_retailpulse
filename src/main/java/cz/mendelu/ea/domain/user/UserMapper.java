package cz.mendelu.ea.domain.user;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface UserMapper {

  @Mapping(target = "id", ignore = true)
  User toEntity(UserRequest request);

  @Mapping(target = "id", ignore = true)
  void updateEntityFromRequest(UserRequest request, @MappingTarget User user);

  UserResponse toResponse(User user);

  List<UserResponse> toResponseList(List<User> users);
}
