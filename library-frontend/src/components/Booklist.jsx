import React, { useState, useEffect } from "react";

const bookData = [
  { code: "Web001", name: "Full stack web technology", author: "Shema", price: 10000 },
  { code: "SOD001", name: "Mastering Software engineering", author: "Ines", price: 15000 },
  { code: "DSA001", name: "Data Structure and Algorithms", author: "John Doe", price: 20000 },
];

function Booklist() {
  const [books, setBooks] = useState([]);

  useEffect(() => {
    setBooks(bookData);
  }, []);

  return (
    <div>
      <p>These are the available books:</p>
      <ol>
        {books.map((book) => (
          <li
            key={book.code}
            style={{ border: "1px solid black", padding: "8px", margin: "8px 0" }}
          >
            This is the name of {book.name}, its author is {book.author}, and its
            price is {book.price}
          </li>
        ))}
      </ol>
      <div>
        The total price for this is{" "}
        {books.reduce((total, book) => total + book.price, 0)}
      </div>
    </div>
  );
}

export default Booklist;