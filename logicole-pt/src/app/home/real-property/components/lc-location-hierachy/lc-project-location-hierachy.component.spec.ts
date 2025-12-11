import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LoggerService} from '@lc-logger-service';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';
import {PipesModule} from '../../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {LocationHierarchyService} from '../../services/location-hierarchy.service';
import {LocationHierarchyServiceMock} from '../../services/location-hierarchy.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {runA11yTests} from '../../../../spec-helper/a11y-tests.spec';
import {UtilService} from '../../../../services/util.service';
import {UtilServiceMock} from '../../../../services/util.service.mock';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {LcProjectLocationHierarchyComponent} from './lc-project-location-hierarchy.component';
import {RealPropertyComponentsModule} from '../real-property-components.module';

describe('LcProjectLocationHierarchyComponent', () => {
  let component: LcProjectLocationHierarchyComponent;
  let fixture: ComponentFixture<LcProjectLocationHierarchyComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        ReactiveFormsModule,
        PipesModule.forRoot(),
        CommonComponentsModule.forRoot(),
        RealPropertyComponentsModule,
      ],
      providers: [
        {provide: LocationHierarchyService, useClass: LocationHierarchyServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcProjectLocationHierarchyComponent);
    loggerService = TestBed.inject(LoggerService);
    component = fixture.componentInstance;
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
