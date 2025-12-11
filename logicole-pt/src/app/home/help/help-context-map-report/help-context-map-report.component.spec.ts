import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {HelpContextMapReportComponent} from './help-context-map-report.component';
import {LoggerService} from '@lc-logger-service';
import {HelpCenterService} from '../help-center/help-center.service';
import {HelpCenterServiceMock} from '../help-center/help-center.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {runA11yTests} from '../../../spec-helper/a11y-tests.spec';
import {HelpBuilderServiceMock} from '../help-builder/help-builder.service.mock';
import {HelpBuilderService} from '../help-builder/help-builder.service';

describe('HelpContextMapReportComponent', () => {
  let component: HelpContextMapReportComponent;
  let fixture: ComponentFixture<HelpContextMapReportComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [HelpContextMapReportComponent],
      providers: [
        LoggerService,
        {provide: HelpBuilderService, useClass: HelpBuilderServiceMock},
        {provide: HelpCenterService, useClass: HelpCenterServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);

  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(HelpContextMapReportComponent);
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
