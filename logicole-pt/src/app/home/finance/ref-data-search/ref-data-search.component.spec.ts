import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {RefDataSearchComponent} from './ref-data-search.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService, StateNavigationService} from '@lc-services/*';
import {SidePanelService} from '../../../services/side-panel.service';
import {StateNavigationServiceMock} from '../../../services/state-navigation.service.mock';

describe('RefDataSearchComponent', () => {
  let component: RefDataSearchComponent;
  let fixture: ComponentFixture<RefDataSearchComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [RefDataSearchComponent],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        SidePanelService, LoggerService,
        {provide: StateNavigationService, useClass: StateNavigationServiceMock}]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(RefDataSearchComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      const options: any = { rules: { 'aria-required-children': { enabled: false } } };
      a11yTests(fixture.nativeElement, options)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          logger.error(`${error}`);
        });
    }));
  });
});
