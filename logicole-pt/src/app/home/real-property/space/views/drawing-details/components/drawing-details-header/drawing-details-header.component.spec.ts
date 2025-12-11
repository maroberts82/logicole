import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {DrawingDetailsHeaderComponent} from './drawing-details-header.component';
import {FormsModule} from '@angular/forms';
import {PipesModule} from 'app/pipes/pipes.module';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {DrawingServiceMock} from 'app/home/real-property/services/drawing.service.mock';
import {FacilityApiServiceMock} from 'app/home/real-property/services/facility-api.service.mock';
import {PermissionServiceMock} from 'app/services/permission.service.mock';
import {StateNavigationServiceMock} from 'app/services/state-navigation.service.mock';
import {InstallationSiteServiceMock} from 'app/home/real-property/services/installation-site.service.mock';
import {DrawingService} from 'app/home/real-property/services/drawing.service';
import {FacilityService} from 'app/home/real-property/services/facility.service';
import {FacilityServiceMock} from 'app/home/real-property/services/facility.service.mock';
import {FacilityApiService} from 'app/home/real-property/services/facility-api.service';
import {PermissionService} from 'app/services/permission.service';
import {InstallationSiteApiService} from 'app/home/real-property/services/installation-site-api.service';
import {InstallationSiteService} from 'app/home/real-property/services/installation-site.service';
import {FloorService} from 'app/home/real-property/services/floor.service';
import {FloorServiceMock} from 'app/home/real-property/services/floor.service.mock';
import {NotificationServiceMock} from 'app/services/core/notification.service.mock';
import {SpaceApiServiceMock} from '../../../../../services/space-api.service.mock';
import {SpaceApiService} from '../../../../../services/space-api.service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CommonComponentsModule} from '@lc-common-components';
import {HttpClientModule} from '@angular/common/http';
import {ServicesModule} from '../../../../../../../services/services.module';
import {FloorPlanApiService} from '../../../../../../../services/floor-plan-api.service';
import {FloorPlanApiServiceMock} from '../../../../../../../services/floor-plan-api.service.mock';

describe('DrawingDetailsHeaderComponent', () => {
  let component: DrawingDetailsHeaderComponent;
  let fixture: ComponentFixture<DrawingDetailsHeaderComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        HttpClientModule,
        PipesModule.forRoot(),
        CommonComponentsModule.forRoot(),
        ServicesModule.forRoot()
      ],
      declarations: [DrawingDetailsHeaderComponent],
      providers: [
        LoggerService,
        {provide: DrawingService, useClass: DrawingServiceMock},
        {provide: FloorPlanApiService, useClass: FloorPlanApiServiceMock},
        {provide: FloorService, useClass: FloorServiceMock},
        {provide: FacilityService, useClass: FacilityServiceMock},
        {provide: FacilityApiService, useClass: FacilityApiServiceMock},
        {provide: SpaceApiService, useClass: SpaceApiServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: InstallationSiteApiService, useClass: InstallationSiteServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: InstallationSiteService, useClass: InstallationSiteServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(DrawingDetailsHeaderComponent);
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
