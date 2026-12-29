import { Routes, Route, Navigate } from 'react-router';

import OwnerLayout from '../layouts/OwnerLayout/OwnerLayout.jsx';

import DashboardPage from '../features/dashboard/pages/DashboardPage.jsx';
import MenuPage from '../features/menu/pages/MenuPage.jsx';
import TablePage from '../features/tables/pages/TablePage.jsx';
import OrderPage from '../features/orders/pages/OrderPage.jsx';
import BillingPage from '../features/billing/pages/BillingPage.jsx';
import SettingsPage from '../features/settings/pages/SettingsPage.jsx';
import LoginPage from "../features/auth/pages/LoginPage";
import ProtectedRoute from "./ProtectedRoute";
import PublicRoute from "./PublicRoute";

function AppRoutes() {

    return (
        <Routes>

            <Route element={<PublicRoute />}>
                <Route path="/login" element={<LoginPage />} />
            </Route>
                <Route element={<ProtectedRoute />}>

                    <Route element={<OwnerLayout />}>

                        <Route
                            index
                            element={<Navigate to="/dashboard" replace />}
                        />

                        <Route path="/dashboard" element={<DashboardPage />} />

                        <Route path="/menu" element={<MenuPage />} />

                        <Route path="/tables" element={<TablePage />} />

                        <Route path="/orders" element={<OrderPage />} />

                        <Route path="/billing" element={<BillingPage />} />

                        <Route path="/settings" element={<SettingsPage />} />



                        </Route>
                </Route>
            <Route path="*" element={<h2>404 - Page Not Found</h2>} />
        </Routes>
    );
}

export default AppRoutes;