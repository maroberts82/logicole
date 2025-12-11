import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {CustomerInfoReadonlyComponent} from './customer-info-readonly.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {RequestService} from '../../../services/request.service';
import {RequestApiService} from '../../../services/request-api.service';
import {RequestServiceMock} from '../../../services/request.service.mock';
import {RequestApiServiceMock} from '../../../services/request-api.service.mock';
import {Customer, Organization, Person} from '@lc-app-models';

describe('CustomerInfoReadonlyComponent', () => {
  let component: CustomerInfoReadonlyComponent;
  let fixture: ComponentFixture<CustomerInfoReadonlyComponent>;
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
      declarations: [CustomerInfoReadonlyComponent],
      providers: [
        LoggerService,
        {provide: RequestService, useClass: RequestServiceMock},
        {provide: RequestApiService, useClass: RequestApiServiceMock}
      ]
    });
    logger = TestBed.inject(LoggerService);
    const requestService: RequestService = TestBed.inject(RequestService);
    requestService.startNewEquipmentRequest();
    requestService.request.requestInformation.requestor = new Person();
    // requestService.request.requestInformation.organization = new Organization();
    requestService.request.requestInformation.customer = new Customer();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(CustomerInfoReadonlyComponent);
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
