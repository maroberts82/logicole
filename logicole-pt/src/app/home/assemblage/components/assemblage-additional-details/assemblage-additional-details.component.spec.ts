import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {AssemblageAdditionalDetailsComponent} from './assemblage-additional-details.component';
import {LoggerService} from '@lc-logger-service';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {AssemblageService} from '../../services/assemblage.service';
import {AssemblageServiceMock} from '../../services/assemblage.service.mock';
import {Assemblage} from '../../models/assemblage.model';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';

describe('AssemblageAdditionalDetailsComponent', () => {
  let component: AssemblageAdditionalDetailsComponent;
  let fixture: ComponentFixture<AssemblageAdditionalDetailsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [],
      declarations: [AssemblageAdditionalDetailsComponent],
      providers: [
        LoggerService,
        {provide: AssemblageService, useClass: AssemblageServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AssemblageAdditionalDetailsComponent);
    component = fixture.componentInstance;
    component.assemblage = new Assemblage({id: '123'} as any);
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
