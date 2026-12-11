export function showToast(message, type){
    const toast = document.createElement("div");
    toast.classList.add("toast", `toast--${type}`);
    toast.textContent = message;

    getContainer().append(toast);
}

function getContainer(){
    let container = document.querySelector(".toast-container");

    if(!container){
        container = document.createElement("div");
        container.className = "toast-container";
        document.body.append(container);
    }

    return container;
}