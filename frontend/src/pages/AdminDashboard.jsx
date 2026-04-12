import React, { useState, useEffect, useContext } from 'react';
import { useNavigate } from 'react-router-dom';
import { Users, Trash2, ShieldAlert } from 'lucide-react';
import { authService } from '../service/authService';
import { AuthContext } from '../context/AuthContext';

const AdminDashboard = () => {
    const [users, setUsers] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const { user } = useContext(AuthContext);
    const navigate = useNavigate();

    useEffect(() => {
        if (user && user.role !== 'ADMIN') {
            navigate('/');
            return;
        }
        fetchUsers();
    }, [user, navigate]);

    const fetchUsers = async () => {
        try {
            const data = await authService.getAllUsers();
            setUsers(data);
            setLoading(false);
        } catch (err) {
            console.error('Error fetching users:', err);
            setError('Failed to load user roster.');
            setLoading(false);
        }
    };

    const handleDelete = async (id) => {
        if (window.confirm("Are you sure you want to completely delete this user?")) {
            try {
                await authService.deleteUser(id);
                setUsers(users.filter(u => u.id !== id));
            } catch (err) {
                console.error("Failed to delete user:", err);
                alert("Failed to delete user. They might be tied to existing tickets.");
            }
        }
    };

    if (loading) return <div className="detail-layout"><h2>Loading Admin Panel...</h2></div>;
    
    if (error) return <div className="glass-panel"><p style={{ color: 'var(--danger)' }}>{error}</p></div>;

    return (
        <div style={{ maxWidth: '1000px', margin: '0 auto' }}>
            <div className="dashboard-header">
                <div>
                    <h1 style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                        <ShieldAlert size={32} /> Admin Control Panel
                    </h1>
                    <p className="text-muted" style={{ color: 'var(--text-muted)' }}>Manage system users and access roles</p>
                </div>
            </div>

            <div className="glass-panel">
                <h3 style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '1.5rem', borderBottom: '1px solid var(--glass-border)', paddingBottom: '0.5rem' }}>
                    <Users size={20} /> Registered Users ({users.length})
                </h3>
                
                <div style={{ overflowX: 'auto' }}>
                    <table style={{ width: '100%', borderCollapse: 'collapse', textAlign: 'left' }}>
                        <thead>
                            <tr style={{ borderBottom: '1px solid var(--glass-border)', color: 'var(--text-muted)' }}>
                                <th style={{ padding: '1rem', fontWeight: '500' }}>ID</th>
                                <th style={{ padding: '1rem', fontWeight: '500' }}>Name</th>
                                <th style={{ padding: '1rem', fontWeight: '500' }}>Email</th>
                                <th style={{ padding: '1rem', fontWeight: '500' }}>Role</th>
                                <th style={{ padding: '1rem', fontWeight: '500', textAlign: 'right' }}>Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            {users.map(u => (
                                <tr key={u.id} style={{ borderBottom: '1px solid rgba(255,255,255,0.05)' }}>
                                    <td style={{ padding: '1rem' }}>#{u.id}</td>
                                    <td style={{ padding: '1rem', fontWeight: '600' }}>{u.name}</td>
                                    <td style={{ padding: '1rem', color: 'var(--text-muted)' }}>{u.email}</td>
                                    <td style={{ padding: '1rem' }}>
                                        <span className={`badge`} style={{ 
                                            background: u.role === 'ADMIN' ? 'rgba(239, 68, 68, 0.2)' : u.role === 'AGENT' ? 'rgba(245, 158, 11, 0.2)' : 'rgba(56, 189, 248, 0.2)',
                                            color: u.role === 'ADMIN' ? '#fca5a5' : u.role === 'AGENT' ? '#fcd34d' : '#bae6fd'
                                         }}>
                                            {u.role}
                                        </span>
                                    </td>
                                    <td style={{ padding: '1rem', textAlign: 'right' }}>
                                        <button 
                                            onClick={() => handleDelete(u.id)}
                                            style={{ background: 'transparent', border: 'none', color: 'var(--danger)', cursor: 'pointer', padding: '0.5rem' }}
                                            disabled={u.email === user.username}
                                            title={u.email === user.username ? "Cannot delete yourself" : "Delete User"}
                                        >
                                            <Trash2 size={18} style={{ opacity: u.email === user.username ? 0.3 : 1 }} />
                                        </button>
                                    </td>
                                </tr>
                            ))}
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    );
};

export default AdminDashboard;
