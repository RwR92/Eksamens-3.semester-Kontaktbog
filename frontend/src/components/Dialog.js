// Åbner en dialog. createContent får en close funktion og retunerer indholdet.


export function openDialog(createContent){
    const dialog = document.createElement("dialog");
    dialog.className = "dialog__content";

    const content = document.createElement("div");
    content.className = "dialog__content";
    content.append(createContent(() => dialog.close()));
    dialog.append(content);

    // Klik på den mørke baggrund lukker dialogen
    dialog.addEventListener("click", (event) => {
        if(event.target === dialog){
            dialog.close();
        }
    });


    // Fjern dialogen fra siden når den lukkes
    dialog.addEventListener("close", () => dialog.remove());

    // Lægges i #app så den forsvinder sammen med siden.
    document.querySelector("#app").append(dialog);
    dialog.showModal();
}