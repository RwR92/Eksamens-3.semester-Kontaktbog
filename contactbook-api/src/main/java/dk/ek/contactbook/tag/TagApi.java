package dk.ek.contactbook.tag;

// Implemented by:

import java.util.Collection;
import java.util.Map;

public interface TagApi {

    TagInfo getTag(Long tagId);

    Map<Long, TagInfo> findTags(Collection<Long> tagIds);
}
