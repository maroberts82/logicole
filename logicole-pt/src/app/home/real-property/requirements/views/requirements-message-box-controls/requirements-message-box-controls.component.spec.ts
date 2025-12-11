import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {RequirementsMessageBoxControlsComponent} from './requirements-message-box-controls.component';
import {FormsModule} from '@angular/forms';
import {CommonComponentsModule} from '@lc-common-components';
import {LoggerService} from '@lc-logger-service';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {FacilityService} from '../../../services/facility.service';
import {FacilityServiceMock} from '../../../services/facility.service.mock';
import {FacilityApiService} from '../../../services/facility-api.service';
import {FacilityApiServiceMock} from '../../../services/facility-api.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {RequirementsService} from '../../../services/requirements.service';
import {RequirementServiceMock} from '../../../services/requirements.service.mock';
import {InstallationSiteService} from '../../../services/installation-site.service';
import {InstallationSiteServiceMock} from '../../../services/installation-site.service.mock';
import {InstallationSiteApiService} from '../../../services/installation-site-api.service';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {LocationHierarchyService} from '../../../services/location-hierarchy.service';
import {LocationHierarchyServiceMock} from '../../../services/location-hierarchy.service.mock';

describe('RequirementsMessageBoxControlsComponent', () => {
  let component: RequirementsMessageBoxControlsComponent;
  let fixture: ComponentFixture<RequirementsMessageBoxControlsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        CommonComponentsModule.forRoot()
      ],
      declarations: [RequirementsMessageBoxControlsComponent],
      providers: [
        LoggerService,
        SidePanelService,
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: FacilityService, useClass: FacilityServiceMock},
        {provide: FacilityApiService, useClass: FacilityApiServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: RequirementsService, useClass: RequirementServiceMock},
        {provide: InstallationSiteService, useClass: InstallationSiteServiceMock},
        {provide: InstallationSiteApiService, useClass: InstallationSiteServiceMock},
        {provide: LocationHierarchyService, useClass: LocationHierarchyServiceMock},
      ],
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(RequirementsMessageBoxControlsComponent);
    loggerService = TestBed.inject(LoggerService);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  afterEach(() => {
    loggerService = null;
    component = null;
    fixture = null;
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      runA11yTests(fixture.nativeElement, loggerService);
    }));
  });
});
