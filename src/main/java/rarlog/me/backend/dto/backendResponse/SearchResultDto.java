package rarlog.me.backend.dto.backendResponse;

import lombok.Data;

@Data
public abstract class SearchResultDto {

    protected String type;
    protected  int id;
    protected String name;
    protected String image;
}
