package rarlog.me.backend.service;

import jakarta.annotation.PreDestroy;
import org.apache.solr.client.solrj.SolrServerException;
import org.apache.solr.client.solrj.impl.HttpJdkSolrClient;
import org.apache.solr.client.solrj.request.SolrQuery;
import org.apache.solr.client.solrj.response.QueryResponse;
import org.apache.solr.common.params.CommonParams;
import org.springframework.stereotype.Service;
import rarlog.me.backend.dto.backendResponse.AlbumDto;
import rarlog.me.backend.dto.backendResponse.ArtistDto;
import rarlog.me.backend.dto.backendResponse.SearchDto;
import rarlog.me.backend.dto.backendResponse.SearchResultDto;
import rarlog.me.backend.dto.backendResponse.TrackDto;
import rarlog.me.backend.exception.SearchException;
import rarlog.me.backend.repository.AlbumRepository;
import rarlog.me.backend.repository.ArtistRepository;
import rarlog.me.backend.repository.TrackRepository;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class SearchService {

    private final ArtistRepository artistRepository;
    private final AlbumRepository albumRepository;
    private final TrackRepository trackRepository;
    private final HttpJdkSolrClient client;

    public SearchService(String solrUrl, String solrCollection, ArtistRepository artistRepository, AlbumRepository albumRepository, TrackRepository trackRepository) {
        this.artistRepository = artistRepository;
        this.albumRepository = albumRepository;
        this.trackRepository = trackRepository;
        this.client = new HttpJdkSolrClient.Builder(solrUrl.concat("/solr")).withDefaultCollection(solrCollection).build();
    }

    public void indexDatabase() throws SearchException {
        List<SearchDto> searchDtos = new ArrayList<>();
        artistRepository.findAll().stream().map(SearchDto::new).forEach(searchDtos::add);
        albumRepository.findAll().stream().map(SearchDto::new).forEach(searchDtos::add);
        trackRepository.findAll().stream().map(SearchDto::new).forEach(searchDtos::add);
        if (searchDtos.isEmpty()) {
            return;
        }

        try {
            client.deleteByQuery("*:*");
            client.addBeans(searchDtos);
            client.commit();
        } catch (SolrServerException | IOException e) {
            throw new SearchException(e.getMessage());
        }
    }

    public List<SearchResultDto> query(String queryValue, Optional<List<String>> optFilters) throws SearchException {
        String formattedQuery = queryValue.trim().replace(" ", "\\ ");
        SolrQuery solrQuery = new SolrQuery(Stream.of("%s", "%s~", "%s*")
                .map(q -> String.format(q, formattedQuery))
                .collect(Collectors.joining(", ")));

        solrQuery.add(CommonParams.DF, "name");
        solrQuery.add(CommonParams.INDENT, CommonParams.FALSE);
        solrQuery.add(CommonParams.ROWS, String.valueOf(10));
        solrQuery.add("q.op", "OR");
        solrQuery.add("useParams", "");

        if (optFilters.isPresent()) {
            final List<String> validFilters = List.of(SearchDto.TYPE_ARTIST, SearchDto.TYPE_ALBUM, SearchDto.TYPE_TRACK);
            final List<String> filters = optFilters.get().stream()
                    .map(s -> s.trim().toUpperCase())
                    .filter(validFilters::contains)
                    .toList();

            if (filters.size() < validFilters.size()) {
                solrQuery.add(CommonParams.FQ, String.format("type:(%s)", String.join(" OR ", filters)));
            }
        }

        Optional<QueryResponse> queryResponse;
        try {
            queryResponse = Optional.of(client.query(solrQuery));
        } catch (SolrServerException | IOException e) {
            throw new SearchException(e.getMessage());
        }

        List<SearchResultDto> result = new ArrayList<>();
        queryResponse.get().getBeans(SearchDto.class).forEach(res -> {
            switch (res.getType()) {
                case SearchDto.TYPE_ARTIST:
                    artistRepository.findById(res.getDbId()).ifPresent(a -> result.add(new ArtistDto(a)));
                    break;
                case SearchDto.TYPE_ALBUM:
                    albumRepository.findById(res.getDbId()).ifPresent(a -> result.add(new AlbumDto(a)));
                    break;
                case SearchDto.TYPE_TRACK:
                    trackRepository.findById(res.getDbId()).ifPresent(s -> result.add(new TrackDto(s)));
                    break;
            }
        });
        return result;
    }

    @PreDestroy
    private void cleanup() throws SearchException {
        try {
            client.close();
        } catch (IOException e) {
            throw new SearchException(e.getMessage());
        }
    }
}
