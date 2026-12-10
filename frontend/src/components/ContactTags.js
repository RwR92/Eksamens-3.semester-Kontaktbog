import { createTagSelect } from "./TagSelect.js";

export function createContactTags({ contact, tags, onChange }) {
    const section = document.createElement("div");
    section.className = "contact-tags";

    const heading = document.createElement("h3");
    heading.textContent = "Tags";

    const error = document.createElement("p");
    error.className = "form-error";
    error.hidden = true;

    // Dropdown med alle tags, hvor kontaktens nuværende tags er krydset af
    const select = createTagSelect({
        tags,
        selectedIds: contact.tags.map((tag) => tag.id),
        placeholder: "Ingen tags",
        async onChange(ids) {
            error.hidden = true;
            try {
                await onChange(ids);
            } catch (e) {
                error.textContent = `Kunne ikke opdatere tags. ${e.message}`;
                error.hidden = false;
            }
        }
    });

    const fieldset = document.createElement("fieldset");
    fieldset.disabled = true;
    fieldset.append(select);

    section.append(heading, fieldset, error);
    return {
        element: section,
        enable() {
            fieldset.disabled = false;
        }
    };
}