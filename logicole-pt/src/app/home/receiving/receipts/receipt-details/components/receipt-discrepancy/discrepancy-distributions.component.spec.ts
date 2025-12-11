import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DiscrepancyDistributionsComponent } from './discrepancy-distributions.component';

describe('DiscrepancyDistributionsComponent', () => {
  let component: DiscrepancyDistributionsComponent;
  let fixture: ComponentFixture<DiscrepancyDistributionsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ DiscrepancyDistributionsComponent ]
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(DiscrepancyDistributionsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
