import { useState } from "react";
import Button from "./Button";

function LoginPage() {
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
    
function loginAction(){
    alert('the user for this user is ${username} and the password is ${password}');
}
 

  return (
    <div>
        <div>
            <label >Username</label><input type="text" onChange={(e) => setUsername(e.target.value)} />
        </div>
        <div>
            <label>Password</label><input type="password" onChange={(e) => setPassword(e.target.value)} />
        </div>
        <Button buttonLabel="LOGIN" action={loginAction} />
    </div>
  );

}