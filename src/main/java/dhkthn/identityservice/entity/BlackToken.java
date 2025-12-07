package dhkthn.identityservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.UUID;

@Entity
@Table(name = "black_tokens")
@NoArgsConstructor @AllArgsConstructor @Builder @Data
public class BlackToken {
    @Id //là jit
    private UUID id;
    private UUID userId;
    private Date issueTime;
    private Date expiryTime;
    @CreationTimestamp
    private LocalDateTime revokeTime;
}
