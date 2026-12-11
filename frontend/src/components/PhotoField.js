const TYPES = ["image/jpeg", "image/png"];        // kun JPG og PNG tilladt
const MAX_SIZE = 2 * 1024 * 1024;                 // 2MB på bytes størrelse; samme som 2097152

export function createPhotoField({ photoUrl = null, onError }) {
    let file = null;       
    let remove = false;    

    const wrapper = document.createElement("div");
    wrapper.className = "photo-field";

    const label = document.createElement("span");
    label.className = "photo-field__label";
    label.textContent = "Profilbillede";

    const preview = document.createElement("img");
    preview.className = "avatar avatar--large";
    preview.alt = "Valgt profilbillede";

    // Browserens egen filknap er grim og kan ikke styles, så den skjules,
    // og vores egen knap "klikker" på den
    const input = document.createElement("input");
    input.type = "file";
    input.accept = TYPES.join(",");
    input.hidden = true;

    const chooseButton = createButton("Vælg billede");
    chooseButton.addEventListener("click", () => input.click());

    const removeButton = createButton("Fjern billede");
    removeButton.className = "danger-button";
    removeButton.addEventListener("click", () => {
        file = null;
        remove = true;
        input.value = "";
        show(null);
    });

    input.addEventListener("change", () => {
        const chosen = input.files[0];
        if (!chosen) {
            return;
        }
        if (!TYPES.includes(chosen.type)) {
            onError("Billedet skal være JPG eller PNG.");
            input.value = "";
            return;
        }
        if (chosen.size > MAX_SIZE) {
            onError("Billedet må højst være 2 MB.");
            input.value = "";
            return;
        }
        file = chosen;
        remove = false;
        show(URL.createObjectURL(chosen));   // vis det valgte billede med det samme
    });

    // Viser billedet (eller ingenting) og tilpasser knapperne
    function show(src) {
        preview.hidden = src === null;
        if (src !== null) {
            preview.src = src;
        }
        removeButton.hidden = src === null;
        chooseButton.textContent = src === null ? "Vælg billede" : "Skift billede";
    }

    show(photoUrl);

    const buttons = document.createElement("div");
    buttons.className = "photo-field__buttons";
    buttons.append(chooseButton, removeButton);

    wrapper.append(label, preview, input, buttons);

    return {
        element: wrapper,
        getChange: () => ({ file, remove })
    };
}

function createButton(text) {
    const button = document.createElement("button");
    button.type = "button";      // forhindrer at den klikkede knap sender formularen
    button.textContent = text;
    return button;
}