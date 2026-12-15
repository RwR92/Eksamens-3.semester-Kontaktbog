package dk.ek.contactbook.contactbook;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.Resource;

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
    ContactResponse createContact(@RequestBody ContactRequest request){
        return contactBookService.create(request);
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

    @GetMapping
    List<ContactResponse> getAll(){
        return contactBookService.getAll();
    }

    @PostMapping("/{contactId}/tags")
    ContactResponse addTag(@PathVariable Long contactId, @Valid @RequestBody AddContactTagRequest request) {
        return contactBookService.addTag(contactId, request);
    }

    @DeleteMapping("/{contactId}/tags/{tagId}")
    ContactResponse removeTag(@PathVariable Long contactId, @PathVariable Long tagId) {
        return contactBookService.removeTag(contactId, tagId);
    }

    @PostMapping("/{contactId}/dates")
    ContactResponse addDate(@PathVariable Long contactId, @Valid @RequestBody AddContactDateRequest request){
        return contactBookService.addDate(contactId,request);
    }

    @DeleteMapping("/{contactId}/dates/{dateId}")
    ContactResponse removeDate(@PathVariable Long contactId, @PathVariable Long dateId){
        return contactBookService.removeDate(contactId, dateId);
    }

    // Modtager billedet. "file" skal matche navnet, frontenden sender filen under
    @PostMapping("/{contactId}/photo")
    ContactResponse uploadPhoto(@PathVariable Long contactId, @RequestParam("file") MultipartFile file) {
        return contactBookService.uploadPhoto(contactId, file);
    }

    // Sender selve billedfilen til browseren, fx til <img src="/api/contact-book/5/photo">
    @GetMapping("/{contactId}/photo")
    ResponseEntity<Resource> getPhoto(@PathVariable Long contactId) {
        Resource photo = contactBookService.getPhoto(contactId);
        MediaType type = photo.getFilename().endsWith(".png") ? MediaType.IMAGE_PNG : MediaType.IMAGE_JPEG;
        return ResponseEntity.ok().contentType(type).body(photo);
    }

    @DeleteMapping("/{contactId}/photo")
    ContactResponse removePhoto(@PathVariable Long contactId) {
        return contactBookService.removePhoto(contactId);
    }
}
