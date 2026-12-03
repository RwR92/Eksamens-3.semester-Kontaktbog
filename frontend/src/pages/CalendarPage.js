export function CalendarPage() {
    const today = new Date();



    const selectedDate = new Date(
        today.getFullYear(),
        today.getMonth(),
        1
    );
    
    function updateMonthLabel() {
        monthLabel.textContent = selectedDate.toLocaleDateString("da-DK", {
            month: "long",
            year: "numeric"
        });

    }

    function changeMonth(offset) {
        selectedDate.setMonth(
            selectedDate.getMonth() + offset
        )

        updateMonthLabel();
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
        return (selectedDate.getDay() +6) % 7; // JavaScript betragter søndag som ugens første dag, derfor sætter vi 6 til at være søndag, så vi kan få mandag som første dag i ugen
        //konvertere søndag baseret indexing til mandag baseret indexing. (0 = søndag, 1 = mandag, ..., 6 = lørdag)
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

            if (isToday(day)) {
                element.classList.add("calendar-today");
            }

            calendarGrid.appendChild(element);
    }
}

    function renderWeekDays() {
        const weekDays = [
            "Man", 
            "Tir", 
            "Ons", 
            "Tor", 
            "Fre", 
            "Lør", 
            "Søn"
        ];

        for (const weekDay of weekDays) {
            const element = document.createElement("div");
            element.textContent = weekDay;
            element.classList.add("calendar-weekday");

            calendarGrid.appendChild(element);
        }
    }

    function renderCalendar() {
        calendarGrid.replaceChildren(); // Rydder kalenderen for tidligere dage

        renderWeekDays();
        renderDays();
    }

    const container = document.createElement("section");
    container.classList.add("calendar");

    const calendarHeader = document.createElement("div");
    calendarHeader.classList.add("calendar-header");

    const previousButton = document.createElement("button");
    previousButton.textContent = "Sidste måned";
    previousButton.addEventListener("click", () => {
        changeMonth(-1);
    });

    const nextButton = document.createElement("button");
    nextButton.textContent = "Næste måned";
    nextButton.addEventListener("click", () => {
        changeMonth(1);
    }); 


    const calendarGrid = document.createElement("div");
    calendarGrid.classList.add("calendar-grid");

    const monthLabel = document.createElement("h2");
    updateMonthLabel();

    renderCalendar();

    container.append(
        calendarHeader,
        calendarGrid);
    
    calendarHeader.append(
        previousButton, 
        monthLabel, 
        nextButton
    );


    return container;
}