import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LoggerService, StateNavigationService} from '@lc-services/*';
import {LcNumberCardComponent} from './lc-number-card.component';
import {StateNavigationServiceMock} from '../../services/state-navigation.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';

describe('LcNumberCardComponent', () => {
  let component: LcNumberCardComponent;
  let fixture: ComponentFixture<LcNumberCardComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [LcNumberCardComponent],
      providers: [{provide: StateNavigationService, useClass: StateNavigationServiceMock}, LoggerService]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcNumberCardComponent);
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
