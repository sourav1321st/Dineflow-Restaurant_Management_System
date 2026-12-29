
import useAuth from "../../features/auth/context/useAuth";

function Header() {

    const { restaurant } = useAuth();
    return (
        <header>
            <h1>DineFlow</h1>
            <p>{restaurant?.restaurantName}</p>
        </header>
    );
}

export default Header;