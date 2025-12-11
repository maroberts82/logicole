import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {ServiceRequestDetailsContentComponent} from './service-request-details-content.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {PipesModule} from '../../../../pipes/pipes.module';
import {FormsModule} from '@angular/forms';
import {ServiceRequestService} from '../../services/service-request.service';
import {ServiceRequestServiceMock} from '../../services/service-request.service.mock';
import {LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {LoginServiceMock} from '../../../../services/core/login.service.mock';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {PermissionService} from '../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';
import {UtilService} from '../../../../services/util.service';
import {UtilServiceMock} from '../../../../services/util.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {HttpTestModule} from '@lc-test-modules';
import {ServiceRequest} from '../../../../models/service-request.model';

describe('ServiceRequestDetailsContentComponent', () => {
  let component: ServiceRequestDetailsContentComponent;
  let fixture: ComponentFixture<ServiceRequestDetailsContentComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        PipesModule.forRoot(),
        BrowserAnimationsModule,
        FormsModule,
        HttpTestModule.forRoot()
      ],
      declarations: [ServiceRequestDetailsContentComponent],
      providers: [
        LoggerService,
        {provide: ServiceRequestService, useClass: ServiceRequestServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ServiceRequestDetailsContentComponent);
    component = fixture.componentInstance;
    component.serviceRequest = new ServiceRequest();
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have no a11y violations', waitForAsync(() => {
    a11yTests(fixture.nativeElement)
      .then((results) => {
        expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
      })
      .catch((error) => {
        logger.error(`${error}`);
      });
  }));
});
