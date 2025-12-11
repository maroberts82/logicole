import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {COBieApiService} from '../../../services/cobie-api.service';
import {COBieApiServiceMock} from '../../../services/cobie-api.service.mock';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {COBieFacilityComponent} from './cobie-facility.component';

describe('COBieFacilityComponent', () => {
  let component: COBieFacilityComponent;
  let fixture: ComponentFixture<COBieFacilityComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        BrowserAnimationsModule,
        FormsModule,
        CommonComponentsModule.forRoot(),
        PipesModule.forRoot()
      ],
      declarations: [
        COBieFacilityComponent
      ],
      providers: [
        LoggerService,
        {provide: COBieApiService, useClass: COBieApiServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(COBieFacilityComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      runA11yTests(fixture.nativeElement, loggerService);
    }));
  });
});
