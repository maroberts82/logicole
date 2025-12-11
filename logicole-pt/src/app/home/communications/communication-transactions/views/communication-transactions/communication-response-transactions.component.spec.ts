import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {CommunicationResponseTransactionsComponent} from './communication-response-transactions.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {CommunicationsAdminApiService} from '../../../services/communications-admin-api.service';
import {CommunicationsAdminApiServiceMock} from '../../../services/communications-admin-api.service.mock';
import {LcElementCheckerDirective} from '../../../../../directives/lc-element-checker.directive';
import {LoggerService} from '@lc-logger-service';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {DatePipe} from '@angular/common';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';

describe('CommunicationResponseTransactionsComponent', () => {
  let component: CommunicationResponseTransactionsComponent;
  let fixture: ComponentFixture<CommunicationResponseTransactionsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [PipesModule.forRoot()],
      declarations: [
        CommunicationResponseTransactionsComponent,
        LcElementCheckerDirective
      ],
      providers: [
        LoggerService, DatePipe,
        {provide: CommunicationsAdminApiService, useClass: CommunicationsAdminApiServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(CommunicationResponseTransactionsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      const options: any = {rules: {'label': {enabled: false}}};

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
