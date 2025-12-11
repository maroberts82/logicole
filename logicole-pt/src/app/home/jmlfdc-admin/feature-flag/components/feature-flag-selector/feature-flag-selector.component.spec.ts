import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {FeatureFlagSelectorComponent} from './feature-flag-selector.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {LoggerService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {SystemFeatureFlagServiceMock} from '../../../../../services/feature-flag/system-feature-flag.service.mock';
import {SystemFeatureFlagService} from '@lc-feature-flag-services';
import {FormsModule} from '@angular/forms';

describe('FeatureFlagSelectorComponent', () => {
  let component: FeatureFlagSelectorComponent;
  let fixture: ComponentFixture<FeatureFlagSelectorComponent>;
  let loggerService: LoggerService;


  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot()
      ],
      declarations: [FeatureFlagSelectorComponent],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        LoggerService,
        {provide: SystemFeatureFlagService, useClass: SystemFeatureFlagServiceMock},
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FeatureFlagSelectorComponent);
    component = fixture.componentInstance;
    component.featureFlagList = [];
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
