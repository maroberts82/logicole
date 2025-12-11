import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {HelpCenterImportExportComponent} from './help-center-import-export.component';
import {LoggerService} from '@lc-logger-service';
import {HelpCenterImportExportService} from './help-center-import-export.service';
import {HelpCenterImportExportServiceMock} from './help-center-import-export.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../services/core/notification.service.mock';
import {HelpCenterService} from '../help-center/help-center.service';
import {HelpCenterServiceMock} from '../help-center/help-center.service.mock';
import {runA11yTests} from '../../../spec-helper/a11y-tests.spec';

describe('HelpCenterImportExportComponent', () => {
  let component: HelpCenterImportExportComponent;
  let fixture: ComponentFixture<HelpCenterImportExportComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [HelpCenterImportExportComponent],
      providers: [
        LoggerService,
        {provide: HelpCenterService, useClass: HelpCenterServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: HelpCenterImportExportService, useClass: HelpCenterImportExportServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(HelpCenterImportExportComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      runA11yTests(fixture.nativeElement, loggerService);
    }));
  });

});
