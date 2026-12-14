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
        // TODO 1: læs og trim værdierne
        // TODO 2: hvis en af dem er tom -> onError(...) og return
        // TODO 3: læg { label, date } i added
        // TODO 4: tøm felterne og kald render()
    });

    const addRow = document.createElement("div");
    addRow.className = "contact-dates__add";
    addRow.append(labelInput, dateInput, addButton);

    function render() {
        list.replaceChildren();

        // TODO 5: for hver gemt dato i dates -> createItem(...) hvor onRemove
        //         lægger id'et i removedIds, fjerner datoen fra dates og kalder render()

        // TODO 6: for hver ny dato i added -> createItem(...) hvor onRemove
        //         fjerner den fra added og kalder render()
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