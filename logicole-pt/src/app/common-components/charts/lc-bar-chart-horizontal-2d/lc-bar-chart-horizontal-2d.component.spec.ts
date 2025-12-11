import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LcBarChartHorizontal2dComponent} from './lc-bar-chart-horizontal-2d.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';

describe('LcBarChartHorizontal2dComponent', () => {
  let component: LcBarChartHorizontal2dComponent;
  let fixture: ComponentFixture<LcBarChartHorizontal2dComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ LcBarChartHorizontal2dComponent ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcBarChartHorizontal2dComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
