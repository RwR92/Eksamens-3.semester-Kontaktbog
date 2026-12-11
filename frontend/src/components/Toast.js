export function showToast(message, type){
    const toast = document.createElement("div");
    toast.classList.add("toast", `toast--${type}`);
    toast.textContent = message;

    document.body.append(toast);
}