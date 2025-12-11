import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {ServiceRequestSearchComponent} from './service-request-search.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {Transition} from '@uirouter/core';
import {ServiceRequestService} from '../../services/service-request.service';
import {ServiceRequestServiceMock} from '../../services/service-request.service.mock';
import {PipesModule} from '../../../../pipes/pipes.module';
import {DirectivesModule} from '../../../../directives/directives.module';
import {SidePanelService} from '../../../../services/side-panel.service';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';
import {PermissionService} from '../../../../services/permission.service';
import {SearchUtilityService} from '../../../../services/search-utility.service';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {UtilServiceMock} from '../../../../services/util.service.mock';
import {SearchUtilityServiceMock} from '../../../../services/search-utility.service.mock';
import {UtilService} from '../../../../services/util.service';
import {HttpTestModule} from '@lc-test-modules';

describe('ServiceRequestSearchComponent', () => {
  let component: ServiceRequestSearchComponent;
  let fixture: ComponentFixture<ServiceRequestSearchComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        PipesModule.forRoot(),
        FormsModule,
        BrowserAnimationsModule,
        DirectivesModule,
        HttpTestModule.forRoot()
      ],
      declarations: [ServiceRequestSearchComponent],
      providers: [
        LoggerService,
        SidePanelService,
        {provide: ServiceRequestService, useClass: ServiceRequestServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: SearchUtilityService, useClass: SearchUtilityServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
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
    fixture = TestBed.createComponent(ServiceRequestSearchComponent);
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
