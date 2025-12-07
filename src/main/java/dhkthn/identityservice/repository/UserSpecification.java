package dhkthn.identityservice.repository;

import dhkthn.identityservice.entity.Role;
import dhkthn.identityservice.entity.Status;
import dhkthn.identityservice.entity.User;
import lombok.NonNull;
import org.springframework.data.jpa.domain.Specification;

public class UserSpecification {
    public static Specification<@NonNull User> keyword(String keyword){
        return ((root, query, criteriaBuilder) -> {
            if (keyword == null || keyword.isBlank()) return null;

            String like = "%" + keyword.toLowerCase() + "%";

            return criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("email")), like),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("username")), like)
            );
        });
    }

    public static Specification<@NonNull User> status(Status status){
        return ((root, query, criteriaBuilder) -> {
           if(status == null ) return null;
           return criteriaBuilder.equal(root.get("status"), status.name());
        });
    }

    public static Specification<@NonNull User> role(Role role){
        return ((root, query, criteriaBuilder) -> {
           if(role == null) return null;
           return criteriaBuilder.equal(root.get("role"), role.name());
        });
    }
}
