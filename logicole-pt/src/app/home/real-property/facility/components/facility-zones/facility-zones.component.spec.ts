import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from 'app/services/core/notification.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {ZoneService} from '../../../services/zone.service';
import {FacilityService} from '../../../services/facility.service';
import {FacilityServiceMock} from '../../../services/facility.service.mock';
import {FacilityZonesComponent} from './facility-zones.component';
import {FacilityZonesEditDetailsComponent} from './facility-zones-edit-details/facility-zones-edit-details.component';
import {ZoneServiceMock} from '../../../services/zone.service.mock';
import {Facility} from '../../../models/facility.model';
import {SpaceService} from '../../../services/space.service';
import {SpaceServiceMock} from '../../../services/space.service.mock';
import {StringArrayCaseInsensitiveSortPipe} from '../../../../../pipes/string-array-case-insensitive-sort.pipe';

describe('FacilityZonesComponent', () => {
  let component: FacilityZonesComponent;
  let fixture: ComponentFixture<FacilityZonesComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot()
      ],
      declarations: [
        FacilityZonesComponent,
        FacilityZonesEditDetailsComponent
      ],
      providers: [
        LoggerService, StringArrayCaseInsensitiveSortPipe,
        {provide: FacilityService, useClass: FacilityServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: ZoneService, useClass: ZoneServiceMock},
        {provide: SpaceService, useClass: SpaceServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FacilityZonesComponent);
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
