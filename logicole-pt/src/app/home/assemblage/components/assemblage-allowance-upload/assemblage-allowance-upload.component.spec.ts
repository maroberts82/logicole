import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {AssemblageAllowanceUploadComponent} from './assemblage-allowance-upload.component';
import {LoggerService} from '@lc-logger-service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {AssemblageApiService} from '../../services/assemblage-api.service';
import {AssemblageApiServiceMock} from '../../services/assemblage-api.service.mock';
import {AssemblageService} from '../../services/assemblage.service';
import {AssemblageServiceMock} from '../../services/assemblage.service.mock';
import {AuthenticationService, NotificationService, StateNavigationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {AllowanceUploadApiService} from '../../services/allowance-upload-api.service';
import {AllowanceUploadService} from '../../services/allowance-upload.service';
import {UtilService} from '../../../../services/util.service';
import {UtilServiceMock} from '../../../../services/util.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {AllowanceUploadServiceMock} from '../../services/allowance-upload.service.mock';
import {AllowanceUploadApiServiceMock} from '../../services/allowance-upload-api.service.mock';
import {CommonComponentsModule} from '@lc-common-components';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {AuthenticationServiceMock} from '../../../../services/core/authentication.service.mock';
import {HttpClientTestingModule} from '@angular/common/http/testing';
import {LoaderService} from '../../../../services/loader.service';

describe('AssemblageAllowanceUploadComponent', () => {
  let component: AssemblageAllowanceUploadComponent;
  let fixture: ComponentFixture<AssemblageAllowanceUploadComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [BrowserAnimationsModule, CommonComponentsModule, HttpClientTestingModule],
      declarations: [AssemblageAllowanceUploadComponent],
      providers: [
        LoaderService, LoggerService,
        {provide: AllowanceUploadApiService, useClass: AllowanceUploadApiServiceMock},
        {provide: AllowanceUploadService, useClass: AllowanceUploadServiceMock},
        {provide: AssemblageApiService, useClass: AssemblageApiServiceMock},
        {provide: AssemblageService, useClass: AssemblageServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AssemblageAllowanceUploadComponent);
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
