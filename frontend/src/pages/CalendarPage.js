export function CalendarPage() {
    const today = new Date();

    let selectedMonth = today.getMonth();
    let selectedYear = today.getFullYear();

    console.log("Month: ", selectedMonth);
    console.log("Year: ", selectedYear);

}