import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {ViewReportComponent} from './view-report.component';
import {LoggerService} from '@lc-logger-service';
import {NO_ERRORS_SCHEMA} from '@angular/core';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../services/state-navigation.service.mock';
import {DomSanitizer} from '@angular/platform-browser';
import {ReportService} from '../services/report.service';
import {ReportServiceMock} from '../services/report.service.mock';

describe('ViewReportComponent', () => {
  let component: ViewReportComponent;
  let fixture: ComponentFixture<ViewReportComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ViewReportComponent],
      providers: [
        LoggerService,
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: DomSanitizer},
        {provide: ReportService, useClass: ReportServiceMock},
      ],
      schemas: [NO_ERRORS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ViewReportComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
