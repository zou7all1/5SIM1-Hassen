import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { App } from './app';

describe('App', () => {
  it('shows the menu with links to the four pages', async () => {
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [provideRouter([])],
    }).compileComponents();
    const fixture = TestBed.createComponent(App);
    await fixture.whenStable();

    const element = fixture.nativeElement as HTMLElement;
    const links = Array.from(element.querySelectorAll('a.nav-item')).map(a => a.getAttribute('href'));
    expect(links).toEqual(['/entreprises', '/equipes', '/projets', '/projets-detailles']);
    expect(element.querySelector('router-outlet')).toBeTruthy();
  });
});
