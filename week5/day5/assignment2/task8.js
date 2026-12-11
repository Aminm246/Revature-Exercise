// Task 8: Fetch POST - Create a Post
// Run in the browser console or with Node.js 18+ (node task8.js)

const newPost = {
  title: "My first post",
  body: "This post was created with fetch POST.",
  userId: 1
};

fetch("https://jsonplaceholder.typicode.com/posts", {
  method: "POST",
  headers: {
    "Content-Type": "application/json"
  },
  body: JSON.stringify(newPost) // convert object to JSON string
})
  .then(function (res) {
    console.log("Status:", res.status); // 201
    if (!res.ok) {
      throw new Error("HTTP error, status " + res.status);
    }
    return res.json();
  })
  .then(function (data) {
    console.log("Server returned:", data);
    console.log("New post id:", data.id); // jsonplaceholder gives 101
  })
  .catch(function (error) {
    console.log("Error:", error.message);
  });

/*
  Status code 201 means "Created": the server successfully created a
  new resource from our POST request. (200 would just mean OK.)
  Note: jsonplaceholder is a fake API, so the post is not really saved.
*/
