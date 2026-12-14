package dk.ek.contactbook.contactbook;

import dk.ek.contactbook.common.exception.InvalidInputException;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;


class ContactTest {


    @Test
    void addDate_addsDateWithLabelToContact(){
        Contact contact = Contact.create("Rune","Rune@mail.dk","22445588","En vej 2");
        LocalDate date = LocalDate.of(1990,12,15);
        contact.addDate("Fødselsdag", date);

        assertThat(contact.getDates()).hasSize(1);

        ContactDate added = contact.getDates().get(0);
        assertThat(added.getLabel()).isEqualTo("Fødselsdag");
        assertThat(added.getDate()).isEqualTo(LocalDate.of(1990,12,15));


    }

    @Test
    void addDate_withBlankLabel_throwsException(){
        Contact contact = Contact.create("Rune", "Rune@mail.dk", "22445588", "En vej 2");
        LocalDate date = LocalDate.of(1990,12,15);

        assertThrows(InvalidInputException.class, () -> contact.addDate(" ", date));
        assertThat(contact.getDates().isEmpty());
    }

    @Test
    void addDate_withoutDate_throwsException(){
        Contact contact = Contact.create("Rune", "Rune@mail.dk", "22445588", "En vej 2");

        assertThrows(InvalidInputException.class, () -> contact.addDate("Fødselsdag", null));
        assertThat(contact.getDates().isEmpty());
    }

    @Test
    void removeDate_removesOnlyThatDate() {
        Contact contact = Contact.create("Rune", "Rune@mail.dk", "22445588", "En vej 2");
        contact.addDate("Fødselsdag", LocalDate.of(1990, 12, 15));
        contact.addDate("Bryllupsdag", LocalDate.of(2015, 5, 3));

        // Uden database får datoerne ingen id, så vi sætter dem selv
        List<ContactDate> dates = contact.getDates();
        ReflectionTestUtils.setField(dates.get(0), "id", 1L);
        ReflectionTestUtils.setField(dates.get(1), "id", 2L);

        contact.removeDate(1L);

        assertThat(contact.getDates()).hasSize(1);
        assertThat(contact.getDates().get(0).getLabel()).isEqualTo("Bryllupsdag");
    }

}
