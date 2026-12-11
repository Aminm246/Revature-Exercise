// Task 1: JSON Round Trip

// A product object with all the required properties
const product = {
  id: 101,
  name: "Notebook",
  price: 120,
  inStock: true,
  tags: ["stationery", "paper", "school"],
  createdOn: new Date(),
  discount: undefined,
  getLabel: function () {
    return this.name + " - Rs." + this.price;
  }
};

// Object -> JSON string
const jsonString = JSON.stringify(product);
console.log("JSON string:");
console.log(jsonString);

// JSON string -> object again
const parsedProduct = JSON.parse(jsonString);
console.log("Parsed object:");
console.log(parsedProduct);

/*
  What happened?
  - getLabel(): It is a function. JSON has no function type, so
    JSON.stringify() silently skips it. It is missing after parse.
  - discount: Its value is undefined. JSON has no "undefined" type,
    so the property is left out of the string completely.
  - createdOn: A Date is converted to an ISO text string
    (like "2026-12-11T10:30:00.000Z") because Date has a toJSON()
    method. After JSON.parse() it is only a normal string, NOT a Date
    object any more, so parsedProduct.createdOn.getFullYear() would fail.
*/
