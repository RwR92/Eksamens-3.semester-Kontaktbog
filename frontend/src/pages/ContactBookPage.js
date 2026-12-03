// pages/ContactBookPage.js
import { createContactForm } from "../components/ContactForm.js";
import { openDialog } from "../components/Dialog.js";
import { setTitle } from "../router.js";
import { createContact, getContacts, deleteContact, editContact } from "../services/contacts.js";
export function ContactBookPage(){
    setTitle("Kontakter")
    const element = document.createElement("section");
    element.textContent = "Loading...";

    // Alle kontakter fra backend og søgning filtrere i denne liste.
    let allContacts = [];

    //Søgefelt bygges en gang uden for load, så det beholder fokus og tekst mens listen tegnes om.
    const searchInput = document.createElement("input");
    searchInput.type = "search";
    searchInput.placeholder = "Søg på navn eller tag";
    searchInput.setAttribute("aria-label", "Søg i kontakter");
    searchInput.addEventListener("input", renderList);

    const list = document.createElement("div");

    load();

    async function load(){
        try {
            allContacts = await getContacts();
        } catch (error) {
            element.textContent = `Kunne ikke hente kontakter. ${error.message}`;
            return;
        }
        const heading = document.createElement("h1");
        heading.textContent = "Mine kontakter";

        const addButton = document.createElement("button");
        addButton.type = "button";
        addButton.textContent = "+ Tilføj kontakt";
        addButton.addEventListener("click", showNewContact);

        const toolbar = document.createElement("div");
        toolbar.className = "toolbar";
        toolbar.append(searchInput);

        element.replaceChildren(heading, addButton, toolbar, list);
        renderList();
    }

    function renderList(){
        if(allContacts.length === 0){
            list.replaceChildren(createMessage("Du har ingen kontakter endnu."));
            return;
        }

        const matches = filterContacts(allContacts, searchInput.value);

        if(matches.length === 0){
            list.replaceChildren(createMessage("Ingen kontakter matcher søgningen."));
            return;
        }

        const grid = document.createElement("ul");
        grid.className = "contact-grid";
        for(const contact of matches){
            grid.append(createContactCard(contact, showContact));
        }
        list.replaceChildren(grid);
    }

    function showNewContact(){
        openDialog((close) => createContactForm({
            async onSubmit(data){
                await createContact(data);
                close();
                load();
            },
            onCancel: close
        }));
    }

    function showContact(contact){
        openDialog((close) => createContactForm({
            contact,
            onCancel: close,
            async onDelete(contact){
                await deleteContact(contact.id);
                close();
                load();
            },
            async onSubmit(data) {
                await editContact(data, contact.id);
                load();
            }
        }));

    }
    return element;
}



function createContactCard(contact, onOpen){
const item = document.createElement("li");

const card = document.createElement("button");
card.type = "button";
card.className = "contact-card";
card.addEventListener("click", () => onOpen(contact));


const name = document.createElement("h3");
name.textContent = contact.name;

const phone = document.createElement("p");
phone.textContent = contact.phoneNumber ||"Intet nummer";

card.append(name, phone);
item.append(card);
return item;
}

//Returnerer de kontakter hvis navn eller tag indeholder søgeteksten.
function filterContacts(contacts, search){
    const text = search.trim().toLowerCase();

    if(text === ""){
        return contacts;
    }

    return contacts.filter((contact) =>
    contact.name.toLowerCase().includes(text) || (contact.tags ?? []).some((tag) => tag.name.toLowerCase().includes(text)));
}

function createMessage(text){
    const p = document.createElement("p");
    p.textContent = text;
    return p;
}