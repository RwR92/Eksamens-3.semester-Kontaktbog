import { setTitle } from "../router.js";

export function ContactBookPage(){
    setTitle("Kontaktbog side")
    const element = document.createElement("section");
    element.textContent = "Loading...";

    return element;
}