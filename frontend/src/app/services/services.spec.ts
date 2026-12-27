import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { EntrepriseService } from './entreprise.service';
import { EquipeService } from './equipe.service';
import { ProjetService } from './projet.service';
import { ProjetDetailleService } from './projet-detaille.service';

const BACKEND = 'http://localhost:8081';

describe('API services', () => {
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  function expectCall(method: string, path: string, body: unknown = null) {
    const call = http.expectOne(BACKEND + path);
    expect(call.request.method).toBe(method);
    expect(call.request.body).toEqual(body);
    call.flush(null);
  }

  const services = [
    { path: '/entreprise', type: EntrepriseService },
    { path: '/equipe', type: EquipeService },
    { path: '/projet', type: ProjetService },
    { path: '/projet-detaille', type: ProjetDetailleService },
  ];

  for (const { path, type } of services) {
    it(`${path}: every operation calls the right backend address`, () => {
      // The four services share the same five operations.
      const service = TestBed.inject<any>(type as any);
      const item = { id: 1 };

      service.getAll().subscribe();
      expectCall('GET', `${path}/all`);
      service.getById(1).subscribe();
      expectCall('GET', `${path}/get/1`);
      service.add(item).subscribe();
      expectCall('POST', `${path}/add`, item);
      service.update(item).subscribe();
      expectCall('PUT', `${path}/update`, item);
      service.delete(1).subscribe();
      expectCall('DELETE', `${path}/delete/1`);
    });
  }

  it('assigns a team to a company', () => {
    TestBed.inject(EquipeService).assignToEntreprise(1, 5).subscribe();
    expectCall('PUT', '/equipe/assign-entreprise/1/5', {});
  });

  it('assigns a project detail to a project', () => {
    TestBed.inject(ProjetDetailleService).assignToProjet(1, 7).subscribe();
    expectCall('PUT', '/projet-detaille/assign-projet/1/7', {});
  });
});
