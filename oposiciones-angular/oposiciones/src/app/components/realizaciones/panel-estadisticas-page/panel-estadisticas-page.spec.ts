import { ComponentFixture, TestBed } from '@angular/core/testing';
import { PanelEstadisticasPage } from './panel-estadisticas-page';

describe('PanelEstadisticasPage', () => {
  let component: PanelEstadisticasPage;
  let fixture: ComponentFixture<PanelEstadisticasPage>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PanelEstadisticasPage],
    }).compileComponents();

    fixture = TestBed.createComponent(PanelEstadisticasPage);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
