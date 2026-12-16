// Dropdown med en checkbox pr. kontakt. Bruges til at vælge deltagere i begivenhedsformularen.
// Kalder aldrig API'et: den melder de valgte id'er tilbage via onChange.

export function createContactSelect({ contacts, selectedIds = [], onChange }) {
    const selected = new Set(selectedIds);

    const details = document.createElement("details");
    details.className = "contact-select";

    const summary = document.createElement("summary");
    details.append(summary);

    const options = document.createElement("div");
    options.className = "contact-select__options";

    if (contacts.length === 0) {
        const empty = document.createElement("p");
        empty.textContent = "Du har ingen oprettede kontakter";
        options.append(empty);
    }

    for (const contact of contacts) {
        const label = document.createElement("label");

        const checkbox = document.createElement("input");
        checkbox.type = "checkbox";
        checkbox.checked = selected.has(contact.id);
        checkbox.addEventListener("change", () => {
            if (checkbox.checked) {
                selected.add(contact.id);
            } else {
                selected.delete(contact.id);
            }
            updateSummary();
            onChange([...selected]);
        });

        label.append(checkbox, document.createTextNode(contact.name));
        options.append(label);
    }

    details.append(options);
    updateSummary();

    // Viser de valgte kontakter i lukket tilstand, fx "Anna, Bo"
    function updateSummary() {
        const names = contacts.filter(contact => selected.has(contact.id)).map(contact => contact.name);
        summary.textContent = names.length > 0 ? names.join(", ") : "Vælg deltagere";
    }

    return details;
}