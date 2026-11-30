import { HttpErrorResponse } from '@angular/common/http';
import { apiErrorMessage } from './api-error';

describe('apiErrorMessage', () => {
  it('returns the API message when the body is an ErrorResponse', () => {
    const err = new HttpErrorResponse({ status: 409, error: { message: 'Déjà pris.' } });
    expect(apiErrorMessage(err, 'fallback')).toBe('Déjà pris.');
  });

  it('returns the fallback when the body has no message', () => {
    const err = new HttpErrorResponse({ status: 0, error: new ProgressEvent('error') });
    expect(apiErrorMessage(err, 'fallback')).toBe('fallback');
  });

  it('returns the fallback for a non-HTTP error', () => {
    expect(apiErrorMessage(new Error('boom'), 'fallback')).toBe('fallback');
  });
});
