package dk.ek.contactbook.contactbook;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/contact-book")
class ContactBookController {

   final ContactBookService contactBookService;

    ContactBookController(ContactBookService contactBookService) {
        this.contactBookService = contactBookService;
    }


    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    void createContact(@RequestBody ContactRequest request){
        contactBookService.create(request);
    }

    @PutMapping("/{id}")
    // mangler muligvis responseStatus, hvilken? Mangler måske have responseDto
    void editContact(@RequestBody ContactRequest request, @PathVariable Long id){
        contactBookService.edit(request, id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteContact(@PathVariable Long id){
        contactBookService.delete(id);
    }

    /*@GetMapping
    List<ContactResponse> getAll(){
        return contactBookService.getAll();
    } */

    @PostMapping("/{contactId}/tags")
    ContactResponse addTag(@PathVariable Long contactId, @RequestBody AddContactTagRequest request) {
        return contactBookService.addTag(contactId, request);
    }

    /*@DeleteMapping("/{contactId}/tags/{tagId}")
    ContactResponse removeTag(@PathVariable Long contactId, @PathVariable Long tagId) {
        return contactBookService.removeTag(contactId, tagId);
    } */
}
