import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {FacilityFloorsComponent} from './facility-floors.component';
import {FacilityFloorsViewFloorplansComponent} from './facility-floors-view-floorplans/facility-floors-view-floorplans.component';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {SpaceApiService} from '../../../services/space-api.service';
import {SpaceApiServiceMock} from '../../../services/space-api.service.mock';
import {FacilityFloorsDetailsTableComponent} from './facility-floors-details-table/facility-floors-details-table.component';
import {FacilityService} from '../../../services/facility.service';
import {FacilityServiceMock} from '../../../services/facility.service.mock';
import {FloorService} from '../../../services/floor.service';
import {FloorServiceMock} from '../../../services/floor.service.mock';
import {LcElementCheckerDirective} from '../../../../../directives/lc-element-checker.directive';
import {ModalModule} from 'ngx-bootstrap/modal';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {LcDataWrapperComponent} from '@lc-common-components';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {StringArrayCaseInsensitiveSortPipe} from '../../../../../pipes/string-array-case-insensitive-sort.pipe';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {NotificationService} from '../../../../../services/core';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {Facility} from '../../../models/facility.model';

describe('FacilityFloorsComponent', () => {
  let component: FacilityFloorsComponent;
  let fixture: ComponentFixture<FacilityFloorsComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        BrowserAnimationsModule,
        FormsModule,
        ModalModule.forRoot(),
        NgxBootstrapModule.forRoot(),
        PipesModule
      ],
      declarations: [
        LcDataWrapperComponent,
        LcElementCheckerDirective,
        FacilityFloorsComponent,
        FacilityFloorsDetailsTableComponent,
        FacilityFloorsViewFloorplansComponent
      ],
      providers: [
        LoggerService,
        StringArrayCaseInsensitiveSortPipe,
        {provide: FacilityService, useClass: FacilityServiceMock},
        {provide: FloorService, useClass: FloorServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: SpaceApiService, useClass: SpaceApiServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FacilityFloorsComponent);
    component = fixture.componentInstance;
    component.facility = new Facility();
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
