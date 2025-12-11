import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {ServiceRequestEquipmentContentComponent} from './service-request-equipment-content.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {PipesModule} from '../../../../pipes/pipes.module';
import {FormsModule} from '@angular/forms';
import {ServiceRequestService} from '../../services/service-request.service';
import {ServiceRequestServiceMock} from '../../services/service-request.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LcDataWrapperHelperService} from '../../../../common-components/lc-data-wrapper/services/lc-data-wrapper-helper.service';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {HttpTestModule} from '@lc-test-modules';
import {ServiceRequest} from '../../../../models/service-request.model';
import {LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {LoginServiceMock} from '../../../../services/core/login.service.mock';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {PermissionService} from '../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';

describe('ServiceRequestEquipmentContentComponent', () => {
  let component: ServiceRequestEquipmentContentComponent;
  let fixture: ComponentFixture<ServiceRequestEquipmentContentComponent>;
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
      declarations: [ServiceRequestEquipmentContentComponent],
      providers: [
        LoggerService,
        LcDataWrapperHelperService,
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: ServiceRequestService, useClass: ServiceRequestServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
      ]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ServiceRequestEquipmentContentComponent);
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
