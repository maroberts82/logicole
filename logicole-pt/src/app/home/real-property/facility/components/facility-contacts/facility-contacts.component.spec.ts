import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {FacilityContactsComponent} from './facility-contacts.component';
import {LoggerService} from '@lc-logger-service';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {NotificationService} from '../../../../../services/core';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {FacilityService} from '../../../services/facility.service';
import {FacilityServiceMock} from '../../../services/facility.service.mock';
import {FacilityApiService} from '../../../services/facility-api.service';
import {FacilityApiServiceMock} from '../../../services/facility-api.service.mock';
import {RealPropertyLookupService} from '../../../services/real-property-lookup.service';
import {RealPropertyLookupServiceMock} from '../../../services/real-property-lookup.service.mock';
import {Facility} from '../../../models/facility.model';

describe('FacilityContactsComponent', () => {
  let component: FacilityContactsComponent;
  let fixture: ComponentFixture<FacilityContactsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        PipesModule.forRoot(),
        CommonComponentsModule.forRoot(),
        FormsModule
      ],
      declarations: [ FacilityContactsComponent ],
      providers: [
        LoggerService,
        {provide: FacilityService, useClass: FacilityServiceMock},
        {provide: FacilityApiService, useClass: FacilityApiServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: RealPropertyLookupService, useClass: RealPropertyLookupServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FacilityContactsComponent);
    loggerService = TestBed.inject(LoggerService);
    component = fixture.componentInstance;
    component.facility = new Facility();
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      runA11yTests(fixture.nativeElement, loggerService);
    }));
  });
});
