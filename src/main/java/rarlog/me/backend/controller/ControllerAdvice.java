package rarlog.me.backend.controller;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import rarlog.me.backend.dto.backendResponse.ErrorResponseDto;
import rarlog.me.backend.exception.AlbumNotFoundException;
import rarlog.me.backend.exception.ArtistNotFoundException;
import rarlog.me.backend.exception.PlaylistNotFoundException;
import rarlog.me.backend.exception.PlaylistNotImageException;
import rarlog.me.backend.exception.SearchException;
import rarlog.me.backend.exception.TrackNotFoundException;
import rarlog.me.backend.exception.UserNotFoundException;

@RestControllerAdvice()
@RequestMapping(produces = MediaType.APPLICATION_JSON_VALUE)
public class ControllerAdvice extends ResponseEntityExceptionHandler {

    @ExceptionHandler(value = {
            PlaylistNotFoundException.class,
            SearchException.class,
            TrackNotFoundException.class,
            UserNotFoundException.class,
            AlbumNotFoundException.class,
            ArtistNotFoundException.class,
    }, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponseDto handleNotFoundException(RuntimeException e) {
        return new ErrorResponseDto(LocalDateTime.now(), e.getMessage());
    }

    @ExceptionHandler(value = {
            PlaylistNotImageException.class
    }, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponseDto handleBadRequestException(RuntimeException e) {
        return new ErrorResponseDto(LocalDateTime.now(), e.getMessage());
    }
}