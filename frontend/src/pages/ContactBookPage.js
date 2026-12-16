// pages/ContactBookPage.js
import { showToast } from "../components/Toast.js";
import { createContactForm } from "../components/ContactForm.js";
import { openDialog } from "../components/Dialog.js";
import { setTitle } from "../router.js";
import { createContact, getContacts, deleteContact, editContact, uploadPhoto, removePhoto, addDate, removeDate } from "../services/contacts.js";
import { getTags, createTag, addTagToContact, removeTagFromContact, deleteTag, renameTag } from "../services/tags.js";
import { createTagManager } from "../components/TagManager.js";
import { createTagSelect } from "../components/TagSelect.js";
import { createContactTags } from "../components/ContactTags.js";
import { createAvatar } from "../components/Avatar.js";

export function ContactBookPage({ openContactId = null } = {}){
    setTitle("Kontakter")
    const element = document.createElement("section");
    element.textContent = "Loading...";

    // Alle kontakter, tags og valgte tags
    let allContacts = [];
    let allTags = [];
    let selectedTagIds = [];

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
            [allContacts, allTags] = await Promise.all([getContacts(), getTags()]);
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

        const addTagButton = document.createElement("button");
        addTagButton.type = "button";
        addTagButton.textContent = "Tag-menu";
        addTagButton.addEventListener("click", showTags);

        const toolbar = document.createElement("div");
        toolbar.className = "toolbar";

        const tagFilter = createTagSelect({
            tags: allTags,
            selectedIds: selectedTagIds,
            placeholder: "Filtrér på tags",
            onChange(ids) {
                selectedTagIds = ids;
                renderList();
            }
        });

        toolbar.append(searchInput, tagFilter);

        element.replaceChildren(heading, addButton, addTagButton, toolbar, list);
        renderList();

        // NY: åbn kontakten, hvis siden blev åbnet fra kalenderen (/contact-book/:id)
        if (openContactId !== null) {
            const contact = allContacts.find((c) => c.id === openContactId);
            openContactId = null;
            if (contact) {
                showContact(contact);
            }
        }
    }

    function renderList(){
        if(allContacts.length === 0){
            list.replaceChildren(createMessage("Du har ingen kontakter endnu."));
            return;
        }

        const matches = filterContacts(allContacts, searchInput.value, selectedTagIds);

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

    // Dialog med formular til opretning, sletning og listen over alle tags
    function showTags() {
        openDialog((close) => {
            const content = document.createElement("div");

            function render() {
                content.replaceChildren(createTagManager({
                    tags: allTags,
                    onClose: close,
                    async onDelete(id){
                        const tag = allTags.find((t) => t.id === id);
                        await deleteTag(id);
                        showToast(`Tagget '${tag.name}' er slettet`, "success");
                        allTags = await getTags();
                        render(); // listen opdateres uden det slettede tag
                        load();
                    },
                    async onCreate(tag) {
                        await createTag(tag);
                        showToast(`Tagget '${tag.name}' er oprettet`, "success");
                        allTags = await getTags();
                        render();      // det nye tag dukker op i listen, og formularen tømmes
                        load();        // tag-filteret på siden får også det nye tag
                    },
                    async onEdit(id, name){
                        await renameTag(id, name);
                        showToast(`Taggets navn er ændret til '${name}'`, "success");
                        allTags = await getTags();
                        render();
                        load();
                    }
                }));
            }

            render();
            return content;
        });
    }

    function showNewContact(){
        openDialog((close) => createContactForm({
            async onSubmit(data, photo, dates){
                const created = await createContact(data);
                if(photo.file){
                    await uploadPhoto(created.id, photo.file);
                }

                for(const date of dates.added){
                    await addDate(created.id,date.label,date.date);
                }
                close();
                showToast(`Kontakten '${data.name}' er oprettet`, "success");
                load();
            },
            onCancel: close
        }));
    }

    // Dialog med kontaktens oplysninger og en dropdown til at sætte/fjerne tags
    function showContact(contact){
        openDialog((close) => {
            const content = document.createElement("div");

            const tags = createContactTags({
                contact,
                tags: allTags,
                async onChange(selectedIds) {
                    contact = await updateContactTags(contact, selectedIds);
                    load();            // opdaterer listen bag dialogen
                }
            });

            const form = createContactForm({
                contact,
                onCancel: close,
                onEdit: tags.enable,
                async onDelete(contact){
                    await deleteContact(contact.id);
                    close();
                    showToast(`Kontakten '${contact.name}' er slettet`, "success");
                    load();
                },
                async onSubmit(data, photo, dates) {
                    await editContact(data, contact.id);
                    if (photo.remove) {
                        await removePhoto(contact.id);
                    }
                    if (photo.file) {
                        await uploadPhoto(contact.id, photo.file);   // erstatter eksisterende billede
                    }

                    for(const id of dates.removedIds){
                        await removeDate(contact.id, id);
                    }

                    for(const date of dates.added){
                        await addDate(contact.id,date.label, date.date);
                    }

                    close();
                    showToast(`Kontakten '${data.name}' er opdateret`, "success");
                    load();
                }
            });



            content.append(form, tags.element);
            return content;
        });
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

    // Navn og nummer til venstre, profilbilledet til højre
    const text = document.createElement("div");
    text.append(name, phone);

    card.append(text, createAvatar(contact));
    item.append(card);
    return item;
}

// Returnerer de kontakter, der matcher søgeteksten OG har alle de valgte tags
function filterContacts(contacts, search, tagIds) {
    const text = search.trim().toLowerCase();

    return contacts.filter((contact) => {
        const tags = contact.tags ?? [];

        const matchesText = text === ""
            || contact.name.toLowerCase().includes(text);
            /*|| tags.some((tag) => tag.name.toLowerCase().includes(text));*/

        const hasAllTags = tagIds.every((id) => tags.some((tag) => tag.id === id));

        return matchesText && hasAllTags;
    });
}

// Sammenligner kontaktens nuværende tags med de valgte og sender kun ændringerne.
// Returnerer kontakten, som backenden ser den efter sidste ændring.
async function updateContactTags(contact, selectedIds) {
    const currentIds = (contact.tags ?? []).map((tag) => tag.id);
    let updated = contact;

    for (const id of selectedIds) {
        if (!currentIds.includes(id)) {
            updated = await addTagToContact(contact.id, id);
        }
    }
    for (const id of currentIds) {
        if (!selectedIds.includes(id)) {
            updated = await removeTagFromContact(contact.id, id);
        }
    }
    return updated;
}

function createMessage(text){
    const p = document.createElement("p");
    p.textContent = text;
    return p;
}