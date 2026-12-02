package dk.ek.contactbook.contactbook;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

interface TagRepository extends JpaRepository<Tag, Long> {

    // The list of tags shown to the user, same style as ContactRepository
    List<Tag> findAllByOrderByNameAsc();

    // Vigtig fordi metoden dækker over både H2 og MySQL.
    // MySQL er ikke case-sensitiv men det er H2 i Jpa kald
    boolean existsByNameIgnoreCase(String name);

    // contact_tags points at the tag, so the links must be removed before the tag itself
    @Modifying
    @Query(value = "DELETE FROM contact_tags WHERE tag_id = :tagId", nativeQuery = true)
    void removeFromAllContacts(@Param("tagId") Long tagId);
}
