package rarlog.me.backend.controller;

import java.time.Duration;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import rarlog.me.backend.dto.backendResponse.AlbumDto;
import rarlog.me.backend.dto.backendResponse.ArtistDto;
import rarlog.me.backend.dto.backendResponse.ErrorResponseDto;
import rarlog.me.backend.dto.backendResponse.TrackDto;
import rarlog.me.backend.service.ExploreService;

@RestController
@RequestMapping("/api/v1/explore")
@RequiredArgsConstructor
public class ExploreController {

    @Value("${controller.cacheDays}")
    private int cacheDays;

    private final ExploreService exploreService;

    @Operation(summary = "Get all artists")
    @ApiResponse(responseCode = "200", description = "Ok", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, array = @ArraySchema(schema = @Schema(implementation = ArtistDto.class))))
    @GetMapping("/artists")
    public ResponseEntity<List<ArtistDto>> getArtists() {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(Duration.ofDays(cacheDays)))
                .body(exploreService.getArtists());
    }

    @Operation(summary = "Get artist")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Ok", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "404", description = "Artist not found", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorResponseDto.class)))
    })
    @GetMapping(path = "/artist", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ArtistDto> getArtist(@RequestParam("artistId") int artistId) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(Duration.ofDays(cacheDays)))
                .body(exploreService.getArtist(artistId));
    }

    @Operation(summary = "Get all albums from artist")
    @ApiResponse(responseCode = "200", description = "Ok", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, array = @ArraySchema(schema = @Schema(implementation = AlbumDto.class))))
    @GetMapping("/albums")
    public ResponseEntity<List<AlbumDto>> getAlbums(@RequestParam("artistId") int artistId) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(Duration.ofDays(cacheDays)))
                .body(exploreService.getAlbums(artistId));
    }

    @Operation(summary = "Get album")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Ok", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "404", description = "Album not found", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorResponseDto.class)))
    })
    @GetMapping(path = "/album", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AlbumDto> getAlbum(@RequestParam("albumId") int albumId) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(Duration.ofDays(cacheDays)))
                .body(exploreService.getAlbum(albumId));
    }

    @Operation(summary = "Get all tracks from album")
    @ApiResponse(responseCode = "200", description = "Ok", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, array = @ArraySchema(schema = @Schema(implementation = TrackDto.class))))
    @GetMapping("/tracks")
    public ResponseEntity<List<TrackDto>> getTracks(@RequestParam("albumId") int albumId) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(Duration.ofDays(cacheDays)))
                .body(exploreService.getTracks(albumId));
    }
}