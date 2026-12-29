import apiClient from "../../../services/apiClient";

export async function getDashboardData() {

    const response = await apiClient.get("/api/dashboard");

    return response.data;
}