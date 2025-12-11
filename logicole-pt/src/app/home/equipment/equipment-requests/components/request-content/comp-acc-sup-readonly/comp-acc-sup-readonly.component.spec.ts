import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {CompAccSupReadonlyComponent} from './comp-acc-sup-readonly.component';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {FormsModule} from '@angular/forms';
import {RequestService} from '../../../services/request.service';
import {RequestApiService} from '../../../services/request-api.service';
import {RequestServiceMock} from '../../../services/request.service.mock';
import {RequestApiServiceMock} from '../../../services/request-api.service.mock';

describe('CompAccSupReadonlyComponent', () => {
  let component: CompAccSupReadonlyComponent;
  let fixture: ComponentFixture<CompAccSupReadonlyComponent>;
  let logger: LoggerService;
  let originalTimeout;

  beforeEach(function() {
    originalTimeout = jasmine.DEFAULT_TIMEOUT_INTERVAL;
    jasmine.DEFAULT_TIMEOUT_INTERVAL = 100000;
  });

  afterEach(function() {
    jasmine.DEFAULT_TIMEOUT_INTERVAL = originalTimeout;
  });

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule
      ],
      declarations: [CompAccSupReadonlyComponent],
      providers: [
        LoggerService,
        {provide: RequestService, useClass: RequestServiceMock},
        {provide: RequestApiService, useClass: RequestApiServiceMock}
      ]
    });
    logger = TestBed.inject(LoggerService);
    const requestService: RequestService = TestBed.inject(RequestService);
    requestService.startNewEquipmentRequest();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(CompAccSupReadonlyComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have no a11y violations', waitForAsync(() => {
    a11yTests(fixture.nativeElement)
      .then((results) => {
        expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
      })
      .catch((error) => {
        logger.error(`${error}`);
      });
  }));
});
