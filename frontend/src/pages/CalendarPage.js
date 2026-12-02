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
    }

    const container = document.createElement("section");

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

    const monthLabel = document.createElement("h2");
    updateMonthLabel();

    
    container.append(previousButton, monthLabel, nextButton);

    return container;
}