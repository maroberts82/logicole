import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {FormsModule} from '@angular/forms';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {LcElementCheckerDirective} from '../../../../../../directives/lc-element-checker.directive';
import {SpaceBulkUpdateService} from '../../../../services/space-bulk-update.service';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {FacilityRoomsComponent} from './facility-rooms.component';
import {SpaceServiceMock} from '../../../../services/space.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {SpaceBulkUpdateServiceMock} from '../../../../services/space-bulk-update.service.mock';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {FacilityService} from '../../../../services/facility.service';
import {FacilityServiceMock} from '../../../../services/facility.service.mock';
import {SpaceService} from '../../../../services/space.service';
import {SpaceApiService} from '../../../../services/space-api.service';
import {UtilService} from '../../../../../../services/util.service';
import {SpaceApiServiceMock} from '../../../../services/space-api.service.mock';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';
import {Facility} from '../../../../models/facility.model';

describe('FacilityRoomsComponent', () => {
  let component: FacilityRoomsComponent;
  let fixture: ComponentFixture<FacilityRoomsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        BrowserAnimationsModule,
        PipesModule.forRoot(),
        CommonComponentsModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [
        FacilityRoomsComponent,
        LcElementCheckerDirective
      ],
      providers: [
        LoggerService,
        {provide: FacilityService, useClass: FacilityServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: SpaceApiService, useClass: SpaceApiServiceMock},
        {provide: SpaceBulkUpdateService, useClass: SpaceBulkUpdateServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: SpaceService, useClass: SpaceServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FacilityRoomsComponent);
    component = fixture.componentInstance;
    component.facility = new Facility();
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
