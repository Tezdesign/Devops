import { Type } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { EntreprisesComponent } from './entreprises/entreprises';
import { EquipesComponent } from './equipes/equipes';
import { ProjetsComponent } from './projets/projets';
import { ProjetsDetaillesComponent } from './projets-detailles/projets-detailles';

// [page, composant, api, ligne renvoyee par le backend, listes annexes]
const PAGES: [string, Type<any>, string, object, Record<string, object[]>][] = [
  ['entreprises', EntreprisesComponent, '/api/entreprise',
    { id: 1, nom: 'ESPRIT', adresse: 'Tunis' }, {}],
  ['equipes', EquipesComponent, '/api/equipe',
    { id: 1, nom: 'DevOps', specialite: 'CI', entreprise: { id: 2, nom: 'ESPRIT' } },
    { '/api/entreprise/all': [{ id: 2, nom: 'ESPRIT', adresse: 'Tunis' }] }],
  ['projets', ProjetsComponent, '/api/projet',
    { id: 1, sujet: 'Gestion' }, {}],
  ['projets detailles', ProjetsDetaillesComponent, '/api/projet-detaille',
    { id: 1, description: 'Pipeline', technologie: 'Jenkins', coutProvisoire: 10, dateDebut: '2026-01-01', projet: { id: 3 } },
    { '/api/projet/all': [{ id: 3, sujet: 'Gestion' }] }],
];

describe.each(PAGES)('Page %s', (_nom, Page, api, ligne, annexes) => {
  let http: HttpTestingController;
  let el: HTMLElement;
  let page: any;
  let stable: () => Promise<unknown>;

  const repond = async (rows: object[]) => {
    http.expectOne(`${api}/all`).flush(rows);
    await stable();
  };
  const clic = async (texte: string) => {
    const bouton = [...el.querySelectorAll('button')].find(b => b.textContent!.includes(texte))!;
    bouton.click();
    await stable();
  };

  beforeEach(async () => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    http = TestBed.inject(HttpTestingController);
    const fixture = TestBed.createComponent(Page);
    el = fixture.nativeElement;
    page = fixture.componentInstance;
    stable = () => fixture.whenStable();
    await stable();
    for (const [url, rows] of Object.entries(annexes)) http.expectOne(url).flush(rows);
    await repond([ligne]);
  });
  afterEach(() => { http.verify(); vi.unstubAllGlobals(); });

  it('affiche les lignes, puis une liste vide', async () => {
    expect(el.querySelectorAll('tbody tr')).toHaveLength(1);
    page.load();
    await repond([]);
    expect(el.textContent).not.toContain('Modifier');
  });

  it('ajoute puis recharge la liste', async () => {
    await clic('Ajouter');
    el.querySelectorAll<HTMLInputElement | HTMLSelectElement>('.form-grid input, .form-grid select').forEach(champ => {
      champ.dispatchEvent(new Event('input'));
      champ.dispatchEvent(new Event('change'));
    });
    await clic('Enregistrer');
    http.expectOne({ method: 'POST', url: `${api}/add` }).flush(ligne);
    await repond([ligne]);
    expect(el.querySelector('.form-grid')).toBeNull();
  });

  it('modifie puis recharge la liste', async () => {
    await clic('Modifier');
    await clic('Mettre');
    http.expectOne({ method: 'PUT', url: `${api}/update` }).flush(ligne);
    await repond([ligne]);
    expect(el.querySelector('.form-grid')).toBeNull();
  });

  it('annule sans appeler le backend', async () => {
    await clic('Ajouter');
    await clic('Annuler');
    expect(el.querySelector('.form-grid')).toBeNull();
  });

  it('supprime seulement apres confirmation', async () => {
    vi.stubGlobal('confirm', () => false);
    await clic('Supprimer');
    http.expectNone(`${api}/delete/1`);
    vi.stubGlobal('confirm', () => true);
    await clic('Supprimer');
    http.expectOne({ method: 'DELETE', url: `${api}/delete/1` }).flush(null);
    await repond([]);
    expect(el.textContent).not.toContain('Modifier');
  });
});
