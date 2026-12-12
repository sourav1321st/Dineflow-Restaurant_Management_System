import SidebarItem from './SidebarItem.jsx';
import './Sidebar.css';

const navigationItems = [
    { id: 1, label: "Dashboard", path: "/dashboard" },
    { id: 2, label: "Menu Management", path: "/menu" },
    { id: 3, label: "Table Management", path: "/tables" },
    { id: 4, label: "Order Management", path: "/orders" },
    { id: 5, label: "Billing", path: "/billing" },
    { id: 6, label: "Settings", path: "/settings" }
];

function Sidebar() {

    return (
        <aside className="sidebar">

            <h2 className="sidebar-brand">
                DineFlow
            </h2>

            <nav className="sidebar-nav">

                <ul>
                    {navigationItems.map(item => (

                        <SidebarItem
                            key={item.id}
                            label={item.label}
                            path={item.path}
                        />

                    ))}
                </ul>

            </nav>

            <button className="sidebar-logout">
                Logout
            </button>

        </aside>
    );
}

export default Sidebar;