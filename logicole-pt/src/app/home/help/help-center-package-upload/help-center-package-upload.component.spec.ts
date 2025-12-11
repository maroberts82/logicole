import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import { HelpCenterPackageUploadComponent } from './help-center-package-upload.component';
import {LoggerService} from '@lc-logger-service';
import {HelpCenterService} from '../help-center/help-center.service';
import {HelpCenterServiceMock} from '../help-center/help-center.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {runA11yTests} from '../../../spec-helper/a11y-tests.spec';
import {HelpBuilderService} from '../help-builder/help-builder.service';
import {HelpBuilderServiceMock} from '../help-builder/help-builder.service.mock';

describe('HelpCenterPackageUploadComponent', () => {
  let component: HelpCenterPackageUploadComponent;
  let fixture: ComponentFixture<HelpCenterPackageUploadComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ HelpCenterPackageUploadComponent ],
      providers: [
        LoggerService,
        {provide: HelpBuilderService, useClass: HelpBuilderServiceMock},
        {provide: HelpCenterService, useClass: HelpCenterServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(HelpCenterPackageUploadComponent);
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
