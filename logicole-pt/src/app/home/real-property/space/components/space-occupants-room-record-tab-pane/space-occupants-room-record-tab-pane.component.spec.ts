import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {SpaceOccupantsRoomRecordTabPaneComponent} from './space-occupants-room-record-tab-pane.component';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {FormsModule} from '@angular/forms';

describe('SpaceOccupantsRoomRecordTabPaneComponent', () => {
  let component: SpaceOccupantsRoomRecordTabPaneComponent;
  let fixture: ComponentFixture<SpaceOccupantsRoomRecordTabPaneComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule],
      declarations: [SpaceOccupantsRoomRecordTabPaneComponent],
      providers: [
        LoggerService,
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SpaceOccupantsRoomRecordTabPaneComponent);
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
    }), 10000);
  });
});
