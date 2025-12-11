import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {LoggerService} from 'app/services/logger/logger.service';

import {LcMessageBoxComponent} from './lc-message-box.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {ModalModule} from 'ngx-bootstrap/modal';

describe('LcMessageBoxComponent', () => {
  let component: LcMessageBoxComponent;
  let fixture: ComponentFixture<LcMessageBoxComponent>;
  let loggerService: LoggerService;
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
      declarations: [LcMessageBoxComponent],
      imports: [ModalModule.forRoot()],
      providers: [LoggerService]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcMessageBoxComponent);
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
