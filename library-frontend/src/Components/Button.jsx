import React from 'react'

function Button() {

    const [count, setCount] = React.useState(0);

    function handleClick() {
        setCount(count + 1);
    }
  return (
    <div>
      <button onClick={handleClick}>Click Me</button>
      <p>Count: {count}</p>
    </div>
  )
}

export default Button
