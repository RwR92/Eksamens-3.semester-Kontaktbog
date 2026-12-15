import {getJSON, sendJSON} from "./http.js";

const BASE_URL = "/api/tags";

// Alle tags sorteres alfabetisk via backenden
export function getTags() {
    return getJSON(BASE_URL);
}

export function createTag(tag) {
    console.log(tag);
    return sendJSON("POST", BASE_URL, tag);
}

export function renameTag(tagId, name) {
    return sendJSON("PUT", `${BASE_URL}/${tagId}`, { name });
}

// Sletter tagget og fjerner det fra alle kontakter
export function deleteTag(id) {
    return sendJSON("DELETE", `${BASE_URL}/${id}`);
}

export function addTagToContact(contactId, tagId) {
    return sendJSON("POST", `/api/contact-book/${contactId}/tags`, {tagId});
}

export function removeTagFromContact(contactId, tagId) {
    return sendJSON("DELETE", `/api/contact-book/${contactId}/tags/${tagId}`);
}
