import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LcFileUploadComponent} from './lc-file-upload.component';
import {AuthenticationService, LoggerService, LoginService, NotificationService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {FileManagerServiceMock} from '../../../services/file-manager.service.mock';
import {FileManagerService} from '../../../services/file-manager.service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {NgFileDropDirective, NgFileSelectDirective} from 'ngx-uploader';
import {AuthenticationServiceMock} from '../../../services/core/authentication.service.mock';
import {NotificationServiceMock} from '../../../services/core/notification.service.mock';
import {LoginServiceMock} from '../../../services/core/login.service.mock';

describe('LcFileUploadComponent', () => {
  let component: LcFileUploadComponent;
  let fixture: ComponentFixture<LcFileUploadComponent>;
  let loggerService: LoggerService;
  let originalTimeout;

  beforeEach(function() {
    originalTimeout = jasmine.DEFAULT_TIMEOUT_INTERVAL;
    jasmine.DEFAULT_TIMEOUT_INTERVAL = 100000;
  });

  afterEach(function() {
    jasmine.DEFAULT_TIMEOUT_INTERVAL = originalTimeout;
  });

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [],
      declarations: [NgFileDropDirective, NgFileSelectDirective, LcFileUploadComponent],
      providers: [
        LoggerService,
        {provide: FileManagerService, useClass: FileManagerServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: LoginService, useClass: LoginServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcFileUploadComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      a11yTests(fixture.nativeElement)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });
});
