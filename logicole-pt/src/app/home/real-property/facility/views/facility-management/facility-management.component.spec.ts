import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {FacilityManagementComponent} from './facility-management.component';
import {LoggerService} from '@lc-logger-service';
import {NavigationTestModule} from '@lc-test-modules';
import {LcButtonComponent, LcDataWrapperComponent, LcLoadingIconComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {FacilityManagementFilterPipe} from './pipes/facility-management-filter.pipe';
import {NotificationService} from '@lc-services/*';
import {FacilityService} from '../../../services/facility.service';
import {FacilityApiService} from '../../../services/facility-api.service';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LcElementCheckerDirective} from '../../../../../directives/lc-element-checker.directive';
import {FacilityApiServiceMock} from '../../../services/facility-api.service.mock';
import {of} from 'rxjs';
import {InstallationSiteService} from '../../../services/installation-site.service';
import {InstallationSiteApiService} from '../../../services/installation-site-api.service';
import {InstallationSiteServiceMock} from '../../../services/installation-site.service.mock';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {FacilityServiceMock} from '../../../services/facility.service.mock';
import {RealPropertyLookupService} from '../../../services/real-property-lookup.service';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {COBieApiService} from '../../../services/cobie-api.service';
import {COBieApiServiceMock} from '../../../services/cobie-api.service.mock';
import {FacilityBulkUpdateService} from '../../../services/facility-bulk-update.service';
import {FacilityBulkUpdateServiceMock} from '../../../services/facility-bulk-update.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {RealPropertyLookupServiceMock} from '../../../services/real-property-lookup.service.mock';

describe('FacilityManagementComponent', () => {
  let component: FacilityManagementComponent;
  let fixture: ComponentFixture<FacilityManagementComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        NavigationTestModule.forRoot(),
        PipesModule.forRoot(),
      ],
      declarations: [
        FacilityManagementComponent,
        FacilityManagementFilterPipe,
        LcElementCheckerDirective,
        LcButtonComponent,
        LcDataWrapperComponent,
        LcLoadingIconComponent,
      ],
      providers: [
        LoggerService,
        {provide: COBieApiService, useClass: COBieApiServiceMock},
        {provide: FacilityApiService, useClass: FacilityApiServiceMock},
        {provide: FacilityBulkUpdateService, useClass: FacilityBulkUpdateServiceMock},
        {provide: FacilityService, useClass: FacilityServiceMock},
        {provide: InstallationSiteApiService, useClass: InstallationSiteServiceMock},
        {provide: InstallationSiteService, useClass: InstallationSiteServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: RealPropertyLookupService, useClass: RealPropertyLookupServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
    const installationSiteService = TestBed.inject(InstallationSiteApiService);
    spyOn(installationSiteService, 'getAllSites').and.returnValue(of([]));
    const facilityApiService = TestBed.inject(FacilityApiService);
    spyOn(facilityApiService, 'getFacilitiesBySiteUid').and.returnValue(of([]));
  }), 15000);

  beforeEach(() => {
    fixture = TestBed.createComponent(FacilityManagementComponent);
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
