package dk.ek.contactbook.contactbook;

import dk.ek.contactbook.common.exception.InvalidInputException;
import dk.ek.contactbook.tag.Tag;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class TagTest {

    @Test
    void createTestBlankName() {
        assertThrows(InvalidInputException.class, () -> Tag.create(""));
    }

    @Test
    void createNameTooLong() {
        assertThrows(InvalidInputException.class, () -> Tag.create("01234567890123456789012345")); //name er 26 characters lang
    }

}
