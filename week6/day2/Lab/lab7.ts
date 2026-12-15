export {};

interface LibraryItem {
    id: number;
    title: string;
    author: string;
    copies: number;
    isbn?: string;
}

// Derived types: NewItem, ItemUpdate, ItemSummary, CatalogRecord
type NewItem = Omit<LibraryItem, "id">;
type ItemUpdate = Partial<NewItem>;
type ItemSummary = Pick<LibraryItem, "title" | "author">;
type CatalogRecord = Readonly<Required<LibraryItem>>;

// Loan tuple type
type Loan = [itemId: number, borrower: string, days: number];

const inventory: LibraryItem[] = [];
let nextId = 1;

// addItem(), updateItem(), getField()
function addItem(item: NewItem): LibraryItem {
    const newItem: LibraryItem = { id: nextId, ...item };
    nextId++;
    inventory.push(newItem);
    return newItem;
}

function updateItem(id: number, changes: ItemUpdate): LibraryItem | undefined {
    const index = inventory.findIndex((item) => item.id === id);
    if (index === -1) {
        return undefined;
    }
    inventory[index] = { ...inventory[index], ...changes };
    return inventory[index];
}

function getField<K extends keyof LibraryItem>(item: LibraryItem, key: K): LibraryItem[K] {
    return item[key];
}

// Add items and print inventory
addItem({ title: "Clean Code", author: "Robert C. Martin", copies: 3, isbn: "9780132350884" });
addItem({ title: "Refactoring", author: "Martin Fowler", copies: 2 });

console.log("Inventory:");
for (const item of inventory) {
    const summary: ItemSummary = { title: item.title, author: item.author };
    console.log(item.id + ". " + summary.title + " by " + summary.author + " (" + getField(item, "copies") + " copies)");
}

// Update copies
const updated = updateItem(2, { copies: 5 });
console.log();
console.log('Updated copies of "' + updated?.title + '": ' + updated?.copies);

// Print loans
const loans: Loan[] = [
    [1, "Amit", 14],
    [2, "Priya", 7],
];
console.log();
console.log("Loans:");
for (const [itemId, borrower, days] of loans) {
    const title = getField(inventory[itemId - 1], "title");
    console.log(borrower + ' borrowed "' + title + '" for ' + days + " days");
}

// Print a read-only catalog record
const source = inventory[1];
const record: CatalogRecord = { ...source, isbn: source.isbn ?? "N/A" };
console.log();
console.log("Catalog Record: " + record.id + " | " + record.title + " | ISBN: " + record.isbn);
