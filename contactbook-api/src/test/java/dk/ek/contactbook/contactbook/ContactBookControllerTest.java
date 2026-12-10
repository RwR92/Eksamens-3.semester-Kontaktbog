package dk.ek.contactbook.contactbook;

//import dk.ek.contactbook.tag.TagResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ContactBookController.class)
public class ContactBookControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    ContactBookService service;

    /*@Test nick-refactor: test skal fixes
    void getAll_returnsContactsAsJson() throws Exception{
        when(service.getAll()).thenReturn(List.of(
                new ContactResponse(1L, "Anna Jensen", "anna@eksempel.dk", "20112233",
                        null, List.of(new TagResponse(3L, "Arbejde")))
        ));

        mockMvc.perform(get("/api/contact-book"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Anna Jensen"))
                .andExpect(jsonPath("$[0].phoneNumber").value("20112233"))
                .andExpect(jsonPath("$[0].tags[0].name").value("Arbejde"));
    } */

    @Test
    void delete_returns204() throws Exception{
        mockMvc.perform(delete("/api/contact-book/1"))
                .andExpect(status().isNoContent());

        verify(service).delete(1L);
    }
}
