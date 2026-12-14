package dk.ek.contactbook.contactbook;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.*;

@Entity
@Table(name = "contacts")
class Contact {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String email;
    private String phoneNumber;
    private String address;

    protected Contact(){}

    // Er i tvivl om hvorvidt Id burde være med her, eller eventuelt med i anden constructor.
    private Contact(String name, String email, String phoneNumber, String address) {
        updateDetails(name, email, phoneNumber, address);
    }

    static Contact create(String name, String email, String phoneNumber, String address){
        return new Contact(name, email, phoneNumber, address);
    }

    void updateDetails(String name, String email, String phoneNumber, String address){
        String validName = required(name, "name");
        String validEmail = normalizeEmail(email);
        String validPhoneNumber = phoneNumber;
        String validAddress = address;

        this.name = validName;
        this.email = validEmail;
        this.phoneNumber = validPhoneNumber;
        this.address = validAddress;
    }

    static String normalizeEmail(String email){
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private static String required(String value, String field){
        if(value == null || value.isBlank()){
            throw new IllegalArgumentException("Name is required"); // mangler ordentlig error-handling
        }
        return value.trim();
    }

    // Filnavnet på kontaktens billede i uploads-mappen. null = intet billede.
    // Ét felt = kun ét billede pr. kontakt.
    private String photoFileName;

    void changePhoto(String photoFileName) {
        this.photoFileName = photoFileName;
    }

    String getPhotoFileName() {
        return photoFileName;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getAddress() {
        return address;
    }

    // Sætter tagget på kontakten medmindre det allerede er der
    void addTag(Long tagId) {
        boolean alreadyAdded = tags.stream().anyMatch(tag -> tag.getTagId().equals(tagId));
        if (!alreadyAdded) {
            tags.add(new ContactTag(tagId));
        }
    }

    void removeTag(Long id) {
        tags.removeIf(tag -> tag.getTagId().equals(id));
    }

    // 'Set' bruges for at undgå dubletter.
    Set<ContactTag> getTags() {
        return Set.copyOf(tags);
    }

    // Koblingstabel mellem 'contacts' og 'tags', da de har many-to-many relation
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "contact_id", nullable = false) // refactor: evt. nullable
    @OrderBy("id")
    private Set<ContactTag> tags = new HashSet<>();

   void addDate(String label, LocalDate date){
       dates.add(new ContactDate(label,date));
    }

    void removeDate(Long dateId){
       dates.removeIf(date -> dateId.equals(date.getId()));
    }

   List<ContactDate> getDates(){
       return List.copyOf(dates);
    }

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name= "contact_id", nullable = false)
    @OrderBy("date")
    private List<ContactDate> dates = new ArrayList<>();
}
