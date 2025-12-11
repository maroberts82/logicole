import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {CatalogReferenceDataComponent} from './catalog-reference-data.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {SidePanelService} from '../../../services/side-panel.service';
import {LoggerService} from '@lc-logger-service';
import {StateNavigationService} from '../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../services/state-navigation.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';

describe('ReferenceDataComponent', () => {
  let component: CatalogReferenceDataComponent;
  let fixture: ComponentFixture<CatalogReferenceDataComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [CatalogReferenceDataComponent],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [SidePanelService, LoggerService,
        {provide: StateNavigationService, useClass: StateNavigationServiceMock}]
    });
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(CatalogReferenceDataComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
    loggerService = TestBed.inject(LoggerService);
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
