import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {NewProjectComponent} from './new-project.component';
import {LoggerService} from '@lc-logger-service';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {ProjectService} from '../../../services/project.service';
import {ProjectServiceMock} from '../../../services/project.service.mock';
import {LocationHierarchyService} from '../../../services/location-hierarchy.service';
import {LocationHierarchyServiceMock} from '../../../services/location-hierarchy.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {NotificationService, StateNavigationService} from '../../../../../services/core';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {ProjectLookupApiService} from '../../../services/project-lookup-api.service';
import {ProjectLookupApiServiceMock} from '../../../services/project-lookup-api.service.mock';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {RealPropertyComponentsModule} from '../../../components/real-property-components.module';

describe('NewProjectComponent', () => {
  let component: NewProjectComponent;
  let fixture: ComponentFixture<NewProjectComponent>;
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
      declarations: [
        NewProjectComponent,
      ],
      providers: [
        {provide: ProjectLookupApiService, useClass: ProjectLookupApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: ProjectService, useClass: ProjectServiceMock},
        {provide: LocationHierarchyService, useClass: LocationHierarchyServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(NewProjectComponent);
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
