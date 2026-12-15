import {getJSON, sendJSON} from "./http.js";

export async function getEventsForMonth(year, month) {
    return getJSON(`/api/events/month?year=${year}&month=${month}`);
}

export async function getEventsForWeek(date) {
     return getJSON(`/api/events/week?date=${date}`);
    
}

export function getEventsForDay(date) {
    return getJSON(`/api/events/day?date=${date}`);
} 

export function getEventsById(id) {
    return getJSON(`/api/events/${id}`);
} 


export function createEvent(data) {
    return sendJSON("POST","/api/events", data);
} 


export function updateEvent(data) {
    return sendJSON("PUT",`/apit/events/${id}`, data);
} 

export function deleteEvent(data){
    return sendJSON("DELETE",`/api/events/${id}`);
}
