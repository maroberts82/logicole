import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {LcLeftSidePanelComponent} from './lc-left-side-panel.component';
import {SidePanelService} from '../../../services/side-panel.service';
import {LoggerService} from '../../../services/logger/logger.service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';

describe('LcLeftSidePanelComponent', () => {
  let component: LcLeftSidePanelComponent;
  let fixture: ComponentFixture<LcLeftSidePanelComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [LcLeftSidePanelComponent],
      providers: [SidePanelService, LoggerService],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcLeftSidePanelComponent);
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
        loggerService.error(`${error}`);
      });
  }));

});
