import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {AssemblageFundViewComponent} from './assemblage-fund-view.component';
import {Transition} from '@uirouter/core';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';

describe('AssemblageFundsAssociationViewComponent', () => {
  let component: AssemblageFundViewComponent;
  let fixture: ComponentFixture<AssemblageFundViewComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [],
      declarations: [AssemblageFundViewComponent],
      providers: [
        LoggerService,
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: Transition, useValue: { params: function () {return {assemblage: '123'}; }}},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AssemblageFundViewComponent);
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
