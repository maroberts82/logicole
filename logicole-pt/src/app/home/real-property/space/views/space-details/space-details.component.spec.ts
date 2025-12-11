import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {SpaceDetailsComponent} from './space-details.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {WindowService} from '../../../../../services/window.service';
import {WindowServiceMock} from '../../../../../services/window.service.mock';
import {LcElementCheckerDirective} from '../../../../../directives/lc-element-checker.directive';
import {FormsModule} from '@angular/forms';
import {SpaceService} from '../../../services/space.service';
import {SpaceApiServiceMock} from '../../../services/space-api.service.mock';
import {SpaceServiceMock} from '../../../services/space.service.mock';
import {SpaceApiService} from '../../../services/space-api.service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {FacilityServiceMock} from '../../../services/facility.service.mock';
import {FacilityApiServiceMock} from '../../../services/facility-api.service.mock';
import {FacilityService} from '../../../services/facility.service';
import {FacilityApiService} from '../../../services/facility-api.service';
import {InstallationSiteServiceMock} from '../../../services/installation-site.service.mock';
import {InstallationSiteApiService} from '../../../services/installation-site-api.service';
import {InstallationSiteService} from '../../../services/installation-site.service';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {SpaceLookupService} from '../../../services/space-lookup.service';
import {SpaceLookupApiService} from '../../../services/space-lookup-api.service';
import {SpaceLookupApiServiceMock} from '../../../services/space-lookup-api.service.mock';
import {CommonComponentsModule} from '@lc-common-components';
import {Transition} from '@uirouter/core';

describe('SpaceDetailsComponent', () => {
  let component: SpaceDetailsComponent;
  let fixture: ComponentFixture<SpaceDetailsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        FormsModule,
        PipesModule.forRoot()
      ],
      declarations: [
        SpaceDetailsComponent,
        LcElementCheckerDirective
      ],
      providers: [
        LoggerService,
        SpaceLookupService,
        {provide: WindowService, useClass: WindowServiceMock},
        {provide: InstallationSiteApiService, useClass: InstallationSiteServiceMock},
        {provide: InstallationSiteService, useClass: InstallationSiteServiceMock},
        {provide: FacilityApiService, useClass: FacilityApiServiceMock},
        {provide: FacilityService, useClass: FacilityServiceMock},
        {provide: SpaceApiService, useClass: SpaceApiServiceMock},
        {provide: SpaceService, useClass: SpaceServiceMock},
        {provide: SpaceLookupApiService, useClass: SpaceLookupApiServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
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

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SpaceDetailsComponent);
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
