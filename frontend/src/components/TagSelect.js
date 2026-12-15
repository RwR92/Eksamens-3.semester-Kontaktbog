// Dropdown med en checkbox pr. tag. Bruges både som filter på kontaktlisten
// og til at vælge tags i kontaktformularen.
// Kalder aldrig API'et: den melder de valgte id'er tilbage via onChange.

export function createTagSelect({ tags, selectedIds = [], placeholder = "Vælg tags", onChange }) {
    const selected = new Set(selectedIds);

    const details = document.createElement("details");
    details.className = "tag-select";

    const summary = document.createElement("summary");
    details.append(summary);

    const options = document.createElement("div");
    options.className = "tag-select__options";

    if (tags.length === 0) {
        const empty = document.createElement("p");
        empty.textContent = "Ingen tags endnu";
        options.append(empty);
    }

    for (const tag of tags) {
        const label = document.createElement("label");

        const checkbox = document.createElement("input");
        checkbox.type = "checkbox";
        checkbox.checked = selected.has(tag.id);
        checkbox.addEventListener("change", () => {
            if (checkbox.checked) {
                selected.add(tag.id);
            } else {
                selected.delete(tag.id);
            }
            updateSummary();
            onChange([...selected]);
        });

        const tagSelectDiv = document.createElement("div");
        tagSelectDiv.style.borderColor = tag.colorCode;
        label.append(checkbox, document.createTextNode(tag.name));
        tagSelectDiv.append(label);
        options.append(tagSelectDiv);
    }

    details.append(options);
    updateSummary();

    // Viser de valgte tags i lukket tilstand, fx "Familie, Fodbold"
    function updateSummary() {
        const names = tags.filter(tag => selected.has(tag.id)).map(tag => tag.name);
        summary.textContent = names.length > 0 ? names.join(", ") : placeholder;
    }

    return details;
}