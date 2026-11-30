import {setTitle} from "../router.js";

function errorPage(title, text){
    const section = document.createElement("section");
    // section.classList.add("error-page"); er måske brugbar

    const h1 = document.createElement("h1");
    h1.textContent = title;

    const paragraf = document.createElement("p");
    paragraf.textContent = text;

    section.append(h1, paragraf);
    return section;
}

export function NotFoundPage(){
    setTitle("Not found");

    return errorPage("Page not found", "There is nothing to be found on this page");
}