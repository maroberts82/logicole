import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {SpaceRecordAuditComponent} from './space-record-audit.component';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {UtilService} from '../../../../../../services/util.service';
import {SpaceApiServiceMock} from '../../../../services/space-api.service.mock';
import {ToastrModule} from 'ngx-toastr';
import {NavigationTestModule} from '@lc-test-modules';
import {CurrencyPipe, DatePipe} from '@angular/common';
import {MainNavService} from '../../../../../main-nav/main-nav.service';
import {NotificationService} from '@lc-services/*';
import {SpaceApiService} from '../../../../services/space-api.service';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {LcElementCheckerDirective} from '../../../../../../directives/lc-element-checker.directive';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {SpaceService} from '../../../../services/space.service';
import {SpaceServiceMock} from '../../../../services/space.service.mock';

describe('SpaceRecordAuditComponent', () => {
  let component: SpaceRecordAuditComponent;
  let fixture: ComponentFixture<SpaceRecordAuditComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        NavigationTestModule.forRoot(),
        ToastrModule.forRoot(),
        PipesModule,
      ],
      declarations: [
        SpaceRecordAuditComponent,
        LcElementCheckerDirective
      ],
      providers: [
        LoggerService,
        MainNavService,
        NotificationService,
        StateNavigationService,
        DatePipe,
        UtilService,
        CurrencyPipe,
        {provide: SpaceApiService, useClass: SpaceApiServiceMock},
        {provide: SpaceService, useClass: SpaceServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SpaceRecordAuditComponent);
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
