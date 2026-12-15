// Felt i kontaktformularen til at tilføje og fjerne navngivne datoer (fx "Fødselsdag").
// Kalder aldrig API'et: ændringerne hentes med getChange(), når kontakten gemmes.

export function createContactDates({ dates: initialDates = [], onError }) {
    let dates = [...initialDates];   // gemte datoer, der stadig vises
    const added = [];                // nye datoer: { label, date }
    const removedIds = [];           // id'er på gemte datoer, der er fjernet

    const wrapper = document.createElement("div");
    wrapper.className = "contact-dates";

    const heading = document.createElement("span");
    heading.className = "contact-dates__label";
    heading.textContent = "Datoer";

    const list = document.createElement("ul");
    list.className = "contact-dates__list";

    // Ingen name og ingen required: felterne ligger inde i kontaktformularen
    const labelInput = document.createElement("input");
    labelInput.type = "text";
    labelInput.placeholder = "Navn, fx Fødselsdag";

    const dateInput = document.createElement("input");
    dateInput.type = "date";

    const addButton = document.createElement("button");
    addButton.type = "button";       // ellers sender den hele kontaktformularen
    addButton.textContent = "Tilføj";
    addButton.addEventListener("click", () => {
        const label = labelInput.value.trim();
        const date = dateInput.value;

        if(!label || !date){
            onError("Datoen skal have et navn og en dato.");
            return;
        }

        added.push({label, date});

        labelInput.value = "";
        dateInput.value = "";
        render();

    });

    const addRow = document.createElement("div");
    addRow.className = "contact-dates__add";
    addRow.append(labelInput, dateInput, addButton);

    function render() {
        list.replaceChildren();

        for(const date of dates){
            list.append(createItem(date, () =>{
                removedIds.push(date.id);
                dates = dates.filter((d) => d !== date);
                render();
            }))
        }

        for(const date of added){
            list.append(createItem(date, () => {
                const index = added.indexOf(date);
                added.splice(index, 1);
                render();
            }))
        }
    }

    render();
    wrapper.append(heading, list, addRow);

    return {
        element: wrapper,
        getChange: () => ({ added, removedIds })
    };
}

// Én linje i listen: "Fødselsdag – 15. december" + Fjern-knap
function createItem(date, onRemove) {
    const item = document.createElement("li");

    const text = document.createElement("span");
    text.textContent = `${date.label} – ${formatDate(date.date)}`;

    const removeButton = document.createElement("button");
    removeButton.type = "button";
    removeButton.className = "danger-button";
    removeButton.textContent = "Fjern";
    removeButton.addEventListener("click", onRemove);

    item.append(text, removeButton);
    return item;
}

// "1990-12-15" -> "15. december". Splittes selv, så tidszonen ikke kan rykke dagen.
export function formatDate(isoDate) {
    const [year, month, day] = isoDate.split("-").map(Number);
    return new Date(year, month - 1, day)
        .toLocaleDateString("da-DK", { day: "numeric", month: "long" });
}