import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { EntrepriseService } from './entreprise.service';
import { EquipeService } from './equipe.service';
import { ProjetService } from './projet.service';
import { ProjetDetailleService } from './projet-detaille.service';

describe('Services HTTP', () => {
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    http = TestBed.inject(HttpTestingController);
  });
  afterEach(() => http.verify());

  // repond a l'appel attendu et renvoie sa methode HTTP
  const attend = (url: string) => {
    const appel = http.expectOne(url);
    appel.flush(null);
    return appel.request.method;
  };

  for (const [Service, api] of [
    [EntrepriseService, '/api/entreprise'],
    [EquipeService, '/api/equipe'],
    [ProjetService, '/api/projet'],
    [ProjetDetailleService, '/api/projet-detaille'],
  ] as const) {
    it(`CRUD ${api}`, () => {
      const s: any = TestBed.inject<any>(Service);
      s.getAll().subscribe(); expect(attend(`${api}/all`)).toBe('GET');
      s.getById(1).subscribe(); expect(attend(`${api}/get/1`)).toBe('GET');
      s.add({}).subscribe(); expect(attend(`${api}/add`)).toBe('POST');
      s.update({}).subscribe(); expect(attend(`${api}/update`)).toBe('PUT');
      s.delete(1).subscribe(); expect(attend(`${api}/delete/1`)).toBe('DELETE');
    });
  }

  it('affectations', () => {
    TestBed.inject(EquipeService).assignToEntreprise(1, 2).subscribe();
    expect(attend('/api/equipe/assign-entreprise/1/2')).toBe('PUT');
    TestBed.inject(ProjetDetailleService).assignToProjet(3, 4).subscribe();
    expect(attend('/api/projet-detaille/assign-projet/3/4')).toBe('PUT');
  });
});
