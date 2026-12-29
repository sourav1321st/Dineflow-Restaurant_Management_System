import { useState } from "react";
import AuthContext from "./AuthContext";
import { setToken, clearToken } from "../../../services/tokenStore";

function AuthProvider({ children }) {

    const [restaurant, setRestaurant] = useState(null);

    const isAuthenticated = restaurant !== null;

    function login(data) {

        setToken(data.token);

        setRestaurant({
            restaurantId: data.restaurantId,
            restaurantName: data.restaurantName
        });
    }

    function logout() {

        clearToken();

        setRestaurant(null);
    }

    return (
        <AuthContext.Provider
            value={{
                restaurant,
                isAuthenticated,
                login,
                logout
            }}
        >
            {children}
        </AuthContext.Provider>
    );
}

export default AuthProvider;