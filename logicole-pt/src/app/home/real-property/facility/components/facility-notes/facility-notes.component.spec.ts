import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-services/*';
import {FacilityNotesComponent} from './facility-notes.component';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {FacilityService} from '../../../services/facility.service';
import {RealPropertyLookupApiService} from '../../../services/real-property-lookup-api.service';
import {RealPropertyLookupApiServiceMock} from '../../../services/real-property-lookup-api.service.mock';
import {FacilityServiceMock} from '../../../services/facility.service.mock';
import {FormsModule} from '@angular/forms';
import {FacilityApiService} from '../../../services/facility-api.service';
import {FacilityApiServiceMock} from '../../../services/facility-api.service.mock';
import {MainNavService} from '../../../../main-nav/main-nav.service';
import {BusinessIntelligenceService} from '../../../../../services/business-intelligence.service';
import {BusinessIntelligenceApiService} from '../../../../../services/business-intelligence-api.service';
import {BusinessIntelligenceApiServiceMock} from '../../../../../services/business-intelligence-api.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';


describe('FacilityNotesComponent', () => {
  let component: FacilityNotesComponent;
  let fixture: ComponentFixture<FacilityNotesComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule
      ],
      declarations: [FacilityNotesComponent],
      providers: [
        BusinessIntelligenceService, LoggerService, MainNavService,
        {provide: BusinessIntelligenceApiService, useClass: BusinessIntelligenceApiServiceMock},
        {provide: FacilityApiService, useClass: FacilityApiServiceMock},
        {provide: FacilityService, useClass: FacilityServiceMock},
        {provide: RealPropertyLookupApiService, useClass: RealPropertyLookupApiServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    });

    logger = TestBed.inject(LoggerService);
  }), 100000);

  beforeEach(() => {
    fixture = TestBed.createComponent(FacilityNotesComponent);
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
          logger.error(`${error}`);
        });
    }));
  });
});
