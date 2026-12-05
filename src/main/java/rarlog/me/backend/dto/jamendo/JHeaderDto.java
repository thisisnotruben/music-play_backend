package rarlog.me.backend.dto.jamendo;

import lombok.Data;

@Data
public class JHeaderDto {

    private String status;
    private int code;
    private String error_message;
    private String warnings;
    private String results_count;
    private String next;
}
