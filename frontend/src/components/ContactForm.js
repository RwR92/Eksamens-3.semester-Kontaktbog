// Formular til at oprette en kontakt.
// kan genbrue den til senere stories vis og rediger.

// Felterne i ContactRequest (samme navne som i backenden)

import { createAvatar } from "./Avatar.js";
import { createPhotoField } from "./PhotoField.js";
import { createContactDates, formatDate } from "./ContactDates.js"; // NY


const FIELDS = [
    {name: "name", label: "Navn", type: "text", autocomplete: "name", required: true},
    {name: "email", label: "Email", type: "email", autocomplete: "email"},
    {name: "phoneNumber", label: "Telefon", type: "tel", autocomplete: "tel"},
    {name: "address", label: "Adresse", type: "text", autocomplete: "street-address"}
];

export function createContactForm({contact = null, onSubmit, onCancel, onDelete, onEdit}) {
    const isNew = contact === null;

    const form = document.createElement("form");
    form.className = "contact-form";

    const heading = document.createElement("h2");
    heading.textContent = isNew ? "Ny kontakt" : contact.name;

    const error = document.createElement("p");
    error.className = "form-error";
    error.hidden = true;

    const viewPhoto = isNew ? null : createAvatar(contact, "large");

    const viewDates = isNew ? null : createDateList(contact.dates ?? []);

    const fieldset = document.createElement("fieldset");
    fieldset.disabled = !isNew;

    let nameField = null;
    for (const field of FIELDS) {
        const element = createField(field, contact?.[field.name]);
        if (field.name === "name") {
            nameField = element;
        }
        fieldset.append(element);
    }

    // Kravspec: navnet må kun stå én gang. I visningen står det allerede i overskriften.
    nameField.hidden = !isNew;

    // "Profilbillede" vises kun, når man opretter eller redigerer
    const photoField = createPhotoField({
        photoUrl: contact?.photoUrl ?? null,
        onError(message) {
            error.textContent = message;
            error.hidden = false;
        }
    });
    photoField.element.hidden = !isNew;
    fieldset.append(photoField.element);

    // datoer kan kun tilføjes og fjernes, når man opretter eller redigerer
    const datesField = createContactDates({
        dates: contact?.dates ?? [],
        onError(message) {
            error.textContent = message;
            error.hidden = false;
        }
    });
    datesField.element.hidden = !isNew;
    fieldset.append(datesField.element);

    const saveButton = createButton("submit", "Tilføj kontakt");
    saveButton.hidden = true;

    const cancelButton = createButton("button", isNew ? "Annuller" : "Luk");
    cancelButton.addEventListener("click", onCancel);

    const deleteButton = createButton("button", "Slet kontakt");
    deleteButton.className = "danger-button"
    deleteButton.addEventListener("click",async () =>{
        if(!confirm(`Slet ${contact.name} ?`)){
            return;
        }

        deleteButton.disabled = true;
        error.hidden = true;

        try{
            await onDelete(contact);
        }catch (e){
            error.textContent = `Kunne ikke slette. ${e.message}`;
            error.hidden = false;
            deleteButton.disabled = false;
        }
    });

    const editButton = createButton("button", "Redigér kontakt");
    editButton.className = "edit-button";
    editButton.addEventListener("click", async () =>{

        fieldset.disabled = false;
        deleteButton.hidden = true;
        editButton.hidden = true;

        nameField.hidden = false;
        photoField.element.hidden = false;
        viewPhoto.hidden = true;

        // NY
        // TODO 1: vis redigeringsdelen (datesField.element) og skjul visningsdelen (viewDates)


        saveButton.hidden = false;
        saveButton.textContent = "Gem";
        onEdit?.();


    })

    const actions = document.createElement("div");
    actions.className = "form-actions";
    actions.append(saveButton);
    if (isNew) {
        saveButton.hidden = false;
    }
    if (!isNew) {
        actions.append(deleteButton, editButton);
    }
    actions.append(cancelButton);

    form.addEventListener("submit", async (event) => {
        event.preventDefault();

        // Byg data ud fra FIELDS og fjern mellemrum i hver ende
        const data = {};
        for (const field of FIELDS) {
            data[field.name] = form.elements[field.name].value.trim();
        }
        //console.log(data);
        saveButton.disabled = true;
        error.hidden = true;
        try {
            await onSubmit(data, photoField.getChange());
        } catch (e) {
            error.textContent = `Kunne ikke gemme. ${e.message}`;
            error.hidden = false;
        } finally {
            saveButton.disabled = false;
        }
    });

    form.append(heading);
    if (viewPhoto) {
        form.append(viewPhoto);
    }
    form.append(fieldset, error, actions);
    return form;
}

// "Fødselsdag – 15. december" pr. dato. Ingen knapper - det er kun visning.
function createDateList(dates) {
    const list = document.createElement("ul");
    list.className = "contact-dates__list";

    // TODO 2: hvis dates er tom, returnér listen tom (eller skjul den med list.hidden = true)

    // TODO 3: for hver dato -> lav et <li> med teksten `${date.label} – ${formatDate(date.date)}`
    //         og læg det i listen

    return list;
}

function createField({name, label, type, autocomplete, required = false}, value) {
    const labelElement = document.createElement("label");
    labelElement.textContent = label;

    const input = document.createElement("input");
    input.name = name;
    input.type = type;
    input.autocomplete = autocomplete;
    input.required = required;
    input.value = value ?? "";
    if (required) {
        input.pattern = ".*\\S.*"; //mindst et tegn der ikke er mellemrum.
    }

    labelElement.append(input);
    return labelElement;
}

function createButton(type, text) {
    const button = document.createElement("button");
    button.type = type;
    button.textContent = text;
    return button;
}


// function createButton


