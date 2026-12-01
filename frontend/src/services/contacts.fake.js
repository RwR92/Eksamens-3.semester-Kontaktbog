let nextId = 3;
const contacts = [
    { id: 1, name: "Anna Jensen", phone: "20112233", email: null, address: null },
    { id: 2, name: "Bo Nielsen", phone: "31445566", email: null, address: null }
];

export async function getContacts(){
    return [...contacts].sort((a, b) => a.name.localeCompare(b.name));
}

export async function createContact (contact) {
    if (!contact.name?.trim()) {
        throw new Error("Navn skal udfyldes");
    }
    const created = { id: nextId++, ...contact, name: contact.name.trim() };
    contacts.push(created);
    return created;
}