import {getJSON} from "./http.js";

// Midlertidige testdata i samme format som EventResponse.
// Fjernes, når /api/events er merget.
const TEST_EVENTS = [
    {
        id: 1, title: "Møde med kunden", description: "Demo af kalenderen",
        startTime: "2026-12-11T10:00:00", endTime: "2026-12-11T11:30:00"
    },
    {
        id: 2, title: "Julefrokost", description: "",
        startTime: "2026-12-13T22:00:00", endTime: "2026-12-14T02:00:00"
    },
    {
        id: 3, title: "Peters fødselsdag", description: "Kaffe og kage",
        startTime: "2026-12-15T14:00:00", endTime: "2026-12-15T18:00:00"
    }
];

export async function getEventsForMonth(year, month) {
    // return getJSON(`/api/events/month?year=${year}&month=${month}`);
    return TEST_EVENTS;
}

export async function getEventsForWeek(date) {
    // return getJSON(`/api/events/week?date=${date}`);
    return TEST_EVENTS;
}