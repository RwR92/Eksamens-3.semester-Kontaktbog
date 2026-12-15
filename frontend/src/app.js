import { NotFoundPage } from "./pages/ErrorPages.js";
import { ContactBookPage } from "./pages/ContactBookPage.js";
import { CalendarPage } from "./pages/CalendarPage.js";
import { render, router } from "./router.js";// Denne import skal altid ligge i bunden af imports

function init(){


    router
        .on("/", () => render(ContactBookPage))
        .on("/contact-book/:id", ({ data }) => render(ContactBookPage, { openContactId: Number(data.id) }))
        .on("/contact-book", () => render(ContactBookPage))
        .on("/calendar", () => render(CalendarPage))
        .notFound(() => render(NotFoundPage))
        .resolve();
}

init();