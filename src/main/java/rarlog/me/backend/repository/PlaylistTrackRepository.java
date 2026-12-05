package rarlog.me.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import rarlog.me.backend.entity.PlaylistTrack;
import rarlog.me.backend.entity.PlaylistTrackKey;

@Repository
public interface PlaylistTrackRepository extends JpaRepository<PlaylistTrack, PlaylistTrackKey> {

}
