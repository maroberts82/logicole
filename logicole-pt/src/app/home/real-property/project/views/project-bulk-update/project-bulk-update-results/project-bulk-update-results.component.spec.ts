import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {ProjectBulkUpdateResultsComponent} from './project-bulk-update-results.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {ProjectService} from '../../../../services/project.service';
import {ProjectServiceMock} from '../../../../services/project.service.mock';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';
import {UtilService} from '../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {StateNavigationService} from '@lc-services/*';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {ProjectBulkUpdateService} from '../../../../services/project-bulk-update.service';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {ProjectBulkUpdateServiceMock} from '../../../../services/project-bulk-update.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';

describe('ProjectBulkUpdateResultsComponent', () => {
  let component: ProjectBulkUpdateResultsComponent;
  let fixture: ComponentFixture<ProjectBulkUpdateResultsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot()
      ],
      declarations: [ProjectBulkUpdateResultsComponent],
      providers: [
        LoggerService,
        {provide: ProjectBulkUpdateService, useClass: ProjectBulkUpdateServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: ProjectService, useClass: ProjectServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
      .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ProjectBulkUpdateResultsComponent);
    loggerService = TestBed.inject(LoggerService);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      const options: any = { };

      a11yTests(fixture.nativeElement, options)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });
});
