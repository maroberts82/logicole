import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {ManufacturerRequestManagementComponent} from './manufacturer-request-management.component';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {ClassificationRequestService} from '../../services/classification-request.service';
import {FormsModule} from '@angular/forms';
import {NO_ERRORS_SCHEMA} from '@angular/core';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {ManufacturerRequestDetailsComponent} from '../../components/manufacturer-request-details/manufacturer-request-details.component';
import {ClassificationRequestApiService} from '../../services/classification-request-api.service';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {ClassificationRequestApiServiceMock} from '../../services/classification-request-api.service.mock';
import {LcEmailInputComponent, LcMessageBoxComponent, LcTextInputComponent} from '@lc-common-components';
import {LcSwitchComponent} from '../../../../../common-components/lc-switch/lc-switch.component';
import {UtilService} from '../../../../../services/util.service';
import {CurrencyPipe, DatePipe} from '@angular/common';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {LoginService, NotificationService} from '@lc-services/*';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {ModalModule} from 'ngx-bootstrap/modal';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {LoginServiceMock} from '../../../../../services/core/login.service.mock';
import {UtilServiceMock} from '../../../../../services/util.service.mock';

describe('ManufacturerRequestManagementComponent', () => {
  let component: ManufacturerRequestManagementComponent;
  let fixture: ComponentFixture<ManufacturerRequestManagementComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot(),
        ModalModule.forRoot()
      ],
      declarations: [
        ManufacturerRequestManagementComponent,
        ManufacturerRequestDetailsComponent,
        LcTextInputComponent,
        LcSwitchComponent,
        LcMessageBoxComponent,
        LcEmailInputComponent
      ],
      schemas: [NO_ERRORS_SCHEMA],
      providers: [
        ClassificationRequestService, LoggerService, CurrencyPipe, DatePipe,
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: ClassificationRequestApiService, useClass: ClassificationRequestApiServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ManufacturerRequestManagementComponent);
    component = fixture.componentInstance;
    component.classificationRequestService.selectedManufacturerRequest.manufacturerName = 'Name';
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      const options: any = {rules: {'label': {enabled: false}}};

      a11yTests(fixture.nativeElement, options)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });
});
