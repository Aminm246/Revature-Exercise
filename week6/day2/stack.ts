// A generic Stack class: T is a placeholder for any data type
class Stack<T> {
  // Private array to store the stack elements
  private items: T[] = [];

  // Add an element to the top of the stack
  push(item: T): void {
    this.items.push(item);
  }

  // Remove and return the top element
  // Returns undefined if the stack is empty
  pop(): T | undefined {
    return this.items.pop();
  }

  // Return all elements currently in the stack
  display(): T[] {
    return this.items;
  }
}

// ----- Stack of numbers -----
const numberStack = new Stack<number>();
numberStack.push(10);
numberStack.push(20);
numberStack.push(30);

// ----- Stack of strings -----
const stringStack = new Stack<string>();
stringStack.push("Apple");
stringStack.push("Banana");
stringStack.push("Cherry");

// ----- Display both stacks -----
console.log("Number Stack:", numberStack.display());
console.log("String Stack:", stringStack.display());

// ----- Remove one element from the number stack -----
const removed = numberStack.pop();
console.log("Removed from Number Stack:", removed);

// ----- Display the number stack again -----
console.log("Number Stack after pop:", numberStack.display());
