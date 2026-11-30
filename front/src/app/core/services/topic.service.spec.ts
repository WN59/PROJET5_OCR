import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { environment } from '../../../environments/environment';
import { TopicService } from './topic.service';

describe('TopicService', () => {
  let service: TopicService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(TopicService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    http.verify();
  });

  it('subscribe posts to topic endpoint', () => {
    service.subscribe(3).subscribe((topic) => {
      expect(topic.id).toBe(3);
    });

    const req = http.expectOne(`${environment.apiUrl}/topics/3/subscribe`);
    expect(req.request.method).toBe('POST');
    req.flush({ id: 3, name: 'Java', description: 'JVM' });
  });

  it('unsubscribe deletes subscription', () => {
    service.unsubscribe(3).subscribe();

    const req = http.expectOne(`${environment.apiUrl}/topics/3/subscribe`);
    expect(req.request.method).toBe('DELETE');
    req.flush(null);
  });
});
