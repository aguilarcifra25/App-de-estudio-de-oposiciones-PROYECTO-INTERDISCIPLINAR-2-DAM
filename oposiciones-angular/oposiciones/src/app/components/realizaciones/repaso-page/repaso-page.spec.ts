import { ComponentFixture, TestBed } from '@angular/core/testing';
import { RepasoPage } from './repaso-page';

describe('RepasoPage', () => {
  let component: RepasoPage;
  let fixture: ComponentFixture<RepasoPage>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [RepasoPage],
    }).compileComponents();

    fixture = TestBed.createComponent(RepasoPage);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
