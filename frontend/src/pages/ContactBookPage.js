// pages/ContactBookPage.js
import { createContactForm } from "../components/ContactForm.js";
import { openDialog } from "../components/Dialog.js";
import { setTitle } from "../router.js";
import { createContact, getContacts, deleteContact, editContact } from "../services/contacts.js";
export function ContactBookPage(){
    setTitle("Kontakter")
    const element = document.createElement("section");
    element.textContent = "Loading...";

    load();

    async function load(){
        let contacts;

        try {
            contacts = await getContacts();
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

        if(contacts.length === 0){
            const empty = document.createElement("p");
            empty.textContent = "Du har ingen kontakter endnu.";
            element.replaceChildren(heading, addButton, empty);
            return;
        }

        const grid = document.createElement("ul");
        grid.className = "contact-grid";
        for(const contact of contacts){
            grid.append(createContactCard(contact, showContact));
        }

        element.replaceChildren(heading, addButton, grid);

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