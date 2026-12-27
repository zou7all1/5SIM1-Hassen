import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { EquipesComponent } from './equipes';

const BACKEND = 'http://localhost:8081';
const API = `${BACKEND}/equipe`;
const ITEM = { id: 1, nom: 'Equipe A', specialite: 'Backend', entreprise: { id: 5, nom: 'Esprit' } };

describe('EquipesComponent', () => {
  let fixture: ComponentFixture<EquipesComponent>;
  let element: HTMLElement;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [EquipesComponent],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(EquipesComponent);
    element = fixture.nativeElement;
  });

  afterEach(() => {
    http.verify();
    vi.restoreAllMocks();
  });

  async function open(items: unknown[]) {
    fixture.detectChanges();
    http.expectOne(`${API}/all`).flush(items);
    http.expectOne(`${BACKEND}/entreprise/all`).flush([{ id: 5, nom: 'Esprit', adresse: 'Ariana' }]);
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
    expect(element.querySelector('tbody')!.textContent).toContain('Equipe A');
  });

  it('adds a new item, closes the form and reloads the list', async () => {
    await open([]);
    click('+ Ajouter');
    await fixture.whenStable();
    const input = element.querySelectorAll('input')[0];
    input.value = 'Equipe A';
    input.dispatchEvent(new Event('input'));
    click('Enregistrer');

    const call = http.expectOne(`${API}/add`);
    expect(call.request.method).toBe('POST');
    expect(call.request.body.nom).toBe('Equipe A');
    call.flush(ITEM);
    http.expectOne(`${API}/all`).flush([ITEM]);
    await fixture.whenStable();
    expect(element.querySelector('.form-card')).toBeNull();
    expect(element.querySelectorAll('tbody tr').length).toBe(1);
  });

  it('sends the entreprise chosen in the list', async () => {
    await open([]);
    click('+ Ajouter');
    await fixture.whenStable();
    const select = element.querySelector('select')!;
    select.value = '5';
    select.dispatchEvent(new Event('change'));
    click('Enregistrer');

    const call = http.expectOne(`${API}/add`);
    expect(call.request.body.entreprise).toEqual({ id: 5 });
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
