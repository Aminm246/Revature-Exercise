export {};

interface Product {
    id: number;
    name: string;
    price: number;
    category: string;
}

// Create ProductKeys using keyof
type ProductKeys = keyof Product;

// Create product object
const laptop: Product = {
    id: 1,
    name: "Laptop",
    price: 55000,
    category: "Electronics",
};

// Create displayProductProperty() function
function displayProductProperty(product: Product, key: ProductKeys) {
    console.log("Product Property: " + key);
    console.log("Value: " + product[key]);
}

// Call the function
displayProductProperty(laptop, "name");
console.log();
displayProductProperty(laptop, "price");
