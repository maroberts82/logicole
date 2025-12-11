import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LcBarChartVerticalComponent} from './lc-bar-chart-vertical.component';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';

describe('LcBarChartVerticalComponent', () => {
  let component: LcBarChartVerticalComponent;
  let fixture: ComponentFixture<LcBarChartVerticalComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ LcBarChartVerticalComponent ],
      imports: [BrowserAnimationsModule],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcBarChartVerticalComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
