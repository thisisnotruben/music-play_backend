package rarlog.me.backend.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import lombok.RequiredArgsConstructor;
import rarlog.me.backend.dto.backendResponse.AlbumDto;
import rarlog.me.backend.dto.backendResponse.ArtistDto;
import rarlog.me.backend.dto.backendResponse.SearchResultDto;
import rarlog.me.backend.dto.backendResponse.TrackDto;
import rarlog.me.backend.service.SearchService;

@RestController
@RequestMapping("/api/v1/search")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;

    @Operation(summary = "Search for artist/album/track name with filters")
    @ApiResponse(responseCode = "200", description = "Ok", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, array = @ArraySchema(schema = @Schema(anyOf = {ArtistDto.class, AlbumDto.class, TrackDto.class}))))
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public List<SearchResultDto> getSearch(
            @RequestParam("query") String queryValue,
            @RequestParam("filter") Optional<List<String>> filters) {
        return searchService.query(queryValue, filters);
    }
}
