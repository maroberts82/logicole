import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LcDashboardBadgeComponent} from './lc-dashboard-badge.component';
import {LoggerService} from '@lc-services/*';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';

describe('LcDashboardBadgeComponent', () => {
  let component: LcDashboardBadgeComponent;
  let fixture: ComponentFixture<LcDashboardBadgeComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [LcDashboardBadgeComponent],
      providers: [LoggerService],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcDashboardBadgeComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

});
