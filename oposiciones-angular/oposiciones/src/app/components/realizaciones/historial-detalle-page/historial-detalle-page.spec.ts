import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { HistorialDetallePage } from './historial-detalle-page';

describe('HistorialDetallePage', () => {
  let component: HistorialDetallePage;
  let fixture: ComponentFixture<HistorialDetallePage>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [HistorialDetallePage],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    }).compileComponents();

    fixture = TestBed.createComponent(HistorialDetallePage);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
