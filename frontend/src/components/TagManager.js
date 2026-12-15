const TAG_COLORS = [ // Farvemuligheder for tags
    {colorCode: "#32cd32"}, {colorCode: "#ffd700"}, {colorCode: "#ff0000"},
    {colorCode: "#4169e1"}, {colorCode: "#9932cc"}, {colorCode: "#ffc0cb"}
];

// Indholdet i "Tilføj tag"-dialogen: en formular til nye tags og en liste over alle tags.
// Kalder aldrig API'et: siden opretter tagget via onCreate.
export function createTagManager({ tags, onCreate, onClose, onDelete, onEdit }) {
    const section = document.createElement("div");
    section.className = "tag-manager";

    const heading = document.createElement("h2");
    heading.textContent = "Tags";

    // ---------- Formular til nyt tag ----------
    const form = document.createElement("form");

    const label = document.createElement("label");
    label.textContent = "Nyt tag";

    const input = document.createElement("input");
    input.type = "text";
    input.placeholder = "Fx Arbejde";
    input.required = true;
    input.maxLength = 25;                  // samme grænse som Tag.NAME_MAX_LENGTH
    label.append(input);

    const choiceLabel = document.createElement("label");
    choiceLabel.textContent = "Vælg farve:";

    const colorChoice = document.createElement("div");

    let colorOption;
    let putSelected = TAG_COLORS.length;
    for(const c of TAG_COLORS){

        const colorDiv = document.createElement("div");
        colorDiv.classList = "color-div";
        colorDiv.style.backgroundColor = c.colorCode
        colorOption = document.createElement("input");
        colorOption.name = "color-option";
        colorOption.type = "radio";
        colorOption.value = c.colorCode;
        if(putSelected === TAG_COLORS.length) {
            colorOption.checked = true;
        }
        putSelected = -1;
        colorDiv.append(colorOption);
        colorChoice.append(colorDiv);
    }

    const error = document.createElement("p");
    error.className = "form-error";
    error.hidden = true;

    const saveButton = document.createElement("button");
    saveButton.type = "submit";
    saveButton.textContent = "Opret tag";

    form.append(label, saveButton, choiceLabel, colorChoice);
    form.addEventListener("submit", async (event) => {
        event.preventDefault();
        const name = input.value.trim();

        const color = document.querySelector('input[name="color-option"]:checked').value;
        console.log(color);
        if (name === "") {
            return;
        }

        const tag = {name: name, colorCode: color};

        saveButton.disabled = true;
        error.hidden = true;
        try {
            await onCreate(tag);
        } catch (e) {
            // Fx 409 fra backenden: "A tag with this name already exists"
            error.textContent = `Kunne ikke oprette tag. ${e.message}`;
            error.hidden = false;
            saveButton.disabled = false;
        }
    });

    // ---------- Liste over brugerens tags ----------
    const listHeading = document.createElement("h3");
    listHeading.textContent = "Dine tags";

    let list;
    if (tags.length === 0) {
        list = document.createElement("p");
        list.textContent = "Du har ingen tags endnu.";
    } else {
        list = document.createElement("ul");
        list.className = "tag-list";
        for (const tag of tags) {
            const submitEditBtn = document.createElement("button");
            submitEditBtn.type = "submit";
            submitEditBtn.textContent = "Bekræft";
            submitEditBtn.className = "confirm-button";
            submitEditBtn.hidden = true;
            const editBtn = document.createElement("button");
            editBtn.textContent = "Redigér";
            editBtn.className = "edit-button";
            editBtn.addEventListener("click", async (event ) => {
                event.preventDefault();
                itemName.disabled = false;
                editBtn.hidden = true;
                submitEditBtn.hidden = false;
                tagForm.addEventListener("submit", async (event ) =>{
                    event.preventDefault();
                    try{
                        await onEdit(tag.id, itemName.value.trim())
                    } catch (e){
                        console.log(e); // nick-refactor: bedre error handling.
                    }
                })
            })
            const deleteBtn = document.createElement("button");
            deleteBtn.textContent = "Slet";
            deleteBtn.className = "danger-button"
            deleteBtn.addEventListener("click", async (event) => {
                event.preventDefault();
                try{
                    await onDelete(tag.id);
                } catch (e) {
                    console.log(e); // nick-refactor: bedre error handling.
                }
            })

            const item = document.createElement("li");
            item.classList = "tag-item";
            const tagForm = document.createElement("form");
            tagForm.classList = "tag-form";
            const itemName = document.createElement("input");
            itemName.classList = "tag-name";
            itemName.value = tag.name;
            itemName.disabled = true;
            itemName.style.borderColor = tag.colorCode;
            tagForm.append(itemName, submitEditBtn, editBtn, deleteBtn);
            item.append(tagForm)
            //item.append(editBtn, deleteBtn);
            list.append(item);
        }
    }

    const closeButton = document.createElement("button");
    closeButton.type = "button";
    closeButton.textContent = "Luk";
    closeButton.addEventListener("click", onClose);

    section.append(heading, form, error, listHeading, list, closeButton);
    return section;
}