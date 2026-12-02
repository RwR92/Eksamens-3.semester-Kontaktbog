// alle kald til backendens /api/contacts

import {getJSON, sendJSON} from "./http.js";


export function getContacts(){
    return getJSON("/api/contact-book")
}

export function createContact(contact){
    return sendJSON("POST", "/api/contact-book", contact);
}

export function deleteContact(id){
    return sendJSON("DELETE", `/api/contact-book/${id}`);
}

export function editContact(contact, id) {
    return sendJSON("PUT", `/api/contact-book${contact}/${id}`);
}