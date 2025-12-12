package dhkthn.identityservice.dto.response;

import dhkthn.identityservice.entity.User;
import lombok.Builder;

@Builder
public record UserAndToken (User user, String token) {
}
