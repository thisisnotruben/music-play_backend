package rarlog.me.backend.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import rarlog.me.backend.dto.backendResponse.ErrorResponseDto;
import rarlog.me.backend.dto.backendResponse.PlaylistDto;
import rarlog.me.backend.dto.backendResponse.TrackDto;
import rarlog.me.backend.service.PlaylistService;
import rarlog.me.backend.service.UserIdService;

@RestController
@RequestMapping("/api/v1/playlist")
@RequiredArgsConstructor
public class PlaylistController {

    private final PlaylistService playlistService;
    private final UserIdService userIdService;

    @Operation(summary = "Get all playlists from user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Ok", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, array = @ArraySchema(schema = @Schema(implementation = PlaylistDto.class)))),
            @ApiResponse(responseCode = "404", description = "User not found", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorResponseDto.class)))
    })
    @GetMapping()
    public List<PlaylistDto> getPlaylists(@AuthenticationPrincipal Jwt jwt) {
        return playlistService.getPlaylists(userIdService.getUserId(jwt));
    }

    @Operation(summary = "Create a playlist")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Ok", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "404", description = "User not found", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorResponseDto.class)))
    })
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PlaylistDto> createPlaylist(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam("playlistName") String playlistName,
            @RequestParam("file") Optional<MultipartFile> playlistCover,
            @RequestParam("isLocalImage") boolean isLocalImage) {
        return ResponseEntity.status(HttpStatusCode.valueOf(201)).body(playlistService
                .createPlaylist(userIdService.getUserId(jwt), playlistName, playlistCover, isLocalImage));
    }

    @Operation(summary = "Edits a playlist")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Ok", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "404", description = "User or playlist not found", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorResponseDto.class)))
    })
    @PutMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PlaylistDto> editPlaylist(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam("playlistId") int playlistId,
            @RequestParam("newName") Optional<String> newName,
            @RequestParam("file") Optional<MultipartFile> playlistCover,
            @RequestParam("isLocalImage") boolean isLocalImage) {
        return ResponseEntity
                .status(HttpStatusCode.valueOf(201))
                .body(playlistService.editPlaylist(userIdService.getUserId(jwt), playlistId, newName, playlistCover,
                        isLocalImage));
    }

    @Operation(summary = "Delete a playlist")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Ok", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "404", description = "User or Playlist not found", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorResponseDto.class))),
    })
    @DeleteMapping()
    public ResponseEntity<Void> deletePlaylist(@AuthenticationPrincipal Jwt jwt,
            @RequestParam("playlistId") int playlistId) {
        playlistService.deletePlaylist(userIdService.getUserId(jwt), playlistId);
        return ResponseEntity.status(HttpStatusCode.valueOf(204)).build();
    }

    @Operation(summary = "Add track to playlist")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Ok", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "404", description = "Track or Playlist not found", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorResponseDto.class)))
    })
    @PutMapping(path = "/track", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<TrackDto> addTrackToPlaylist(@RequestParam("trackId") int trackId,
            @RequestParam("playlistId") int playlistId) {
        return ResponseEntity.status(HttpStatusCode.valueOf(201))
                .body(playlistService.addTrackToPlaylist(trackId, playlistId));
    }

    @Operation(summary = "Delete track from playlist")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Ok", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "404", description = "Track or Playlist not found", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorResponseDto.class)))
    })
    @DeleteMapping("/track")
    public ResponseEntity<Void> deleteTrackFromPlaylist(@RequestParam("trackId") int trackId,
            @RequestParam("playlistId") int playlistId) {
        playlistService.deleteTrackFromPlaylist(trackId, playlistId);
        return ResponseEntity.status(HttpStatusCode.valueOf(204)).build();
    }
}
