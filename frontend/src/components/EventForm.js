import { createContactSelect } from "./ContactSelect.js";

const FIELDS = [
    {name: "title", label: "Titel", type: "text", required: true},
    {name: "description", label: "Beskrivelse", type: "text"},
    {name: "startTime", label: "Starttidspunkt", type: "datetime-local", required: true},
    {name: "endTime", label: "Sluttidspunkt", type: "datetime-local", required: true}
];


export function EventForm({
    event = null,
    date = null,
    contacts = [],
    onSubmit,
    onCancel
}) {
    const isNew = event === null;
    const form = document.createElement("form");
    form.className = "contact-form";

    const heading = document.createElement("h2");
    heading.textContent = isNew
        ? "Opret Begivenhed"
        : "Rediger Begivenhed";

        const fieldset = document.createElement("fieldset");

        for(const field of FIELDS) {
            let value = event?.[field.name];

            if (isNew && date) {
                if (field.name === "startTime") {
                    value = `${toDateParam(date)}T09:00`;

                }
                if (field.name === "endTime") {
                    value = `${toDateParam(date)}T10:00`;
                }
            }

            fieldset.append(createField(field, value));
        }

            // Id på de valgte deltagere. Ved redigering starter vi med dem, begivenheden har.
            let contactIds = event?.contacts?.map(contact => contact.id) ?? [];

            // En <div> og ikke en <label>, da en label ville sende klik videre til første checkbox
            const participants = document.createElement("div");
            participants.className = "event-contacts";

            const participantsLabel = document.createElement("span");
            participantsLabel.textContent = "Deltagere";

            participants.append(participantsLabel, createContactSelect({
                contacts,
                selectedIds: contactIds,
                onChange: (ids) => {
                    contactIds = ids;
                }
            }));
            fieldset.append(participants);

        const error = document.createElement("p");
        error.className = "form-error";
        error.hidden = true;

        const saveButton = createButton(
            "submit",
            isNew ? "Opret Begivenhed" : "Gem Ændringer"
        );

        const cancelButton = createButton("button", "Anuller");
        cancelButton.addEventListener("click", onCancel);

        const actions = document.createElement("div");
        actions.className = "form-actions";
        actions.append(saveButton, cancelButton);

        form.addEventListener("submit", async (event) => {
            event.preventDefault();

            const data = {};
            for(const field of FIELDS){
                data[field.name] = 
                    form.elements[field.name].value.trim();
            }
            data.contactIds = contactIds;

            saveButton.disabled = true;
            error.hidden = true;

            try{
                await onSubmit(data);
            }catch(e){
                error.textContent = `kunne ikke gemme. ${e.message}`;
                error.hidden = false;
            } finally {
                saveButton.disabled = false;
            }
        });

            form.append(heading, fieldset, error, actions);

            return form;

        }

        function createField({name, label, type, required = false}, value){
            const labelElement = document.createElement("label");
            labelElement.textContent = label;

            const input = document.createElement("input");

            input.name = name;
            input.type = type;
            input.required = required;
            input.value = value ?? "";

            if(required && type === "text"){
                input.pattern = ".*\\S.*";
            }

            labelElement.append(input);

            return labelElement;
    }

    function createButton(type, text){
        const button = document.createElement("button");

        button.type = type;
        button.textContent = text;

        return button;
    }

    function toDateParam(date){
        const year = date.getFullYear();
        const month = String(date.getMonth() + 1).padStart(2,"0");
        const day = String(date.getDate()).padStart(2, "0");

        return `${year}-${month}-${day}`;
    }