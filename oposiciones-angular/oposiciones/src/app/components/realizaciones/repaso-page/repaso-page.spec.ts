import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { RepasoPage } from './repaso-page';

describe('RepasoPage', () => {
  let component: RepasoPage;
  let fixture: ComponentFixture<RepasoPage>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [RepasoPage],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    }).compileComponents();

    fixture = TestBed.createComponent(RepasoPage);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
