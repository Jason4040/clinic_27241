import React from "react";
import Booklist from "./Booklist";

function HomePage() {
  const gender = "F";

  return (
    <div>
      <h2>This is the home page</h2>
      <div>{gender === "F" ? <div>hello Girl</div> : <div>hello Boy</div>}</div>
      <h1>List of books</h1>
      <Booklist />
    </div>
  );
}

export default HomePage;