import { ComponentFixture, TestBed } from '@angular/core/testing';

import { LcPagination2Component } from './lc-pagination2.component';

describe('LcPagination2Component', () => {
  let component: LcPagination2Component;
  let fixture: ComponentFixture<LcPagination2Component>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ LcPagination2Component ]
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(LcPagination2Component);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
