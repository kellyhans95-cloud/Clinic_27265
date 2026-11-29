import React from 'react'
import { useState } from 'react';



function LoginPage() {

const [username, setUsername] = useState("");
const [password, setPassword] = useState("");

function handleLogin() {
     alert("Username: " + username + "\nPassword: " + password);
}


  return (
    <div>
      <h2>Login Page</h2>

            <div>
                <label>Username:</label>
                <input
                    type="text"
                    value={username}
                    onChange={(e) => setUsername(e.target.value)}
                />
            </div>

            <div>
                <label>Password:</label>
                <input
                    type="password"
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                />
            </div>

            <button onClick={handleLogin}>
                Login
            </button>
    </div>
  )
}

export default LoginPage