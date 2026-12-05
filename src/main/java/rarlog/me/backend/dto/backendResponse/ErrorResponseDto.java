package rarlog.me.backend.dto.backendResponse;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class ErrorResponseDto {

    private LocalDateTime time;
    private String message;
}
