import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {LoggerService} from '@lc-logger-service';
import {HelpFileComponent} from './help-file.component';
import {HelpCenterServiceMock} from '../../help-center/help-center.service.mock';
import {HelpCenterService} from '../../help-center/help-center.service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {runA11yTests} from '../../../../spec-helper/a11y-tests.spec';
import {FileManagerService} from '../../../../services/file-manager.service';
import {NotificationService} from '@lc-services/*';
import {FileManagerServiceMock} from '../../../../services/file-manager.service.mock';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {HelpBuilderService} from '../help-builder.service';
import {HelpBuilderServiceMock} from '../help-builder.service.mock';

describe('HelpFileComponent', () => {
  let component: HelpFileComponent;
  let fixture: ComponentFixture<HelpFileComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [HelpFileComponent],
      providers: [
        LoggerService,
        {provide: FileManagerService, useClass: FileManagerServiceMock},
        {provide: HelpBuilderService, useClass: HelpBuilderServiceMock},
        {provide: HelpCenterService, useClass: HelpCenterServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]

    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(HelpFileComponent);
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
