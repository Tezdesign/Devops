import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { App } from './app';
import { appConfig } from './app.config';
import { routes } from './app.routes';

describe('App', () => {
  it('affiche la barre de navigation', async () => {
    TestBed.configureTestingModule({ providers: [provideRouter(routes)] });
    const fixture = TestBed.createComponent(App);
    await fixture.whenStable();
    expect(fixture.nativeElement.querySelector('app-navbar a')).not.toBeNull();
  });

  it('declare les quatre pages et les providers', () => {
    expect(routes.filter(r => r.component)).toHaveLength(4);
    expect(appConfig.providers.length).toBeGreaterThan(0);
  });
});
