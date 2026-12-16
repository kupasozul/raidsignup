import { useEffect, useState } from "react";
import { api, clearSession, readSession, saveSession } from "./api.js";
import RaidBoard from "./RaidBoard.jsx";

function App() {
    const [session, setSession] = useState(readSession);
    const [mode, setMode] = useState("login");
    const [username, setUsername] = useState("");
    const [password, setPassword] = useState("");
    const [message, setMessage] = useState("");

    useEffect(() => {
        function handleLogout() {
            setSession(null);
            setMessage("A munkamenet lejárt. Jelentkezz be újra.");
        }

        window.addEventListener("auth:logout", handleLogout);
        return () => window.removeEventListener("auth:logout", handleLogout);
    }, []);

    async function handleSubmit(event) {
        event.preventDefault();
        setMessage("");

        try {
            const result = await api(`/auth/${mode === "register" ? "register" : "login"}`, {
                method: "POST",
                body: JSON.stringify({ username, password })
            });

            saveSession(result);
            setSession(result);
            setPassword("");
        } catch (error) {
            setMessage(error.message);
        }
    }

    function handleLogout() {
        clearSession();
        setSession(null);
        setMessage("");
    }

    if (session) {
        return <RaidBoard session={session} onLogout={handleLogout} />;
    }

    return (
        <main className="panel">
            <h1>WoW Raid Signup</h1>
            <h2>{mode === "register" ? "Regisztráció" : "Bejelentkezés"}</h2>

            <form onSubmit={handleSubmit}>
                <label>
                    Felhasználónév
                    <input
                        autoComplete="username"
                        minLength={mode === "register" ? 3 : undefined}
                        required
                        value={username}
                        onChange={(event) => setUsername(event.target.value)}
                    />
                </label>

                <label>
                    Jelszó
                    <input
                        autoComplete={mode === "register" ? "new-password" : "current-password"}
                        minLength={mode === "register" ? 8 : undefined}
                        required
                        type="password"
                        value={password}
                        onChange={(event) => setPassword(event.target.value)}
                    />
                </label>

                <button type="submit">
                    {mode === "register" ? "Regisztráció" : "Bejelentkezés"}
                </button>
            </form>

            <button
                className="secondary"
                onClick={() => {
                    setMode(mode === "register" ? "login" : "register");
                    setMessage("");
                }}
            >
                {mode === "register" ? "Már van fiókod? Jelentkezz be" : "Nincs fiókod? Regisztrálj"}
            </button>

            {message && <p role="alert">{message}</p>}
        </main>
    );
}

export default App;