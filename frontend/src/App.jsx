import React from 'react';
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import LoginPage from './pages/LoginPage';
import AeroWorkspace from './pages/AeroWorkspace';

function Protected({ children }) {
  const { user } = useAuth();
  return user ? children : <Navigate to="/login" replace />;
}

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/login" element={<LoginPage />} />
          <Route path="/amms" element={<Protected><AeroWorkspace /></Protected>} />
          <Route path="*" element={<Navigate to="/amms" replace />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}
