// ---------- 1. Get elements from the page ----------
var taskInput = document.getElementById("taskInput");
var addBtn = document.getElementById("addBtn");
var taskList = document.getElementById("taskList");
var message = document.getElementById("message");
var counter = document.getElementById("counter");

// ---------- 2. Array to store all tasks ----------
// Each task looks like: { text: "Buy milk", completed: false }
var tasks = [];

// ---------- 3. Function to show a message ----------
// type can be "success", "error" or "info" (used for the colour)
function showMessage(text, type) {
  message.textContent = text;
  message.className = type;
}

// ---------- 4. Function to display all tasks ----------
function displayTasks() {
  // Clear the old list first
  taskList.innerHTML = "";

  // Loop through the array and create one <li> for each task
  for (var i = 0; i < tasks.length; i++) {
    var li = document.createElement("li");

    // Checkbox to mark as completed
    var checkbox = document.createElement("input");
    checkbox.type = "checkbox";
    checkbox.checked = tasks[i].completed;

    // Task text
    var span = document.createElement("span");
    span.textContent = tasks[i].text;

    // Delete button
    var deleteBtn = document.createElement("button");
    deleteBtn.textContent = "Delete";
    deleteBtn.className = "deleteBtn";

    // If task is completed, add the "completed" class
    if (tasks[i].completed) {
      li.className = "completed";
    }

    // Event listeners (we pass the index i of the task)
    checkbox.addEventListener("change", makeCompleteHandler(i));
    deleteBtn.addEventListener("click", makeDeleteHandler(i));

    // Put everything inside the <li>, then add <li> to the list
    li.appendChild(checkbox);
    li.appendChild(span);
    li.appendChild(deleteBtn);
    taskList.appendChild(li);
  }
}

// These two helper functions remember which task (index) was clicked
function makeCompleteHandler(index) {
  return function () {
    completeTask(index);
  };
}

function makeDeleteHandler(index) {
  return function () {
    deleteTask(index);
  };
}

// ---------- 5. Add a new task ----------
function addTask() {
  var text = taskInput.value.trim(); // trim() removes extra spaces

  // Validation 1: must not be empty
  if (text === "") {
    showMessage("Please enter a task.", "error");
    return;
  }

  // Validation 2: must not be longer than 25 characters
  if (text.length > 25) {
    showMessage("Task is too long! Maximum 25 characters allowed.", "error");
    return;
  }

  // Add to the array
  tasks.push({ text: text, completed: false });

  displayTasks();
  showMessage("Task added successfully!", "success");

  // Clear the input field
  taskInput.value = "";
  counter.textContent = "0 / 25";
}

// ---------- 6. Mark a task as completed / not completed ----------
function completeTask(index) {
  tasks[index].completed = !tasks[index].completed; // flip true/false
  displayTasks();

  if (tasks[index].completed) {
    showMessage("Task marked as completed.", "info");
  } else {
    showMessage("Task marked as not completed.", "info");
  }
}

// ---------- 7. Delete a task ----------
function deleteTask(index) {
  tasks.splice(index, 1); // remove 1 item at this position
  displayTasks();
  showMessage("Task deleted.", "error");
}

// ---------- 8. Event listeners ----------
// Click the Add button
addBtn.addEventListener("click", addTask);

// Press Enter inside the input box
taskInput.addEventListener("keydown", function (event) {
  if (event.key === "Enter") {
    addTask();
  }
});

// Update the character counter while typing
taskInput.addEventListener("input", function () {
  var length = taskInput.value.length;
  counter.textContent = length + " / 25";

  if (length > 25) {
    counter.style.color = "red";
    showMessage("You have exceeded 25 characters!", "error");
  } else {
    counter.style.color = "gray";
  }
});

// ---------- 9. Run when page first loads ----------
showMessage("Welcome! Add your first task.", "info");
