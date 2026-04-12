import React, { useContext } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { AuthContext } from '../context/AuthContext';
import { Power, Ticket, ShieldAlert } from 'lucide-react';

const Navbar = () => {
    const { user, logout } = useContext(AuthContext);
    const navigate = useNavigate();

    const handleLogout = () => {
        logout();
        navigate('/login');
    };

    if (!user) return null;

    return (
        <nav className="navbar">
            <div className="navbar-brand">
                <Link to="/">
                    <Ticket className="icon" /> <span>IT Ticketing</span>
                </Link>
            </div>
            <div className="navbar-menu">
                {user?.role === 'ADMIN' && (
                    <Link to="/admin" style={{ display: 'flex', alignItems: 'center', gap: '0.4rem', color: 'var(--text)', textDecoration: 'none', marginRight: '1rem', fontWeight: '500' }}>
                        <ShieldAlert size={18} color="var(--danger)" /> Admin Panel
                    </Link>
                )}
                <span className="user-info">Logged in </span>
                <button className="btn-logout" onClick={handleLogout}>
                    <Power size={18} /> Logout
                </button>
            </div>
        </nav>
    );
};

export default Navbar;
