// Task 8: Count Vowels
function countVowels(str) {
  const vowels = "aeiou";
  let count = 0;
  for (const ch of str.toLowerCase()) {
    if (vowels.includes(ch)) count++;
  }
  return count;
}

console.log("Vowels in 'Hello World':", countVowels("Hello World"));
