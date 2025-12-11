import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {ProjectMilestoneListComponent} from './project-milestone-list.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {NgxBootstrapModule} from '../../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {LcButtonComponent, LcTextInputComponent} from '@lc-common-components';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {ProjectLookupService} from '../../../../services/project-lookup.service';
import {ProjectLookupApiService} from '../../../../services/project-lookup-api.service';
import {ProjectLookupApiServiceMock} from '../../../../services/project-lookup-api.service.mock';
import {LoginService} from '@lc-services/*';
import {LoginServiceMock} from '../../../../../../services/core/login.service.mock';
import {LcElementCheckerDirective} from '../../../../../../directives/lc-element-checker.directive';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';

describe('ProjectMilestoneListComponent', () => {
  let component: ProjectMilestoneListComponent;
  let fixture: ComponentFixture<ProjectMilestoneListComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        NgxBootstrapModule.forRoot()
      ],
      declarations: [ ProjectMilestoneListComponent,
        LcButtonComponent,
        LcElementCheckerDirective,
        LcTextInputComponent],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        LoggerService,
        ProjectLookupService,
        {provide: ProjectLookupApiService, useClass: ProjectLookupApiServiceMock}

      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ProjectMilestoneListComponent);
    component = fixture.componentInstance;
    component.lookupWrapperComponent.populateDataList = function (testArray) {};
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
          loggerService.error(`${error}`);
        });
    }));
  });

});
