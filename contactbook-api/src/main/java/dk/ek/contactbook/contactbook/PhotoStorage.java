package dk.ek.contactbook.contactbook;

import dk.ek.contactbook.common.exception.InvalidInputException;
import dk.ek.contactbook.common.exception.NotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.*;

// Gemmer profilbilleder som filer i en mappe på disken (som i https://spring.io/guides/gs/uploading-files)
@Service
class PhotoStorage {

    private final Path rootLocation;

    // Mappen kommer fra storage.location i application.properties
    PhotoStorage(@Value("${storage.location}") String location) throws IOException {
        this.rootLocation = Paths.get(location).toAbsolutePath();
        Files.createDirectories(rootLocation);      // opretter mappen, hvis den ikke findes
    }

    // Gemmer filen og returnerer det filnavn, den fik
    String store(Long contactId, MultipartFile file) {
        if (file.isEmpty()) {
            throw new InvalidInputException("Vælg et billede");
        }
        String extension = extensionFor(file.getContentType());

        // Vi bestemmer selv filnavnet (kontaktens id + tidspunkt) i stedet for at bruge
        // brugerens. Så kan et ondsindet filnavn som "../../noget" aldrig skrive uden for mappen,
        // og et nyt billede får altid en ny URL, så browseren ikke viser det gamle fra sin cache.
        String fileName = contactId + "-" + System.currentTimeMillis() + extension;

        try (InputStream input = file.getInputStream()) {
            Files.copy(input, rootLocation.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException("Kunne ikke gemme billedet", e);
        }
        return fileName;
    }

    Resource load(String fileName) {
        Path file = rootLocation.resolve(fileName);
        if (!Files.exists(file)) {
            throw new NotFoundException("Billedet findes ikke");
        }
        return new FileSystemResource(file);
    }

    void delete(String fileName) {
        try {
            Files.deleteIfExists(rootLocation.resolve(fileName));
        } catch (IOException e) {
            throw new UncheckedIOException("Kunne ikke slette billedet", e);
        }
    }

    // Kun JPG og PNG er tilladt
    private static String extensionFor(String contentType) {
        if ("image/jpeg".equals(contentType)) {
            return ".jpg";
        }
        if ("image/png".equals(contentType)) {
            return ".png";
        }
        throw new InvalidInputException("Billedet skal være JPG eller PNG");
    }
}