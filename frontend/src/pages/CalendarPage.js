export function CalendarPage() {
    const today = new Date();


    const selectedDate = new Date(
        today.getFullYear(),
        today.getMonth(),
        1
    );


    const container = document.createElement("section");

    console.log("Selected date:", selectedDate.toDateString());
    selectedDate.setMonth(selectedDate.getMonth() + 1);
    console.log("after action: ", selectedDate.toDateString());
}