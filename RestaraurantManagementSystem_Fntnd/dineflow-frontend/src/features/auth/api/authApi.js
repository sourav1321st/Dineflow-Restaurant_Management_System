import apiClient from "../../../services/apiClient";

export async function loginRestaurant(credentials) {

    const response = await apiClient.post(
        "/api/restaurants/login",
        credentials
    );

    return response.data;
}