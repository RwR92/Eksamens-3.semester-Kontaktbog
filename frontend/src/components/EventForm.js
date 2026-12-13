const FIELDS = [
    {name: "title", label: "Titel", type: "text", required: true},
    {name: "description", label: "Beskrivelse", type: "text"},
    {name: "start", label: "Starttidspunkt", type: "datetime-local", required: true},
    {name: "end", label: "Sluttidspunkt", type: "datetime-local", required: true}
];

export function createEventForm({onSubmit, onCancel}) {
}