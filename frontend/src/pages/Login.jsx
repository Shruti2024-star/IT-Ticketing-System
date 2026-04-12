import React, { useState, useContext } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { authService } from '../service/authService';
import { AuthContext } from '../context/AuthContext';
import { Ticket } from 'lucide-react';

const Login = () => {
    const [credentials, setCredentials] = useState({ email: '', password: '' });
    const [error, setError] = useState('');
    const { login } = useContext(AuthContext);
    const navigate = useNavigate();

    const handleChange = (e) => {
        setCredentials({...credentials, [e.target.name]: e.target.value});
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        try {
            const token = await authService.login(credentials);
            if(token && token !== "Fail") {
                // The backend returns the token string directly
                login(token, { username: credentials.email }); // map email to username for UI
                navigate('/');
            } else {
                setError("Login failed. Check your credentials.");
            }
        } catch (err) {
            setError(err.response?.data?.message || 'Login failed. Please check credentials.');
        }
    };

    return (
        <div className="auth-container">
            <div className="auth-card glass-panel">
                <div className="auth-header">
                    <Ticket className="auth-icon" size={48} />
                    <h2>Welcome Back</h2>
                    <p>Enter your credentials to access your account</p>
                </div>
                {error && <div className="error-alert">{error}</div>}
                <form onSubmit={handleSubmit} className="auth-form">
                    <div className="form-group">
                        <label>Email</label>
                        <input type="email" name="email" value={credentials.email} onChange={handleChange} required placeholder="e.g. admin@example.com" />
                    </div>
                    <div className="form-group">
                        <label>Password</label>
                        <input type="password" name="password" value={credentials.password} onChange={handleChange} required placeholder="••••••••" />
                    </div>
                    <button type="submit" className="btn-primary w-100">Sign In</button>
                </form>
                <div className="auth-footer">
                    <p>Don't have an account? <Link to="/register">Create one</Link></p>
                </div>
            </div>
        </div>
    );
};

export default Login;
