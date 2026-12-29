import { useState, useEffect } from "react";
import { getDashboardData } from "../api/dashboardApi";
import StatCard from "../components/StatCard";
import "./DashboardPage.css";

function DashboardPage() {

    const [dashboardData, setDashboardData] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    useEffect(() => {

        let ignore = false;

        async function fetchDashboard() {

            try {

                const data = await getDashboardData();

                if (!ignore) {
                    setDashboardData(data);
                }

            } catch {

                if (!ignore) {
                    setError("Failed to load dashboard");
                }

            } finally {

                if (!ignore) {
                    setLoading(false);
                }
            }
        }

        fetchDashboard();

        return () => {
            ignore = true;
        };

    }, []);

    if (loading) {
        return <p>Loading dashboard...</p>;
    }

    if (error) {
        return <p role="alert">{error}</p>;
    }

    if (!dashboardData) {
        return <p>No dashboard data available.</p>;
    }

    return (
        <div className="dashboard-page">

            <h2>Dashboard</h2>

            <section className="dashboard-section">

                <h3>Revenue Overview</h3>

                <div className="stats-grid">

                    <StatCard
                        title="Today's Revenue"
                        value={`₹${dashboardData.todayRevenue}`}
                    />

                    <StatCard
                        title="Monthly Revenue"
                        value={`₹${dashboardData.monthlyRevenue}`}
                    />

                    <StatCard
                        title="Average Daily Revenue"
                        value={`₹${dashboardData.averageDailyRevenue}`}
                    />

                    <StatCard
                        title="Total Revenue"
                        value={`₹${dashboardData.totalRevenue}`}
                    />

                </div>

            </section>

            <section className="dashboard-section">

                <h3>Order & Menu Overview</h3>

                <div className="stats-grid">

                    <StatCard
                        title="Active Orders"
                        value={dashboardData.activeOrders}
                    />

                    <StatCard
                        title="Total Orders"
                        value={dashboardData.totalOrders}
                    />

                    <StatCard
                        title="Total Categories"
                        value={dashboardData.totalCategories}
                    />

                    <StatCard
                        title="Total Menu Items"
                        value={dashboardData.totalMenuItems}
                    />

                </div>

            </section>

            <section className="dashboard-section">

                <h3>Table Overview</h3>

                <div className="stats-grid">

                    <StatCard
                        title="Total Tables"
                        value={dashboardData.totalTables}
                    />

                    <StatCard
                        title="Available Tables"
                        value={dashboardData.availableTables}
                    />

                    <StatCard
                        title="Occupied Tables"
                        value={dashboardData.occupiedTables}
                    />

                    <StatCard
                        title="Reserved Tables"
                        value={dashboardData.reservedTables}
                    />

                </div>

            </section>

        </div>
    );
}

export default DashboardPage;