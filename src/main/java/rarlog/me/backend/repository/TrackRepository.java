package rarlog.me.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import rarlog.me.backend.entity.Track;

@Repository
public interface TrackRepository extends JpaRepository<Track, Integer> {

    List<Track> findAllByAlbumId(int albumId);
}
