import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ProjetsDetaillesComponent } from './projets-detailles';

const BACKEND = 'http://localhost:8081';
const API = `${BACKEND}/projet-detaille`;
const ITEM = { id: 1, description: 'API', technologie: 'Spring Boot', coutProvisoire: 1500, dateDebut: '2026-12-01', projet: { id: 7 } };

describe('ProjetsDetaillesComponent', () => {
  let fixture: ComponentFixture<ProjetsDetaillesComponent>;
  let element: HTMLElement;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [ProjetsDetaillesComponent],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(ProjetsDetaillesComponent);
    element = fixture.nativeElement;
  });

  afterEach(() => {
    http.verify();
    vi.restoreAllMocks();
  });

  async function open(items: unknown[]) {
    fixture.detectChanges();
    http.expectOne(`${API}/all`).flush(items);
    http.expectOne(`${BACKEND}/projet/all`).flush([{ id: 7, sujet: 'DevOps' }]);
    await fixture.whenStable();
  }

  function click(label: string) {
    const button = Array.from(element.querySelectorAll('button')).find(b => b.textContent!.includes(label));
    expect(button, `button "${label}"`).toBeTruthy();
    button!.click();
  }

  it('shows a message when there is nothing yet', async () => {
    await open([]);
    expect(element.querySelector('.empty')).toBeTruthy();
    expect(element.querySelector('table')).toBeNull();
  });

  it('shows the rows returned by the backend', async () => {
    await open([ITEM]);
    expect(element.querySelectorAll('tbody tr').length).toBe(1);
    expect(element.querySelector('tbody')!.textContent).toContain('Spring Boot');
  });

  it('adds a new item, closes the form and reloads the list', async () => {
    await open([]);
    click('+ Ajouter');
    await fixture.whenStable();
    const input = element.querySelectorAll('input')[1];
    input.value = 'Spring Boot';
    input.dispatchEvent(new Event('input'));
    click('Enregistrer');

    const call = http.expectOne(`${API}/add`);
    expect(call.request.method).toBe('POST');
    expect(call.request.body.technologie).toBe('Spring Boot');
    call.flush(ITEM);
    http.expectOne(`${API}/all`).flush([ITEM]);
    await fixture.whenStable();
    expect(element.querySelector('.form-card')).toBeNull();
    expect(element.querySelectorAll('tbody tr').length).toBe(1);
  });

  it('sends the projet chosen in the list', async () => {
    await open([]);
    click('+ Ajouter');
    await fixture.whenStable();
    const select = element.querySelector('select')!;
    select.value = '7';
    select.dispatchEvent(new Event('change'));
    click('Enregistrer');

    const call = http.expectOne(`${API}/add`);
    expect(call.request.body.projet).toEqual({ id: 7 });
    call.flush(ITEM);
    http.expectOne(`${API}/all`).flush([ITEM]);
  });

  it('updates an existing item', async () => {
    await open([ITEM]);
    click('Modifier');
    await fixture.whenStable();
    click('Mettre à jour');

    const call = http.expectOne(`${API}/update`);
    expect(call.request.method).toBe('PUT');
    expect(call.request.body.id).toBe(1);
    call.flush(ITEM);
    http.expectOne(`${API}/all`).flush([ITEM]);
  });

  it('deletes only after confirmation', async () => {
    await open([ITEM]);
    const confirm = vi.spyOn(window, 'confirm').mockReturnValue(false);
    click('Supprimer');
    http.expectNone(`${API}/delete/1`);

    confirm.mockReturnValue(true);
    click('Supprimer');
    http.expectOne(`${API}/delete/1`).flush(null);
    http.expectOne(`${API}/all`).flush([]);
  });

  it('closes the form on cancel without saving', async () => {
    await open([]);
    click('+ Ajouter');
    await fixture.whenStable();
    click('Annuler');
    await fixture.whenStable();
    expect(element.querySelector('.form-card')).toBeNull();
  });
});
