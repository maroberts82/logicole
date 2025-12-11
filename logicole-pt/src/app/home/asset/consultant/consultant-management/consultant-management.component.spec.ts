import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {ConsultantManagementComponent} from './consultant-management.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../pipes/pipes.module';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {CurrencyPipe, DatePipe} from '@angular/common';
import {InterceptorService} from '../../../../services/interceptor.service';
import {StorageService} from '../../../../services/storage.service';
import {AuthenticationService, NotificationService, StateNavigationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {PermissionService} from '../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';
import {SearchUtilityService} from '../../../../services/search-utility.service';
import {SearchUtilityServiceMock} from '../../../../services/search-utility.service.mock';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {StateService, Transition, UIRouter} from '@uirouter/core';
import {UtilService} from '../../../../services/util.service';
import {UtilServiceMock} from '../../../../services/util.service.mock';
import {WindowService} from '../../../../services/window.service';
import {WindowServiceMock} from '../../../../services/window.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {ConsultantService} from '../services/consultant.service';
import {ConsultantApiService} from '../services/consultant-api.service';
import {ConsultantApiServiceMock} from '../services/consultant-api.service.mock';
import {ConsultantServiceMock} from '../services/consultant.service.mock';
import {ConsultantPaginationService} from '../services/consultant-pagination.service';
import {SidePanelService} from '../../../../services/side-panel.service';
import {Consultant} from '../models/consultant.model';
import {LoaderService} from '../../../../services/loader.service';
import {AuthenticationServiceMock} from '../../../../services/core/authentication.service.mock';

describe('ConsultantManagementComponent', () => {
  let component: ConsultantManagementComponent;
  let fixture: ComponentFixture<ConsultantManagementComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        BrowserAnimationsModule,
        FormsModule,
        PipesModule.forRoot()
      ],
      declarations: [
        ConsultantManagementComponent
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        ConsultantPaginationService,
        CurrencyPipe,
        DatePipe,
        InterceptorService,
        LoaderService,
        LoggerService,
        SidePanelService,
        StorageService,
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: ConsultantApiService, useClass: ConsultantApiServiceMock},
        {provide: ConsultantService, useClass: ConsultantServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: SearchUtilityService, useClass: SearchUtilityServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: StateService, useClass: class { public mockStateService = new StateService(new UIRouter()); }},
        {provide: Transition, useValue: {params: function () {}}},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: WindowService, useClass: WindowServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ConsultantManagementComponent);
    component = fixture.componentInstance;
    /*component.consultantService.displayedConsultantSearchResults = new Array<Consultant>();
    component.consultantService.displayedConsultantSearchResults[0].id = '123';
    component.consultantService.displayedConsultantSearchResults.length = 1;*/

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
