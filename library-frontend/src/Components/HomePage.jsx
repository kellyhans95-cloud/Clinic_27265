import React from 'react'

function HomePage() {
    const book = "full stack developer";

    const books = [
        {
        code: "web001",
        title: "Full Stack Developer",
        author: "John Doe",
        price : 250

        },
        {
            code: "web002",
            title: "React Developer",
            author: "Jane Smith",
            price: 300
        },

        {
          code : "Web003",
          title : "java for back end",
          author : "Jada Smith",
          price : 400

        }
    ]

    const numberOfbook = books.length;
    const totalPrice = books.reduce((total, book) => total + book.price, 0);

    
  return (
    <div>
      <h1>Home Page</h1>
      <p>Welcome to the Home Page!</p>
      <div> gender==="f" ? "Female" : "Male" </div>
      <ul>  
        {books.map((book) => (
          <li key={book.code}>
            <h2>{book.title}</h2>




















            
            <p>Author: {book.author}</p>
          </li>
        ))}
      </ul>

      <div>the total price for this //there put number of book is //total price</div>
      <div>Number of books: {numberOfbook}</div>
      <div>Total price: {totalPrice}</div>

      
    </div>
  )
}

export default HomePage
