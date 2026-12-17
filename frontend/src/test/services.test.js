import { api, clean, toApiError } from '../services/api';
import { eventService } from '../services/eventService';
import { registrationService } from '../services/registrationService';

describe('API services', () => {
  afterEach(() => jest.restoreAllMocks());

  it('omits empty query parameters', () => {
    expect(clean({ page: 0, keyword: '', status: undefined, category: 'Tech' })).toEqual({ page: 0, category: 'Tech' });
  });

  it('normalises backend and network errors', () => {
    const error = toApiError({ response: { status: 400, data: { message: 'Validation failed', validationErrors: { title: 'x' } } } });
    expect(error).toEqual({ status: 400, message: 'Validation failed', validationErrors: { title: 'x' } });
    expect(toApiError({}).message).toMatch(/Cannot reach/);
  });

  it('calls the backend paths', async () => {
    const get = jest.spyOn(api, 'get').mockResolvedValue({ data: 1 });
    const post = jest.spyOn(api, 'post').mockResolvedValue({ data: 2 });
    const patch = jest.spyOn(api, 'patch').mockResolvedValue({ data: 3 });
    await eventService.getPage({ page: 1, status: '' });
    await registrationService.register(4, 5);
    await registrationService.cancel(9);
    expect(get).toHaveBeenCalledWith('/events/page', { params: { page: 1 } });
    expect(post).toHaveBeenCalledWith('/registrations', { eventId: 4, attendeeId: 5 });
    expect(patch).toHaveBeenCalledWith('/registrations/9/cancel');
  });
});
