import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {RequestComponent} from './request.component';
import {LcButtonComponent, LcDataWrapperComponent, LcReadonlyLabelValueComponent, LcRightSidePanelComponent, LcTextAreaInputComponent, LcTextInputComponent} from '@lc-common-components';
import {NO_ERRORS_SCHEMA} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {ToastrModule} from 'ngx-toastr';
import {LoggerService, LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {RequestContentComponent} from '../../components/request-content/request-content.component';
import {RequestService} from '../../services/request.service';
import {UtilService} from '../../../../../services/util.service';
import {RequestApiService} from '../../services/request-api.service';
import {OrganizationApiService} from '../../../../organization/services/organization-api.service';
import {EquipmentRecordService} from '../../../equipment-records/services/equipment-record.service';
import {CurrentUserProfile} from '../../../../../models/current-user-profile.model';
import {OrganizationApiServiceMock} from '../../../../organization/services/organization-api.service.mock';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {of} from 'rxjs';
import {FileManagerService} from '../../../../../services/file-manager.service';
import {FileManagerServiceMock} from '../../../../../services/file-manager.service.mock';
import {RequestServiceMock} from '../../services/request.service.mock';
import {RequestApiServiceMock} from '../../services/request-api.service.mock';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {LoginServiceMock} from '../../../../../services/core/login.service.mock';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {CurrencyPipe} from '@angular/common';
import {Transition} from '@uirouter/core';
import {UtilServiceMock} from '../../../../../services/util.service.mock';

describe('RequestComponent', () => {
  let component: RequestComponent;
  let fixture: ComponentFixture<RequestComponent>;
  let logger: LoggerService;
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
      imports: [
        FormsModule,
        ToastrModule.forRoot(),
        PipesModule.forRoot()
      ],
      declarations: [
        RequestComponent,
        RequestContentComponent,
        LcRightSidePanelComponent,
        LcTextInputComponent,
        LcTextAreaInputComponent,
        LcButtonComponent,
        LcReadonlyLabelValueComponent,
        LcDataWrapperComponent
      ],
      providers: [
        EquipmentRecordService, LoggerService, SidePanelService,
        CurrencyPipe,
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: RequestService, useClass: RequestServiceMock},
        {provide: RequestApiService, useClass: RequestApiServiceMock},
        {provide: OrganizationApiService, useClass: OrganizationApiServiceMock},
        {provide: FileManagerService, useClass: FileManagerServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {
          provide: Transition, useValue: {
            params: function () {
            }
          }
        },
      ],
      schemas: [NO_ERRORS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);

    const currentUser = new CurrentUserProfile();
    const loginService = TestBed.inject(LoginService);
    loginService.setCurrentUser(currentUser);

    const requestService: RequestService = TestBed.inject(RequestService);
    requestService.startNewEquipmentRequest();
    const requestApiService = TestBed.inject(RequestApiService);
    spyOn(requestApiService, 'getEquipmentRequestTypes').and.returnValue(of([]));
    spyOn(requestApiService, 'getEquipmentRequestReasons').and.returnValue(of([]));
    spyOn(requestApiService, 'getCriticalCodes').and.returnValue(of([{
      criticalCodes: []
    }]));
    spyOn(requestApiService, 'getNerCustomers').and.returnValue(of([]));
    spyOn(requestApiService, 'getMountingTypes').and.returnValue(of([]));
    spyOn(requestApiService, 'getDevices').and.returnValue(of([]));
    spyOn(requestApiService, 'getManufacturers').and.returnValue(of([]));
    spyOn(requestApiService, 'getEquipmentOptionCategories').and.returnValue(of([]));
    spyOn(requestApiService, 'getTraineeTypes').and.returnValue(of([]));
    spyOn(requestApiService, 'getTrainingLocations').and.returnValue(of());
    spyOn(requestApiService, 'getMaxUploadSize').and.returnValue(of(1000));
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(RequestComponent);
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
