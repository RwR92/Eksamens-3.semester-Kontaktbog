package dk.ek.contactbook.tag;

import dk.ek.contactbook.common.exception.InvalidInputException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class TagTest {

    @Test
    void createTestBlankName() {
        assertThrows(InvalidInputException.class, () -> Tag.create("", "#ffc0cb"));
    }

    @Test
    void createNameTooLong() {
        assertThrows(InvalidInputException.class, () -> Tag.create("01234567890123456789012345", "#ffc0cb")); //name er 26 characters lang
    }

    @Test
    void create_tagWithNoColorThrowsException(){
        assertThrows(InvalidInputException.class, () -> Tag.create("testName", ""));
    }

    @Test
    void create_tagWithInvalidColorIdThrowsException(){
        assertThrows(InvalidInputException.class, () -> Tag.create("testName", "3#2cd32")); // does not start with #
    }
}
