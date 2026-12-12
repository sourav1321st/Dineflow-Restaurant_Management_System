import { NavLink } from 'react-router';

function SidebarItem(props) {

    return (
        <li>

            <NavLink
                to={props.path}
                className={({ isActive }) =>
                    isActive
                        ? "sidebar-item active"
                        : "sidebar-item"
                }
            >
                {props.label}

            </NavLink>

        </li>
    );
}

export default SidebarItem;