// Rundt profilbillede. Uden billede vises kontaktens initial.
export function createAvatar(contact, size = "small") {
    if (contact.photoUrl) {
        const img = document.createElement("img");
        img.className = `avatar avatar--${size}`;
        img.src = contact.photoUrl;
        img.alt = `Profilbillede af ${contact.name}`;
        return img;
    }

    const placeholder = document.createElement("span");
    placeholder.className = `avatar avatar--${size} avatar--empty`;
    placeholder.textContent = contact.name.charAt(0).toUpperCase();
    placeholder.setAttribute("aria-hidden", "true");
    return placeholder;
}