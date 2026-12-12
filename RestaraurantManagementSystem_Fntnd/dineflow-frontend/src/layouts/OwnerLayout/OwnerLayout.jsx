import { Outlet } from 'react-router';

import Sidebar from '../../components/Sidebar/Sidebar.jsx';
import Header from '../../components/Header/Header.jsx';

import './OwnerLayout.css';

function OwnerLayout() {

    return (
        <div className="owner-layout">

            <Sidebar />

            <main className="owner-content">

                <Header />

                <Outlet />

            </main>

        </div>
    );
}

export default OwnerLayout;