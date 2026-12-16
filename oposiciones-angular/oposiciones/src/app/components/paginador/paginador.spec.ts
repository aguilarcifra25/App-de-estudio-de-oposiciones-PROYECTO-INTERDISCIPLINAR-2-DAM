import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Paginador } from './paginador';

describe('Paginador', () => {
  let component: Paginador;
  let fixture: ComponentFixture<Paginador>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Paginador],
    }).compileComponents();

    fixture = TestBed.createComponent(Paginador);
    fixture.componentRef.setInput('pagina', 0);
    fixture.componentRef.setInput('totalPaginas', 3); 
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
