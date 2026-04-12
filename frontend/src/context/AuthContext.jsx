import React, { createContext, useState, useEffect } from 'react';
import { jwtDecode } from 'jwt-decode';

export const AuthContext = createContext();

export const AuthProvider = ({ children }) => {
    const [user, setUser] = useState(null);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        const token = localStorage.getItem('token');
        if (token) {
            try {
                const decoded = jwtDecode(token);
                
                const storedUser = localStorage.getItem('user');
                if(storedUser) {
                    const parsedUser = JSON.parse(storedUser);
                    setUser({ ...parsedUser, role: decoded.role });
                } else {
                    setUser({ token, role: decoded.role });
                }
            } catch (err) {
                console.error("Invalid token");
                localStorage.removeItem('token');
                localStorage.removeItem('user');
            }
        }
        setLoading(false);
    }, []);

    const login = (token, userData) => {
        localStorage.setItem('token', token);
        if(userData) localStorage.setItem('user', JSON.stringify(userData));
        
        try {
            const decoded = jwtDecode(token);
            setUser({ ...(userData || {}), role: decoded.role, token });
        } catch(e) {
            setUser(userData || { token });
        }
    };

    const logout = () => {
        localStorage.removeItem('token');
        localStorage.removeItem('user');
        setUser(null);
    };

    return (
        <AuthContext.Provider value={{ user, login, logout, loading }}>
            {children}
        </AuthContext.Provider>
    );
};
