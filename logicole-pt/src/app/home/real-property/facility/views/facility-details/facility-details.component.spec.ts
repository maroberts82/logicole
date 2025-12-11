import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {FacilityDetailsComponent} from './facility-details.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {NotificationService} from '@lc-services/*';
import {FacilityService} from '../../../services/facility.service';
import {InstallationSiteServiceMock} from '../../../services/installation-site.service.mock';
import {InstallationSiteService} from '../../../services/installation-site.service';
import {FacilityApiServiceMock} from '../../../services/facility-api.service.mock';
import {InstallationSiteApiService} from '../../../services/installation-site-api.service';
import {FacilityApiService} from '../../../services/facility-api.service';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {NavigationTestModule} from '@lc-test-modules';
import {ToastrModule} from 'ngx-toastr';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {FacilityServiceMock} from '../../../services/facility.service.mock';
import {RealPropertyLookupService} from '../../../services/real-property-lookup.service';
import {LcElementCheckerDirective} from '../../../../../directives/lc-element-checker.directive';
import {DatePipe} from '@angular/common';
import {UtilService} from '../../../../../services/util.service';
import {SpaceServiceMock} from '../../../services/space.service.mock';
import {SpaceService} from '../../../services/space.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {Transition} from '@uirouter/core';
import {FloorService} from '../../../services/floor.service';
import {FloorServiceMock} from '../../../services/floor.service.mock';
import {ModalModule} from 'ngx-bootstrap/modal';
import {OrganizationService} from '../../../../organization/services/organization.service';
import {CommonComponentsModule} from '@lc-common-components';
import {InstallationSiteApiServiceMock} from '../../../services/installation-site-api.service.mock';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {RealPropertyLookupServiceMock} from '../../../services/real-property-lookup.service.mock';
import {OrganizationServiceMock} from '../../../../organization/services/organization.service.mock';
import {WindowService} from '../../../../../services/window.service';
import {WindowServiceMock} from '../../../../../services/window.service.mock';

describe('FacilityDetailsComponent', () => {
  let component: FacilityDetailsComponent;
  let fixture: ComponentFixture<FacilityDetailsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        CommonComponentsModule.forRoot(),
        NavigationTestModule.forRoot(),
        ToastrModule.forRoot(),
        ModalModule.forRoot(),
        PipesModule,
      ],
      declarations: [
        FacilityDetailsComponent,
        LcElementCheckerDirective
      ],
      providers: [
        LoggerService,
        DatePipe,
        {provide: FacilityApiService, useClass: FacilityApiServiceMock},
        {provide: FacilityService, useClass: FacilityServiceMock},
        {provide: FloorService, useClass: FloorServiceMock},
        {provide: InstallationSiteApiService, useClass: InstallationSiteApiServiceMock},
        {provide: InstallationSiteService, useClass: InstallationSiteServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: RealPropertyLookupService, useClass: RealPropertyLookupServiceMock},
        {provide: SpaceService, useClass: SpaceServiceMock},
        {provide: WindowService, useClass: WindowServiceMock},
        {
          provide: Transition, useValue: {
            params: function () {
            }
          }
        },
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: OrganizationService, useClass: OrganizationServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }), 100000);

  beforeEach(() => {
    fixture = TestBed.createComponent(FacilityDetailsComponent);
    component = fixture.componentInstance;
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
