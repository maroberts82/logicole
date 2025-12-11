import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LcButtonComponent, LcDataWrapperComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {DrawingAddRoomsComponent} from './drawing-add-rooms.component';
import {NO_ERRORS_SCHEMA} from '@angular/core';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {SpaceService} from '../../../services/space.service';
import {SpaceServiceMock} from '../../../services/space.service.mock';
import {SpaceApiService} from '../../../services/space-api.service';
import {SpaceApiServiceMock} from '../../../services/space-api.service.mock';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {DrawingService} from '../../../services/drawing.service';
import {DrawingServiceMock} from '../../../services/drawing.service.mock';
import {FacilityApiService} from '../../../services/facility-api.service';
import {FacilityApiServiceMock} from '../../../services/facility-api.service.mock';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {SpaceLookupApiService} from '../../../services/space-lookup-api.service';
import {SpaceLookupApiServiceMock} from '../../../services/space-lookup-api.service.mock';
import {FacilityService} from '../../../services/facility.service';
import {InstallationSiteService} from '../../../services/installation-site.service';
import {InstallationSiteServiceMock} from '../../../services/installation-site.service.mock';
import {InstallationSiteApiService} from '../../../services/installation-site-api.service';
import {HttpClientModule} from '@angular/common/http';
import {RealPropertyLookupApiService} from '../../../services/real-property-lookup-api.service';
import {RealPropertyLookupApiServiceMock} from '../../../services/real-property-lookup-api.service.mock';

describe('DrawingAddRoomsComponent', () => {
  let component: DrawingAddRoomsComponent;
  let fixture: ComponentFixture<DrawingAddRoomsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        HttpClientModule,
        PipesModule.forRoot()
      ],
      declarations: [
        DrawingAddRoomsComponent,
        LcButtonComponent,
        LcDataWrapperComponent
      ],
      schemas: [NO_ERRORS_SCHEMA],
      providers: [
        LoggerService,
        {provide: DrawingService, useClass: DrawingServiceMock},
        {provide: FacilityApiService, useClass: FacilityApiServiceMock},
        {provide: FacilityService, useClass: FacilityApiServiceMock},
        {provide: InstallationSiteApiService, useClass: InstallationSiteServiceMock},
        {provide: InstallationSiteService, useClass: InstallationSiteServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: RealPropertyLookupApiService, useClass: RealPropertyLookupApiServiceMock},
        {provide: SpaceApiService, useClass: SpaceApiServiceMock},
        {provide: SpaceLookupApiService, useClass: SpaceLookupApiServiceMock},
        {provide: SpaceService, useClass: SpaceServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(DrawingAddRoomsComponent);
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
