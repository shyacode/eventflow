import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router-dom';
import Organizers from '../pages/Organizers';
import Pagination from '../components/common/Pagination';
import { ThemeProvider, useTheme, STORAGE_KEY } from '../context/ThemeContext';
import { ToastProvider } from '../context/ToastContext';
import { organizerService } from '../services/organizerService';

const row = { id: 1, name: 'Priya', email: 'priya@example.com', organization: 'Circle', phone: '', eventCount: 2 };
const page = { content: [row], page: 0, totalPages: 1, totalElements: 1 };
const renderPage = () => render(<ToastProvider><MemoryRouter><Organizers /></MemoryRouter></ToastProvider>);

describe('Organizers page', () => {
  beforeEach(() => {
    jest.spyOn(organizerService, 'getPage').mockResolvedValue(page);
  });
  afterEach(() => jest.restoreAllMocks());

  it('validates the form before calling the API', async () => {
    const create = jest.spyOn(organizerService, 'create');
    renderPage();
    await userEvent.click(screen.getByRole('button', { name: /add organizer/i }));
    await userEvent.click(screen.getByRole('button', { name: 'Save' }));
    expect(await screen.findByText('Name is required')).toBeInTheDocument();
    expect(create).not.toHaveBeenCalled();
  });

  it('creates an organizer and shows backend field errors', async () => {
    const create = jest.spyOn(organizerService, 'create')
      .mockRejectedValueOnce({ message: 'An organizer with this email already exists', validationErrors: {} })
      .mockResolvedValue(row);
    renderPage();
    await userEvent.click(screen.getByRole('button', { name: /add organizer/i }));
    await userEvent.type(screen.getByLabelText(/^Name/), 'Asha');
    await userEvent.type(screen.getByLabelText(/^Email/), 'asha@example.com');
    await userEvent.type(screen.getByLabelText(/^Organization/), 'Guild');
    await userEvent.click(screen.getByRole('button', { name: 'Save' }));
    expect(await screen.findByText(/already exists/)).toBeInTheDocument();
    await userEvent.click(screen.getByRole('button', { name: 'Save' }));
    await waitFor(() => expect(screen.getByText('Organizer created')).toBeInTheDocument());
    expect(create).toHaveBeenLastCalledWith({ name: 'Asha', email: 'asha@example.com', organization: 'Guild', phone: '' });
  });

  it('asks before deleting', async () => {
    const remove = jest.spyOn(organizerService, 'remove').mockResolvedValue();
    renderPage();
    await userEvent.click(await screen.findByRole('button', { name: 'Delete Priya' }));
    expect(remove).not.toHaveBeenCalled();
    await userEvent.click(screen.getByRole('button', { name: 'Delete' }));
    expect(remove).toHaveBeenCalledWith(1);
  });
});

it('pagination moves between pages', async () => {
  const onChange = jest.fn();
  render(<Pagination page={0} totalPages={3} totalElements={25} onChange={onChange} />);
  expect(screen.getByRole('button', { name: 'Previous' })).toBeDisabled();
  await userEvent.click(screen.getByRole('button', { name: 'Next' }));
  expect(onChange).toHaveBeenCalledWith(1);
});

it('theme toggle persists to localStorage', async () => {
  const Toggle = () => { const { toggle } = useTheme(); return <button type="button" onClick={toggle}>t</button>; };
  render(<ThemeProvider><Toggle /></ThemeProvider>);
  await userEvent.click(screen.getByText('t'));
  expect(localStorage.getItem(STORAGE_KEY)).toBe('dark');
  expect(document.documentElement.getAttribute('data-bs-theme')).toBe('dark');
});
