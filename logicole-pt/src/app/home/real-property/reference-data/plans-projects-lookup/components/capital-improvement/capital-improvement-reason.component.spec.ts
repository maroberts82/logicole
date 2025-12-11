import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LcButtonComponent, LcTextInputComponent} from '@lc-common-components';
import {NgxBootstrapModule} from '../../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {FormsModule} from '@angular/forms';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CapitalImprovementReasonComponent} from './capital-improvement-reason.component';
import {ProjectLookupService} from '../../../../services/project-lookup.service';
import {ProjectLookupApiServiceMock} from '../../../../services/project-lookup-api.service.mock';
import {ProjectLookupApiService} from '../../../../services/project-lookup-api.service';
import {LoginService} from '@lc-services/*';
import {LoginServiceMock} from '../../../../../../services/core/login.service.mock';
import {LcElementCheckerDirective} from '../../../../../../directives/lc-element-checker.directive';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';

describe('CapitalImprovementReasonComponent', () => {
  let component: CapitalImprovementReasonComponent;
  let fixture: ComponentFixture<CapitalImprovementReasonComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        NgxBootstrapModule.forRoot()
      ],
      declarations: [ CapitalImprovementReasonComponent,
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
    fixture = TestBed.createComponent(CapitalImprovementReasonComponent);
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
          loggerService.error(`${error}`);
        });
    }));
  });

});
