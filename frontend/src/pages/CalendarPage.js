import {router} from "../router.js";
import {
    getEventsForMonth, 
    getEventsForWeek, 
    getEventsForDay,
    getEventsById,
    createEvent,
    updateEvent,
    deleteEvent} from "../services/events.js";
import {showToast} from "../components/Toast.js";
import {openDialog} from "../components/Dialog.js";
import {EventForm} from "../components/EventForm.js"
import { getContacts } from "../services/contacts.js"

function getWeekNumber(date) {
    // Lav en UTC kopi af datoen (år, måned, dato)
    const d = new Date(Date.UTC(date.getFullYear(), date.getMonth(), date.getDate()));

    // Find ugedagen i ISO format.
    // Hvis ugedagen er 0 bliver datNum 7 og ellers er dayNum den aktuelle ugedag.
    // Standard getUTCDay retunere 0 ved søndag så den dag ville komme før mandag, derfor sættes dag nul til 7.
    const dayNum = d.getUTCDay() === 0 ? 7 : d.getUTCDay();

    // Flyt kopien til ugens torsdag.
    d.setUTCDate(d.getUTCDate() + 4 - dayNum);

    // Find 1. januar i torsdagens år (torsdagen kan ligge i året før/efter den oprindelige dato)
    const yearStart = new Date(Date.UTC(d.getUTCFullYear(), 0, 1));

    // Antal dage fra 1. januar til torsdagen (+1, da 1. januar er dag 1), divideret med 7 og rundet op
    // 86400000 er et magisk tal. Det er millisekunder pr. døgn.
    return Math.ceil(((d - yearStart) / 86400000 + 1) / 7);
}

export function CalendarPage() {
    const today = new Date();

    const selectedDate = new Date(
        today.getFullYear(),
        today.getMonth(),
        1
    );

    let viewMode = "month"; // Start i månedsvisning
    let contacts = [];
    let weekStart; // mandagen i den viste uge sættes ved skift til uge.
    const weekDays = [
        "Man",
        "Tir",
        "Ons",
        "Tor",
        "Fre",
        "Lør",
        "Søn"
    ];

    function updateLabel() {
        if (viewMode === "month") {
            periodLabel.textContent = selectedDate.toLocaleDateString("da-DK", {
                month: "long",
                year: "numeric"
            });
        } else {
            periodLabel.textContent = `Uge ${getWeekNumber(weekStart)}`;
        }
    }

    function changePeriod(offset) {
        if (viewMode === "month") {
            selectedDate.setMonth(selectedDate.getMonth() + offset);
        } else {
            weekStart = new Date(
                weekStart.getFullYear(),
                weekStart.getMonth(),
                weekStart.getDate() + offset * 7
            );
        }
        renderCalendar();
    }

    function getDaysInMonth() {
        return new Date(
            selectedDate.getFullYear(),
            selectedDate.getMonth() + 1,
            0
        ).getDate();
    }

    function isToday(day) {
        return day === today.getDate()
            && selectedDate.getMonth() === today.getMonth()
            && selectedDate.getFullYear() === today.getFullYear();
    }

    function getFirstWeekDay() {
        return (selectedDate.getDay() + 6) % 7; // JavaScript betragter søndag som ugens første dag, derfor sætter vi 6 til at være søndag, så vi kan få mandag som første dag i ugen
        //konvertere søndag baseret indexing til mandag baseret indexing. (0 = søndag, 1 = mandag, ..., 6 = lørdag)
    }

    function getMondayOfThisWeek() {
        const daysSinceMonday = (today.getDay() + 6) % 7;
        return new Date(today.getFullYear(), today.getMonth(), (today.getDate() - daysSinceMonday));
    }

    async function showDay(day) {
        const date = new Date(selectedDate.getFullYear(), selectedDate.getMonth(), day);

        let events;
        try {
            events = await getEventsForDay(toDateParam(date));
        } catch (e) {
            showToast(`Kunne ikke hente begivenheder. ${e.message} (HTTP ${e.status})`, "error");
            return;
        }

        openDialog((close) => {
            const content = document.createElement("div");

            const heading = document.createElement("h2");
            heading.textContent = date.toLocaleDateString("da-DK", {
                weekday: "long",
                day: "numeric",
                month: "long",
                year: "numeric"
            });

            const contactDateSection = createContactDatesSection(contactDatesOnDay(contacts, date));
            let list;
            if (events.length === 0) {
                list = document.createElement("p");
                list.textContent = "Ingen begivenheder";
            } else {
                list = document.createElement("ul");
                list.className = "day-events";

                for (const event of events) {
                    const item = document.createElement("li");
                    
                    const  details = document.createElement("div");
                    details.className = "day-event-details";

                    const title = document.createElement("strong");
                    title.textContent = event.title;

                    const time = document.createElement("span");
                    time.className = "day-event-time";
                    time.textContent = 
                        `${formatTime(event.startTime)}-${formatTime(event.endTime)}`;

                    const description = document.createElement("p");
                    description.className = "day-event-description";
                    description.textContent = event.description || "Ingen Beskrivelse"

                    details.append(title, time, description);

                    const names = contactNames(contacts, event.contactIds);
                    if (names.length > 0) {
                        const participants = document.createElement("p");
                        participants.className = "day-event-description";
                        participants.textContent = `Deltagere: ${names.join(", ")}`;
                        details.append(participants);
                    }

                    const editButton = document.createElement("button");
                    editButton.textContent = "Rediger";

                    const deleteButton = document.createElement("button");
                    deleteButton.textContent = "Slet";

                    /*editButton.addEventListener("click", () => {
                        close();

                        openDialog((closeForm) =>{
                            return EventForm({
                                event,*/
                    editButton.addEventListener("click", async () => {
                        // Dagens liste har ikke deltagerne med, så vi henter hele begivenheden
                        let fullEvent;
                        try {
                            fullEvent = await getEventsById(event.id);
                        } catch (e) {
                            showToast(`Kunne ikke hente begivenheden. ${e.message}`, "error");
                            return;
                        }

                        close();

                        openDialog((closeForm) =>{
                            return EventForm({
                                event: fullEvent,
                                contacts,
                                onSubmit: async (data) =>{
                                    await updateEvent(event.id, data);
                                    closeForm();
                                    renderCalendar();
                                    showDay(day);
                                },
                                onCancel: () => {
                                    closeForm();
                                    showDay(day);
                                }
                            });
                        });
                    });

                    deleteButton.addEventListener("click", async () => {
                        if(!confirm(`vil du slette ${event.title}?`)){
                            return;
                        }

                        try {
                            await deleteEvent(event.id);
                            close();
                            renderCalendar();
                            showDay(day);
                        } catch (e) {
                            showToast(`Kunne ikke slettes. ${e.message}`, "error");
                        }
                    });

                    item.append(details, editButton, deleteButton);
                    list.append(item);
                }
            }

            const createEventButton = document.createElement("button");
            createEventButton.textContent = "Opret"


            createEventButton.addEventListener("click", ()=>{
                close();

            openDialog((closeForm)=> {
                return EventForm({
                    date,
                    contacts,
                    onSubmit: async (data) => {
                        await createEvent(data);
                        closeForm();
                        renderCalendar();
                        showDay(day);
                    },

                    onCancel: () => {
                        closeForm();
                        showDay(day);
                    }

                });
            });
        });


            const closeButton = document.createElement("button");
            closeButton.textContent = "Luk";
            closeButton.addEventListener("click", close);

            content.append(
                heading,
                contactDateSection,
                list, 
                closeButton,
                createEventButton
            );

            return content;
        });
    }

    function renderDays() {
        const daysInMonth = getDaysInMonth();
        const firstWeekDay = getFirstWeekDay();


        for (let i = 0; i < firstWeekDay; i++) {
            const element = document.createElement("div");
            element.classList.add("calendar-empty");

            calendarGrid.appendChild(element);
        }


        for (let day = 1; day <= daysInMonth; day++) {
            const element = document.createElement("div");
            element.classList.add("calendar-day");
            element.textContent = day;

            const date = new Date(selectedDate.getFullYear(), selectedDate.getMonth(), day);
            for(const contactDate of contactDatesOnDay(contacts,date)){
                element.append(createContactDateLabel(contactDate));
            }
            if (isToday(day)) {
                element.classList.add("calendar-today");
            }
            element.addEventListener("click", () => {
                showDay(day);
            });
            calendarGrid.appendChild(element);
        }
    }

    function renderWeekDays() {
        for (const weekDay of weekDays) {
            const element = document.createElement("div");
            element.textContent = weekDay;
            element.classList.add("calendar-weekday");

            calendarGrid.appendChild(element);
        }
    }

    async function renderWeek() {
        const corner = document.createElement("div");
        calendarGrid.appendChild(corner);
        for (let i = 0; i < 7; i++) {
            const date = new Date(weekStart.getFullYear(), weekStart.getMonth(), weekStart.getDate() + i);

            const element = document.createElement("div");
            element.classList.add("calendar-weekday");
            element.textContent = `${weekDays[i]} ${date.getDate()}/${date.getMonth() + 1}`;

            for(const contactDate of contactDatesOnDay(contacts,date)){
                element.append(createContactDateLabel(contactDate));
            }
            calendarGrid.appendChild(element);
        }

        for (let hour = 0; hour < 24; hour++) {
            const time = document.createElement("div");
            time.classList.add("calendar-week-time");
            time.style.gridColumn = "1";
            time.style.gridRow = String(hour + 2);
            time.textContent = `${String(hour).padStart(2, "0")}:00`;
            calendarGrid.appendChild(time);

            for (let day = 0; day < 7; day++) {
                const slot = document.createElement("div");
                slot.classList.add("calendar-week-slot");
                slot.style.gridColumn = String(day + 2);
                slot.style.gridRow = String(hour + 2);
                calendarGrid.appendChild(slot);
            }
            
        }
        let events;
        try {
            events = await getEventsForWeek(toDateParam(weekStart));
        } catch (e) {
            showToast(`Kunne ikke hente begivenheder. ${e.message} (HTTP ${e.status})`, "error");
            return;
        }
        
        for(let day = 0; day < 7; day++){
            const date = new Date(weekStart.getFullYear(), weekStart.getMonth(), weekStart.getDate() + day);
            for(const event of eventsOnDay(events, date)){
                placeEvent(event,date,day);
            }
        }
    }


    function placeEvent(event, date, day){
        const start = new Date(event.startTime);
        const end = new Date(event.endTime);
        const dayStart = new Date(date.getFullYear(), date.getMonth(), date.getDate());
        const dayEnd = new Date(date.getFullYear(), date.getMonth(), date.getDate() + 1);

        // Start før i dag: fra 00:00. Ellers fra den time, den starter i.
        const startHour = start < dayStart ? 0 : start.getHours();

        // Slut efter i dag: til 24:00. Ellers til og med den time, den slutter i.
        let endHour = end >= dayEnd ? 24 : end.getHours() + (end.getMinutes() > 0 ? 1 : 0);
        endHour = Math.max(endHour, startHour + 1); // mindst én time høj

        const element = document.createElement("div");
        element.classList.add("calendar-week-event");

        // Titel på begivenhed i visningen
        const title = document.createElement("strong");
        title.classList.add("calendar-week-event__title");
        title.textContent = event.title;

        // Viser start og slut for begivenheden
        const time = document.createElement("span");
        time.classList.add("calendar-week-event__time");
        time.textContent = `${formatTimeOnDay(start, date)}–${formatTimeOnDay(end, date)}`;

        element.title = `${event.title}\n${time.textContent}`;
        element.append(title, time);

        const names = contactNames(contacts, event.contactIds);
        if (names.length > 0) {
            const participants = document.createElement("span");
            participants.classList.add("calendar-week-event__time");
            participants.textContent = names.join(", ");
            element.append(participants);
        }

        element.style.gridColumn = String(day + 2);
        element.style.gridRow = `${startHour + 2} / ${endHour + 2}`;
        
        calendarGrid.appendChild(element);
    }

    function renderCalendar() {
        calendarGrid.replaceChildren(); // Rydder kalenderen for tidligere dage
        calendarGrid.classList.toggle("calendar-grid-week", viewMode === "week");
        if (viewMode === "month") {
            renderWeekDays();
            renderDays();
        } else {
            renderWeek();
        }
        updateLabel();
    }

    const container = document.createElement("section");
    container.classList.add("calendar");

    const calendarHeader = document.createElement("div");
    calendarHeader.classList.add("calendar-header");

    const previousButton = document.createElement("button");
    previousButton.textContent = "Forrige";
    previousButton.addEventListener("click", () => {
        changePeriod(-1);
    });

    const nextButton = document.createElement("button");
    nextButton.textContent = "Næste";
    nextButton.addEventListener("click", () => {
        changePeriod(1);
    });

    
    const viewToggleButton = document.createElement("button");
    viewToggleButton.textContent = "Skift visning";
    viewToggleButton.addEventListener("click", () => {
        if (viewMode === "month") {
            viewMode = "week";
            weekStart = getMondayOfThisWeek();
        } else {
            viewMode = "month";
        }
        renderCalendar();
    });

    const calendarGrid = document.createElement("div");
    calendarGrid.classList.add("calendar-grid");

    const periodLabel = document.createElement("h2");

    loadContacts();

    async function loadContacts(){
        try{
            contacts = await getContacts();
        } catch (e){
            showToast(`Kunne ikke hente kontakter. ${e.message}`, "error");
        }
        renderCalendar();
    }

    container.append(
        calendarHeader,
        calendarGrid);

    calendarHeader.append(
        previousButton,
        periodLabel,
        nextButton,
        viewToggleButton
    );


    return container;
}

// Returnerer de begivenheder der overlapper dagen. også dem over midnat.
function eventsOnDay(events, date) {
    const dayStart = new Date(date.getFullYear(), date.getMonth(), date.getDate());
    const dayEnd = new Date(date.getFullYear(), date.getMonth(), date.getDate() + 1);

    return events.filter((event) =>
        new Date(event.startTime) < dayEnd && new Date(event.endTime) > dayStart);
}

function contactDatesOnDay(contacts, date){
    const monthDay = toDateParam(date).slice(5);
    const result = [];

    for(const contact of contacts){
        for(const contactDate of contact.dates ?? []){
         if (contactDate.date.slice(5) === monthDay){
             result.push({
                 contactId: contact.id,
                 contactName: contact.name,
                 label: contactDate.label
             });
         }
        }
    }
    return result;
}

function createContactDateLabel(contactDate){
    const label = document.createElement("div");
    label.className = "calendar-contact-date";
    label.textContent = `${contactDate.contactName}: ${contactDate.label}`;
    label.title = label.textContent;

    label.addEventListener("click", (event) => {
        event.stopPropagation();
        router.navigate(`/contact-book/${contactDate.contactId}`);
    });

    return label;
}

// Overskrift + liste med dagens kontaktdatoer. Skjult hvis der ingen er.
function createContactDatesSection(contactDates){
    const section = document.createElement("div");
    section.className = "day-contact-dates";
    section.hidden = contactDates.length === 0;

    const heading = document.createElement("h3");
    heading.textContent = "Kontaktdatoer";
    section.append(heading);

    for (const contactDate of contactDates){
        section.append(createContactDateLabel(contactDate));
    }

    return section;
}

// Laver "2026-12-11T10:00:00" om til "10:00".
function formatTime(dateText) {
    return new Date(dateText).toLocaleTimeString("da-DK", {hour: "2-digit", minute: "2-digit"});
}

// Laver en dato om til "2026-12-07" i lokal tid
function toDateParam(date) {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, "0");
    const day = String(date.getDate()).padStart(2, "0");
    return `${year}-${month}-${day}`;
}

function formatTimeOnDay(time, date) {
    const clock = `${String(time.getHours()).padStart(2, "0")}:${String(time.getMinutes()).padStart(2, "0")}`;

    const sameDay = time.getFullYear() === date.getFullYear()
        && time.getMonth() === date.getMonth()
        && time.getDate() === date.getDate();

    return sameDay ? clock : `${time.getDate()}/${time.getMonth() + 1} ${clock}`;
}

// Slår deltagernes navne op i kontaktlisten, som siden allerede har hentet.
// Kontakterne kommer sorteret fra backenden, så navnene bliver også sorteret.
function contactNames(contacts, contactIds) {
    return contacts
        .filter(contact => contactIds.includes(contact.id))
        .map(contact => contact.name);
}