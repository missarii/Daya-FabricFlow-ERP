import { describe, it, expect, vi } from 'vitest';
import { render, screen, fireEvent } from '@testing-library/react';
import '@testing-library/jest-dom';
import { MemoryRouter } from 'react-router-dom';
import { StatusBadge } from './components/common/StatusBadge';
import { KpiCard } from './components/common/KpiCard';
import { LoginPage } from './pages/LoginPage';

vi.mock('./hooks/useAuth', () => ({
  useAuth: () => ({
    user: null,
    login: vi.fn(),
    logout: vi.fn(),
    refreshProfile: vi.fn(),
    hasPermission: () => false,
    hasRole: () => false
  })
}));

vi.mock('./api/client', () => ({
  api: {
    post: vi.fn(),
    get: vi.fn()
  }
}));

describe('Daya FabricFlow UI Components', () => {
  it('renders StatusBadge formatted label', () => {
    render(<StatusBadge status="PENDING_INSPECTION" />);
    expect(screen.getByText('PENDING INSPECTION')).toBeInTheDocument();
  });

  it('renders KpiCard value and title', () => {
    render(<KpiCard title="Inventory Value" value="$84,500" icon={<span>$</span>} />);
    expect(screen.getByText('Inventory Value')).toBeInTheDocument();
    expect(screen.getByText('$84,500')).toBeInTheDocument();
  });

  it('allows selecting a job role on LoginPage and updates login CTA', () => {
    render(
      <MemoryRouter>
        <LoginPage />
      </MemoryRouter>
    );

    expect(screen.getByText('Sign in to ERP Workspace')).toBeInTheDocument();
    expect(screen.getByRole('button', { name: /Login as System Admin/i })).toBeInTheDocument();

    const roleTrigger = screen.getByRole('button', { name: /System Admin/i, expanded: false });
    fireEvent.click(roleTrigger);

    const qaOption = screen.getByRole('option', { name: /Quality Inspector/i });
    fireEvent.click(qaOption);

    expect(screen.getByLabelText('Username')).toHaveValue('qa.inspector');
    expect(screen.getByRole('button', { name: /Login as Quality Inspector/i })).toBeInTheDocument();
  });
});
