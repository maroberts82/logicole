import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {HealthStatusComponent} from './health-status.component';
import {LoggerService} from '@lc-logger-service';
import {LcButtonComponent} from '@lc-common-components';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {HealthStatusApiService} from './services/health-status-api.service';
import {HealthStatusApiServiceMock} from './services/health-status-api.service.mock';
import {HealthStatusService} from './services/health-status.service';
import {PipesModule} from '../../../pipes/pipes.module';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {FormsModule} from '@angular/forms';
import {HealthCheckDetailComponent} from './components/health-check-detail/health-check-detail.component';
import {NotificationService} from '../../../services/core';
import {NotificationServiceMock} from '../../../services/core/notification.service.mock';
import {NgxBootstrapModule} from '../../../common-components/ngx-bootstrap/ngx-bootstrap.module';

describe('HealthStatusComponent', () => {
  let component: HealthStatusComponent;
  let fixture: ComponentFixture<HealthStatusComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        NgxBootstrapModule.forRoot(),
        PipesModule.forRoot()
      ],
      declarations: [
        HealthStatusComponent,
        HealthCheckDetailComponent,
        LcButtonComponent
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        HealthStatusService, LoggerService,
        {provide: HealthStatusApiService, useClass: HealthStatusApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(HealthStatusComponent);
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
