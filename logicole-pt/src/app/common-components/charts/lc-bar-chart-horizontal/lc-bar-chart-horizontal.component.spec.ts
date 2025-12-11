import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LcBarChartHorizontalComponent} from './lc-bar-chart-horizontal.component';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';

describe('LcBarChartHorizontalComponent', () => {
  let component: LcBarChartHorizontalComponent;
  let fixture: ComponentFixture<LcBarChartHorizontalComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ LcBarChartHorizontalComponent ],
      imports: [BrowserAnimationsModule],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcBarChartHorizontalComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
