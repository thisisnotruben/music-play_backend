package rarlog.me.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import rarlog.me.backend.entity.Artist;

@Repository
public interface ArtistRepository extends JpaRepository<Artist, Integer> {

}