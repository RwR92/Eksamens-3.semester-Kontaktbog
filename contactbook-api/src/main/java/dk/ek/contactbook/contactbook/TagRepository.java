package dk.ek.contactbook.contactbook;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

interface TagRepository extends JpaRepository<Tag, Long> {
    List<Tag> search(Long Id, String search);
}
