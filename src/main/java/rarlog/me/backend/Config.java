package rarlog.me.backend;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.client.RestClient;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import rarlog.me.backend.dto.jamendo.JAlbumsDto;
import rarlog.me.backend.dto.jamendo.JArtistsDto;
import rarlog.me.backend.dto.jamendo.JTracksDto;
import rarlog.me.backend.entity.Album;
import rarlog.me.backend.entity.Artist;
import rarlog.me.backend.entity.Track;
import rarlog.me.backend.repository.AlbumRepository;
import rarlog.me.backend.repository.ArtistRepository;
import rarlog.me.backend.repository.TrackRepository;
import rarlog.me.backend.service.SearchService;
import rarlog.me.backend.service.StorageService;

@Slf4j
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class Config {

    private final ArtistRepository artistRepository;
    private final AlbumRepository albumRepository;
    private final TrackRepository trackRepository;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .headers(HeadersConfigurer::disable) // for h-2 console
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**", "/actuator/health", "/h2-console/**")
                        .permitAll()
                        .anyRequest().authenticated())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .httpBasic(AbstractHttpConfigurer::disable)
                .oauth2ResourceServer(server -> server.jwt(Customizer.withDefaults()))
                .build();
    }

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**")
                        .allowedOrigins("http://localhost:8082",
                                "http://localhost:8083",
                                "https://music-play-frontend-demo.rarlog.me",
                                "https://music-play-backend-demo.rarlog.me")
                        .allowedMethods("GET", "POST", "PUT", "DELETE")
                        .allowedHeaders("*")
                        .allowCredentials(true);
            }
        };
    }

    @Bean
    public SearchService searchService(
            @Value("${services.search.host}") String host,
            @Value("${services.search.collection}") String collection) {
        return new SearchService(host, collection, artistRepository, albumRepository, trackRepository);
    }

    @Bean
    public StorageService storageService(
            @Value("${services.storage.host}") String host,
            @Value("${services.storage.regionName}") String regionName,
            @Value("${services.storage.accessKey}") String accessKey,
            @Value("${services.storage.secretKey}") String secretKey,
            @Value("${services.storage.imageBucket}") String imageBucket) {
        return new StorageService(host, accessKey, secretKey, regionName, imageBucket);
    }

    @Bean
    public OpenAPI openAPI() {
        List<SecurityRequirement> securityRequirementList = Arrays.asList(
                new SecurityRequirement().addList("BearerAuth"));

        Map<String, SecurityScheme> securitySchemeMap = new HashMap<>();
        securitySchemeMap.put("BearerAuth", new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .bearerFormat("JWT")
                .scheme("bearer"));

        return new OpenAPI()
                .info(new Info().title("Music Play API")
                        .description("Used for the querying of account/music services.")
                        .version("1.0"))
                .security(securityRequirementList)
                .components(new Components().securitySchemes(securitySchemeMap));
    }

    @Bean
    public CommandLineRunner init(
            @Value("${services.jamendo.seeded}") boolean jamendoSeeded,
            @Value("${services.jamendo.base-path}") String jamendoHost,
            @Value("${services.jamendo.key}") String jamendoApiKey,
            @Value("${services.jamendo.limit}") int jamendoLimit,
            @Value("${services.search.seeded}") boolean searchSeeded,
            SearchService searchService) {

        return (args) -> {
            if (!jamendoSeeded) {

                log.info("Fetching from Jamendo");
                // https://developer.jamendo.com/v3.0/docs#introduction-genericform
                RestClient jamendoClient = RestClient.builder().baseUrl(jamendoHost).build();

                // https://developer.jamendo.com/v3.0/artists
                JArtistsDto jArtistsDto = jamendoClient.get()
                        .uri(uriBuilder -> uriBuilder
                                .path("/artists")
                                .queryParam("client_id", jamendoApiKey)
                                .queryParam("limit", jamendoLimit)
                                .queryParam("hasimage", true) // this doesn't do anything~
                                .build())
                        .retrieve().body(JArtistsDto.class);

                assert jArtistsDto != null;
                AtomicInteger counter = new AtomicInteger(1);
                jArtistsDto.getResults().forEach(jArtistDto -> {
                    Artist artist = artistRepository.save(new Artist(jArtistDto));

                    // https://developer.jamendo.com/v3.0/albums
                    JAlbumsDto jAlbumsDto = jamendoClient.get()
                            .uri(uriBuilder -> uriBuilder
                                    .path("/albums")
                                    .queryParam("client_id", jamendoApiKey)
                                    .queryParam("artist_id", jArtistDto.getId())
                                    .build())
                            .retrieve().body(JAlbumsDto.class);

                    assert jAlbumsDto != null;
                    jAlbumsDto.getResults().forEach(jAlbumDto -> {
                        Album album = albumRepository.save(new Album(jAlbumDto, artist));

                        // https://developer.jamendo.com/v3.0/tracks
                        JTracksDto jTracksDto = jamendoClient.get()
                                .uri(uriBuilder -> uriBuilder
                                        .path("/tracks")
                                        .queryParam("client_id", jamendoApiKey)
                                        .queryParam("album_id", jAlbumDto.getId())
                                        .build())
                                .retrieve().body(JTracksDto.class);

                        assert jTracksDto != null;
                        trackRepository.saveAll(jTracksDto.getResults()
                                .stream().map(jTrackDto -> new Track(jTrackDto, album)).toList());
                    });

                    try {
                        // To avoid 429 Too Many Requests.
                        TimeUnit.SECONDS.sleep(2);
                    } catch (InterruptedException _) {
                    }
                    log.info(String.format("Fetched %d/%d", counter.getAndIncrement(), jamendoLimit));
                });
                log.info("Fetching from Jamendo finished");
            }

            if (!searchSeeded) {
                log.info("Indexing Solr");
                searchService.indexDatabase();
            }
        };
    }
}
