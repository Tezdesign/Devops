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

  const attend = (method: string, url: string) => http.expectOne({ method, url }).flush(null);

  for (const [Service, api] of [
    [EntrepriseService, '/api/entreprise'],
    [EquipeService, '/api/equipe'],
    [ProjetService, '/api/projet'],
    [ProjetDetailleService, '/api/projet-detaille'],
  ] as const) {
    it(`CRUD ${api}`, () => {
      const s: any = TestBed.inject<any>(Service);
      s.getAll().subscribe(); attend('GET', `${api}/all`);
      s.getById(1).subscribe(); attend('GET', `${api}/get/1`);
      s.add({}).subscribe(); attend('POST', `${api}/add`);
      s.update({}).subscribe(); attend('PUT', `${api}/update`);
      s.delete(1).subscribe(); attend('DELETE', `${api}/delete/1`);
    });
  }

  it('affectations', () => {
    TestBed.inject(EquipeService).assignToEntreprise(1, 2).subscribe();
    attend('PUT', '/api/equipe/assign-entreprise/1/2');
    TestBed.inject(ProjetDetailleService).assignToProjet(3, 4).subscribe();
    attend('PUT', '/api/projet-detaille/assign-projet/3/4');
  });
});
