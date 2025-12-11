import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {RequirementsHeaderComponent} from './requirements-header.component';
import {LoggerService} from '@lc-logger-service';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';
import {CommonComponentsModule} from '@lc-common-components';
import {RealPropertyLookupService} from '../../../services/real-property-lookup.service';
import {RealPropertyLookupServiceMock} from '../../../services/real-property-lookup.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {Requirement} from '../../models/requirement.model';
import {FacilitySummary} from '../../../models/facility-summary.model';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {NotificationService} from '../../../../../services/core';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {LocationHierarchyService} from '../../../services/location-hierarchy.service';
import {LocationHierarchyServiceMock} from '../../../services/location-hierarchy.service.mock';

describe('RequirementsHeaderComponent', () => {
  let component: RequirementsHeaderComponent;
  let fixture: ComponentFixture<RequirementsHeaderComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        ReactiveFormsModule,
        PipesModule.forRoot(),
        CommonComponentsModule.forRoot(),
      ],
      declarations: [
        RequirementsHeaderComponent,
      ],
      providers: [
        {provide: RealPropertyLookupService, useClass: RealPropertyLookupServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: LocationHierarchyService, useClass: LocationHierarchyServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
      ],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(RequirementsHeaderComponent);
    loggerService = TestBed.inject(LoggerService);
    component = fixture.componentInstance;
    component.requirement = new Requirement({title: 'XYZ'} as any);
    component.facilitySummary = new FacilitySummary({primaryUnitOfMeasureValue: 123, primaryUnitOfMeasurEuomCode: 'XYZ'} as any);
    fixture.detectChanges();
  });

  afterEach(() => {
    loggerService = null;
    component = null;
    fixture = null;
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
