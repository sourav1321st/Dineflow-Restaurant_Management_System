import { useState } from "react";
import { loginRestaurant } from "../api/authApi";
import useAuth from "../context/useAuth";

function LoginPage() {

    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");
    const { login } = useAuth();

    async function handleLogin(event) {

        event.preventDefault();

        if (loading) {
            return;
        }

        setLoading(true);
        setError("");

        try {

            const credentials = {
                email: email,
                password: password
            };

            const data = await loginRestaurant(credentials);

            login(data);


        } catch {

            setError("Login failed. Please check your credentials or connection.");

        } finally {

            setLoading(false);
        }
    }


    return (
        <div>
            <h1>Restaurant Login</h1>

            <form onSubmit={handleLogin}>

                <input
                    type="email"
                    placeholder="Enter email"
                    value={email}
                    onChange={(event) => setEmail(event.target.value)}
                    autoComplete="email"
                    required
                />

                <input
                    type="password"
                    placeholder="Enter password"
                    value={password}
                    onChange={(event) => setPassword(event.target.value)}
                    autoComplete="current-password"
                    required
                />

                <button type="submit" disabled={loading}>
                    {loading ? "Logging in..." : "Login"}
                </button>

            </form>

            {error && <p role="alert">{error}</p>}
        </div>
    );
}

export default LoginPage;