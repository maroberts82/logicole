import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {ServiceRequestDetailsComponent} from './service-request-details.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {PipesModule} from '../../../../pipes/pipes.module';
import {FormsModule} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {UtilService} from '../../../../services/util.service';
import {UtilServiceMock} from '../../../../services/util.service.mock';
import {WindowService} from '../../../../services/window.service';
import {WindowServiceMock} from '../../../../services/window.service.mock';
import {Transition} from '@uirouter/core';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {ServiceRequestService} from '../../services/service-request.service';
import {ServiceRequestServiceMock} from '../../services/service-request.service.mock';
import {ServiceRequestAttachmentsContentComponent} from '../../components/service-request-attachments-content/service-request-attachments-content.component';
import {ServiceRequestDetailsContentComponent} from '../../components/service-request-details-content/service-request-details-content.component';
import {ServiceRequestEquipmentContentComponent} from '../../components/service-request-equipment-content/service-request-equipment-content.component';
import {ServiceRequestLocationContentComponent} from '../../components/service-request-location-content/service-request-location-content.component';
import {HttpTestModule} from '@lc-test-modules';
import {LoginServiceMock} from '../../../../services/core/login.service.mock';
import {PermissionService} from '../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';

describe('ServiceRequestDetailsComponent', () => {
  let component: ServiceRequestDetailsComponent;
  let fixture: ComponentFixture<ServiceRequestDetailsComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        PipesModule.forRoot(),
        FormsModule,
        BrowserAnimationsModule,
        HttpTestModule.forRoot()
      ],
      declarations: [
        ServiceRequestDetailsComponent,
        ServiceRequestAttachmentsContentComponent,
        ServiceRequestDetailsContentComponent,
        ServiceRequestEquipmentContentComponent,
        ServiceRequestLocationContentComponent
      ],
      providers: [
        LoggerService,
        {provide: ServiceRequestService, useClass: ServiceRequestServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: WindowService, useClass: WindowServiceMock},
        {
          provide: Transition, useValue: {
            params: function () {
            }
          }
        }
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ServiceRequestDetailsComponent);
    component = fixture.componentInstance;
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
