// alle kald til backendens /api/contacts

import {getJSON, sendJSON} from "./http.js";


export function getContacts(){
    return getJSON("/api/contacts")
}

export function createContact(contact){
    return sendJSON("POST", "/api/contacts", contact);
}