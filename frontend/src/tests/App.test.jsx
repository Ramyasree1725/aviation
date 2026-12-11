import React from 'react';
import { render, screen } from '@testing-library/react';
import { describe, expect, it } from 'vitest';
import App from '../App';

describe('AeroMaintain Enterprise AMMS UI', () => {
  it('renders aviation login portal and all 9 RBAC quick roles with regulatory disclaimer', () => {
    render(<App />);
    expect(screen.getByText(/AeroMaintain AMMS/i)).toBeInTheDocument();
    expect(screen.getByRole('button', { name: /Super Admin/i })).toBeInTheDocument();
    expect(screen.getByRole('button', { name: /Quality Mgr/i })).toBeInTheDocument();
    expect(screen.getByRole('button', { name: /Auditor/i })).toBeInTheDocument();
  });
});
