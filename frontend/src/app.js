import { NotFoundPage } from "./pages/ErrorPages.js";
import { ContactBookPage } from "./pages/ContactBookPage.js";
import { render, router } from "./router.js";// Denne import skal altid ligge i bunden af imports

async function init(){


    router
        .on("/", () => render(ContactBookPage))
        .on("/contact-book", () => render(ContactBookPage))
        .on("/calendar", () => console.log("calendar route reached"))
        .notFound(() => render(NotFoundPage))
        .resolve()
}   

init();