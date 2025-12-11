import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {LcRightSidePanelComponent} from './lc-right-side-panel.component';
import {SidePanelService} from '../../../services/side-panel.service';
import {LoggerService} from '../../../services/logger/logger.service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';

describe('LcRightSidePanelComponent', () => {
  let component: LcRightSidePanelComponent;
  let fixture: ComponentFixture<LcRightSidePanelComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [LcRightSidePanelComponent],
      providers: [LoggerService, SidePanelService],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcRightSidePanelComponent);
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
