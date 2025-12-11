import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {AssemblageConfigurationComponent} from './assemblage-configuration.component';
import {LoggerService} from '@lc-logger-service';
import {Assemblage} from '../../models/assemblage.model';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';

describe('AssemblageConfigurationComponent', () => {
  let component: AssemblageConfigurationComponent;
  let fixture: ComponentFixture<AssemblageConfigurationComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      declarations: [AssemblageConfigurationComponent],
      providers: [LoggerService]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AssemblageConfigurationComponent);
    component = fixture.componentInstance;
    component.assemblage = new Assemblage({id: '123', scope: 'LOG', customer: '123', buildControlNumber: '123'} as any);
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
