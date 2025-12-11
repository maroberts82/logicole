import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {SpaceRelatedRecordsTabPaneComponent} from './space-related-records-tab-pane.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';

describe('SpaceRelatedRecordsTabPaneComponent', () => {
  let component: SpaceRelatedRecordsTabPaneComponent;
  let fixture: ComponentFixture<SpaceRelatedRecordsTabPaneComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule],
      declarations: [SpaceRelatedRecordsTabPaneComponent],
      providers: [
        LoggerService,
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SpaceRelatedRecordsTabPaneComponent);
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
