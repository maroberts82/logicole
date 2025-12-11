import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {SpaceOccupantsCoreComponent} from './space-occupants-core.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';

describe('SpaceOccupantsCoreComponent', () => {
  let component: SpaceOccupantsCoreComponent;
  let fixture: ComponentFixture<SpaceOccupantsCoreComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [SpaceOccupantsCoreComponent],
      providers: [
        LoggerService,
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SpaceOccupantsCoreComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      const options: any = {rules: {'label': {enabled: false}}};

      a11yTests(fixture.nativeElement, options).then((results) => {
        expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
      }).catch((error) => {
        loggerService.error(`${error}`);
      });
    }));
  });
});
