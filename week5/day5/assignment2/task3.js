// Task 3: Read Nested JSON

const orderJSON = '{"orderId": 1042, "customer": {"name": "Ravi", "city": "Pune"}, "items": [{"item": "Pen", "price": 20, "qty": 5}, {"item": "Book", "price": 350, "qty": 2}, {"item": "Bag", "price": 900, "qty": 1}]}';

// Convert the string into a JS object
const order = JSON.parse(orderJSON);

// 1. Customer name and city
console.log("Customer: " + order.customer.name + ", City: " + order.customer.city);

// 2. Each item as "Pen × 5 = ₹100" using map() and a template literal
const lines = order.items.map(function (i) {
  return `${i.item} × ${i.qty} = ₹${i.price * i.qty}`;
});
lines.forEach(function (line) {
  console.log(line);
});

// 3. Order total using reduce()
const total = order.items.reduce(function (sum, i) {
  return sum + i.price * i.qty;
}, 0);
console.log("Order total: ₹" + total);

// 4. Add a status property and print as formatted JSON
order.status = "PLACED";
console.log(JSON.stringify(order, null, 2));
