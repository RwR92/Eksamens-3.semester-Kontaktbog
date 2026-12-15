// alle kald til backendens /api/contacts

import {getJSON, sendJSON, uploadFile} from "./http.js";


export function getContacts(){
    return getJSON("/api/contact-book");
}

export function createContact(contact){
    return sendJSON("POST", "/api/contact-book", contact);
}

export function deleteContact(id){
    return sendJSON("DELETE", `/api/contact-book/${id}`);
}

export function editContact(contact, id) {
    return sendJSON("PUT", `/api/contact-book/${id}`,contact);
}

export function uploadPhoto(contactId, file){
    return uploadFile(`/api/contact-book/${contactId}/photo`, file);
}

export function removePhoto(contactId){
    return sendJSON("DELETE", `/api/contact-book/${contactId}/photo`);
}

export function addDate(contactId, label, date){
    return sendJSON("POST", `/api/contact-book/${contactId}/dates`,{label, date});
}

export function removeDate(contactId, dateId){
    return sendJSON("DELETE", `/api/contact-book/${contactId}/dates/${dateId}`);
}