import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {ProjectDetailsComponent} from './project-details.component';
import {LoggerService} from '@lc-logger-service';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {WindowService} from '../../../../../services/window.service';
import {WindowServiceMock} from '../../../../../services/window.service.mock';
import {ProjectService} from '../../../services/project.service';
import {ProjectServiceMock} from '../../../services/project.service.mock';
import {LocationHierarchyService} from '../../../services/location-hierarchy.service';
import {LocationHierarchyServiceMock} from '../../../services/location-hierarchy.service.mock';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {Transition} from '@uirouter/core';
import {TabManagerService} from '../../../../../services/tab-manager.service';
import {TabManagerServiceMock} from '../../../../../services/tab-manager.service.mock';

describe('ProjectDetailsComponent', () => {
  let component: ProjectDetailsComponent;
  let fixture: ComponentFixture<ProjectDetailsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        PipesModule.forRoot(),
        CommonComponentsModule.forRoot(),
        ReactiveFormsModule,
        FormsModule
        ],
      declarations: [
        ProjectDetailsComponent,
      ],
      providers: [
        {provide: WindowService, useClass: WindowServiceMock},
        {provide: ProjectService, useClass: ProjectServiceMock},
        {provide: LocationHierarchyService, useClass: LocationHierarchyServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {
          provide: Transition, useValue: {
            params: function ()  {
              return {id: 'xyz', name: 'xyz'};
            }
          }
        },
        {provide: TabManagerService, useClass: TabManagerServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ProjectDetailsComponent);
    loggerService = TestBed.inject(LoggerService);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    spyOn<any>(component, 'loadDetails').and.callFake(() => {});
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      spyOn<any>(component, 'loadDetails').and.callFake(() => {});
      runA11yTests(fixture.nativeElement, loggerService);
    }));
  });
});
